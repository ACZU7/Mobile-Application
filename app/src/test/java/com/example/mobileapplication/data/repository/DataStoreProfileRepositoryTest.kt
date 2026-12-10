package com.example.mobileapplication.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mobileapplication.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Unit tests for [DataStoreProfileRepository] on a real Preferences DataStore file:
 * each account keeps its own profile, and guests see and change none.
 */
class DataStoreProfileRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(UnconfinedTestDispatcher() + SupervisorJob())
    private val store by lazy {
        PreferenceDataStoreFactory.create(
            scope = scope,
            migrations = listOf(DropUnownedProfile),
            produceFile = { folder.newFile("profile.preferences_pb").also { it.delete() } }
        )
    }

    /** The signed-in account: an email, or null for a guest or nobody. */
    private val account = MutableStateFlow<String?>(null)
    private val repository by lazy { DataStoreProfileRepository(store, account) }

    private val resident = UserProfile(name = "Sam Wilson", postcode = "BS1 5TR", vehicleRegistration = "IB15PTL")

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun residentThenStaffThenResident_keepsTheResidentsProfile() = runTest {
        account.value = "resident@example.com"
        repository.save(resident)

        account.value = null // signed out
        account.value = "admin@example.com"
        assertTrue(repository.profile.first().isEmpty)
        account.value = null
        account.value = "Resident@Example.com "

        assertEquals(resident, repository.profile.first())
    }

    @Test
    fun eachAccountHasItsOwnProfile() = runTest {
        account.value = "resident@example.com"
        repository.save(resident)
        account.value = "admin@example.com"
        repository.save(UserProfile(name = "Alex Staff"))

        assertEquals("Alex Staff", repository.profile.first().name)
        account.value = "resident@example.com"
        assertEquals(resident, repository.profile.first())
    }

    @Test
    fun guest_seesAnEmptyProfile_andCannotChangeOne() = runTest {
        account.value = "resident@example.com"
        repository.save(resident)

        account.value = null
        assertTrue(repository.profile.first().isEmpty)
        val failed = runCatching { repository.save(UserProfile(name = "Guest")) }.isFailure

        assertTrue(failed)
        account.value = "resident@example.com"
        assertEquals(resident, repository.profile.first())
    }

    @Test
    fun clear_removesOnlyTheCurrentAccountsProfile() = runTest {
        account.value = "admin@example.com"
        repository.save(UserProfile(name = "Alex Staff"))
        account.value = "resident@example.com"
        repository.save(resident)

        repository.clear()

        assertTrue(repository.profile.first().isEmpty)
        account.value = "admin@example.com"
        assertEquals("Alex Staff", repository.profile.first().name)
    }

    @Test
    fun updateVehicle_changesOnlyTheVehicle() = runTest {
        account.value = "resident@example.com"
        repository.save(resident)

        repository.updateVehicleRegistration("ZZ99ZZZ")

        assertEquals(resident.copy(vehicleRegistration = "ZZ99ZZZ"), repository.profile.first())
    }

    @Test
    fun aProfileSavedBeforeAccountsHadTheirOwn_isDroppedOnce() = runTest {
        // Written straight to the file, as an older version of the app would have.
        val legacy = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { folder.newFile("old.preferences_pb").also { it.delete() } }
        )
        legacy.edit { it[stringPreferencesKey("name")] = "Old Name"; it[stringPreferencesKey("owner_email")] = "x" }

        assertTrue(DropUnownedProfile.shouldMigrate(legacy.data.first()))
        val migrated = DropUnownedProfile.migrate(legacy.data.first())
        assertTrue(migrated.asMap().isEmpty())
        assertTrue(!DropUnownedProfile.shouldMigrate(migrated))
    }
}
