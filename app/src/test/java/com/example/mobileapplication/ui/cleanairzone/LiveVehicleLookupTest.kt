package com.example.mobileapplication.ui.cleanairzone

import com.example.mobileapplication.data.remote.*
import com.example.mobileapplication.testutil.MainDispatcherRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LiveVehicleLookupTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test fun savedVehicleAutomaticallyLoadsAndChangesClearPreviousDetails() {
        val plate = kotlinx.coroutines.flow.MutableStateFlow<String?>("AB12CDE")
        val requests = mutableListOf<String>()
        val vm = CleanAirZoneViewModel(savedVehicle = plate, vehicleLookup = VehicleLookup {
            requests.add(it)
            VehicleDetails(it, "TEST", null, "PETROL", null, null, null, null)
        })
        assertEquals("AB12 CDE", vm.state.value.registration)
        assertEquals("AB12CDE", vm.state.value.vehicleDetails?.registration)
        plate.value = "CD34EFG"
        assertEquals("CD34EFG", vm.state.value.vehicleDetails?.registration)
        assertEquals(listOf("AB12CDE", "CD34EFG"), requests)
        plate.value = null
        assertEquals("", vm.state.value.registration)
        assertNull(vm.state.value.vehicleDetails)
        assertNull(vm.state.value.result)
    }

    @Test fun realDetailsNeverProduceASampleChargeDecision() {
        var requested = ""
        val vm = CleanAirZoneViewModel(vehicleLookup = VehicleLookup { plate ->
            requested = plate
            VehicleDetails(plate, "TEST", null, "PETROL", null, "2020", null, null)
        })
        vm.onRegistrationChanged("ab12 cde")
        vm.onCheck()
        assertEquals("AB12CDE", requested)
        assertTrue(vm.state.value.liveLookup)
        assertEquals("TEST", vm.state.value.vehicleDetails?.make)
        assertNull(vm.state.value.result)
        assertFalse(vm.state.value.loading)
        vm.onRegistrationChanged("CD34EFG")
        assertNull(vm.state.value.vehicleDetails)
    }

    @Test fun missingConfigurationIsExplicitAndNeverFallsBackToSampleVehicles() {
        val vm = CleanAirZoneViewModel(vehicleLookup = VehicleLookup {
            throw VehicleLookupException(VehicleLookupError.NOT_CONFIGURED)
        })
        vm.onRegistrationChanged("IB15PTL")
        vm.onCheck()
        assertEquals(VehicleLookupError.NOT_CONFIGURED, vm.state.value.lookupError)
        assertNull(vm.state.value.result)
        assertNull(vm.state.value.vehicleDetails)
    }

    @Test fun invalidRegistrationDoesNotCallProvider() {
        var requests = 0
        val vm = CleanAirZoneViewModel(vehicleLookup = VehicleLookup {
            requests++
            error("Should not run")
        })
        vm.onRegistrationChanged("invalid!")
        vm.onCheck()
        assertNotNull(vm.state.value.error)
        assertEquals(0, requests)
    }

    private val notSetUp = object : VehicleLookup {
        override val isConfigured = false
        override suspend fun find(registration: String): VehicleDetails =
            throw VehicleLookupException(VehicleLookupError.NOT_CONFIGURED)
    }

    @Test fun lookupNotSetUp_isKnownBeforeAnythingIsTapped() {
        val vm = CleanAirZoneViewModel(vehicleLookup = notSetUp)
        assertTrue(vm.state.value.liveLookup)
        assertFalse(vm.state.value.lookupConfigured)
        vm.onRegistrationChanged("AB12CDE")
        assertFalse(vm.state.value.lookupConfigured)
    }

    @Test fun lookupNotSetUp_savedVehicleFillsThePlateWithoutCheckingIt() {
        val vm = CleanAirZoneViewModel(savedVehicle = kotlinx.coroutines.flow.flowOf("AB12CDE"), vehicleLookup = notSetUp)
        assertEquals("AB12 CDE", vm.state.value.registration)
        assertNull(vm.state.value.lookupError)
    }

    @Test fun configuredLookup_reportsItIsSetUp() {
        val vm = CleanAirZoneViewModel(vehicleLookup = VehicleLookup { error("not called") })
        assertTrue(vm.state.value.lookupConfigured)
    }

    @Test fun configurationCheck_needsAnHttpsAddressAndAToken() {
        assertFalse(isVehicleLookupConfigured("", ""))
        assertFalse(isVehicleLookupConfigured("https://example.com/lookup", ""))
        assertFalse(isVehicleLookupConfigured("http://example.com/lookup", "token"))
        assertTrue(isVehicleLookupConfigured("https://example.com/lookup", "token"))
        assertTrue(isVehicleLookupConfigured("http://10.0.2.2:8080/lookup", "token"))
        assertFalse(VehicleLookupApi("", "").isConfigured)
    }
}
