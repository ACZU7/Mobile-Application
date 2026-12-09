package com.example.mobileapplication.ui.parking

import com.example.mobileapplication.data.repository.ParkingRepository
import com.example.mobileapplication.testutil.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ProfileParkingTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun savedPostcodeSortsParkingAndProfileChangesResortIt() {
        val postcode = MutableStateFlow<String?>("BS1 5TR")
        val vm = ParkingViewModel(ParkingRepository(), savedPostcode = postcode, postcodeLookup = {
            if (it == "BS1 5TR") GeoPoint(51.454, -2.593) else GeoPoint(51.47, -2.52)
        })
        assertEquals("sample-01", vm.uiState.value.filteredCarParks.first().id)
        assertTrue(vm.uiState.value.usingPostcode)
        postcode.value = "BS5 1AA"
        assertEquals("sample-08", vm.uiState.value.filteredCarParks.first().id)
        assertEquals("sample-08", vm.uiState.value.highlightedCarParkId)
        postcode.value = null
        assertNull(vm.uiState.value.userLocation)
        assertFalse(vm.uiState.value.usingPostcode)
        assertTrue(vm.uiState.value.distancesMiles.isEmpty())
    }

    @Test fun failedPostcodeDoesNotLeaveAnOldPostcodePosition() {
        val postcode = MutableStateFlow<String?>("BS1 5TR")
        val vm = ParkingViewModel(ParkingRepository(), savedPostcode = postcode, postcodeLookup = {
            if (it == "BS1 5TR") GeoPoint(51.454, -2.593) else null
        })
        postcode.value = "XX1 1XX"
        assertEquals(PostcodeStatus.UNAVAILABLE, vm.uiState.value.postcodeStatus)
        assertNull(vm.uiState.value.userLocation)
        assertFalse(vm.uiState.value.isEmpty)
    }

    @Test fun latePostcodeLookupCannotReplaceTheDeviceLocation() {
        val result = CompletableDeferred<GeoPoint?>()
        val vm = ParkingViewModel(ParkingRepository(), savedPostcode = MutableStateFlow("BS1 5TR"), postcodeLookup = { result.await() })
        val device = GeoPoint(51.47, -2.52)
        vm.onLocationReceived(device)
        result.complete(GeoPoint(51.454, -2.593))
        assertEquals(device, vm.uiState.value.userLocation)
        assertFalse(vm.uiState.value.usingPostcode)
        assertEquals("sample-08", vm.uiState.value.filteredCarParks.first().id)
    }
}
