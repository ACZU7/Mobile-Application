package com.example.mobileapplication.data.repository

import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.testutil.FakeProfileRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ProfileLinkedPermitStoreTest {
    private class Permits : PermitStore {
        override val permit = MutableStateFlow<ResidentPermit?>(SamplePermit.permit)
        override val reminderEnabled = MutableStateFlow(false)
        var failWrites = false
        override suspend fun savePermit(permit: ResidentPermit) {
            if (failWrites) error("Storage failure")
            this.permit.value = permit
        }
        override suspend fun setReminderEnabled(enabled: Boolean) { reminderEnabled.value = enabled }
    }

    @Test fun profileVehicleWinsOverLegacyPermitAndChangesWithoutRecreatingTheStore() = runTest {
        val raw = Permits()
        val profiles = FakeProfileRepository(UserProfile(vehicleRegistration = "ZZ99ZZZ"))
        val linked = ProfileLinkedPermitStore(raw, profiles)
        assertEquals("ZZ99 ZZZ", linked.permit.first()!!.vehicleRegistration)
        profiles.save(UserProfile(vehicleRegistration = "YY88YYY"))
        val permit = linked.permit.first()!!
        assertEquals("YY88 YYY", permit.vehicleRegistration)
        assertEquals(SamplePermit.permit.expiryDate, permit.expiryDate)
        assertEquals(SamplePermit.permit.zoneCode, permit.zoneCode)
        assertEquals(SamplePermit.permit.reference, permit.reference)
    }

    @Test fun clearingProfileNeverResurrectsLegacyVehicleEvenAfterReopening() = runTest {
        val raw = Permits()
        val profiles = FakeProfileRepository(UserProfile(vehicleRegistration = "ZZ99ZZZ"))
        profiles.clear()
        assertEquals("", ProfileLinkedPermitStore(raw, profiles).permit.first()!!.vehicleRegistration)
        assertEquals("", ProfileLinkedPermitStore(raw, profiles).permit.first()!!.vehicleRegistration)
    }

    @Test fun editingPermitUpdatesSharedVehicleAndPreservesUnrelatedProfileFields() = runTest {
        val initial = UserProfile("Casey Morgan", "casey@example.com", "BS1 5TR", "ZZ99ZZZ")
        val raw = Permits()
        val profiles = FakeProfileRepository(initial)
        val linked = ProfileLinkedPermitStore(raw, profiles)
        linked.savePermit(SamplePermit.permit.copy(vehicleRegistration = "yy88 yyy"))
        assertEquals(initial.copy(vehicleRegistration = "YY88YYY"), profiles.current)
        assertEquals("YY88 YYY", linked.permit.first()!!.vehicleRegistration)
    }

    @Test fun profileDoesNotInventAPermitOrExpiry() = runTest {
        val raw = Permits().apply { permit.value = null }
        val profiles = FakeProfileRepository(UserProfile(vehicleRegistration = "ZZ99ZZZ"))
        assertNull(ProfileLinkedPermitStore(raw, profiles).permit.first())
    }

    @Test fun guestCannotReadStoredVehicleOrSavePermit() = runTest {
        val raw = Permits()
        val profiles = FakeProfileRepository(UserProfile(vehicleRegistration = "ZZ99ZZZ"))
        val visible = residentProfile(flowOf(Session.Guest), profiles.profile)
        val linked = ProfileLinkedPermitStore(raw, profiles, visible, canSave = { false })
        assertEquals("", linked.permit.first()!!.vehicleRegistration)
        try { linked.savePermit(SamplePermit.permit); fail("Guest save must fail") } catch (_: IllegalStateException) { }
        assertEquals("ZZ99ZZZ", profiles.current.vehicleRegistration)
    }

    @Test fun failedPermitWriteDoesNotChangeTheSharedProfile() = runTest {
        val raw = Permits().apply { failWrites = true }
        val initial = UserProfile(vehicleRegistration = "ZZ99ZZZ")
        val profiles = FakeProfileRepository(initial)
        try {
            ProfileLinkedPermitStore(raw, profiles).savePermit(SamplePermit.permit)
            fail("Expected storage failure")
        } catch (_: IllegalStateException) { }
        assertEquals(initial, profiles.current)
    }
}
