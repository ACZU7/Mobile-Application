package com.example.mobileapplication

import com.example.mobileapplication.data.local.toEntity
import com.example.mobileapplication.data.local.toModel
import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.data.repository.*
import com.example.mobileapplication.testutil.MainDispatcherRule
import com.example.mobileapplication.ui.streetissues.*
import com.example.mobileapplication.ui.parking.*
import com.example.mobileapplication.ui.parking.permit.ReminderTiming
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ReviewRegressionTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun guestAndOtherAccountReportsNeverBecomeTheResidentsReports() = runTest {
        val repository = StreetReportRepository(seedSamples = false)
        val session = MutableStateFlow<Session?>(Session.Guest)
        val vm = StreetIssuesViewModel(repository, session)
        vm.coordinates(51.45, -2.59, "Park Street")
        vm.category(StreetCategory.POTHOLE); vm.description("A pothole at the crossing")
        assertTrue(vm.submit())
        val guest = vm.selectedReport.value!!
        assertNull(guest.ownerEmail)
        session.value = Session("resident@example.com", Role.RESIDENT)
        assertTrue(vm.reports.value.isEmpty())
        vm.coordinates(51.45, -2.59, "Park Street")
        vm.category(StreetCategory.GRAFFITI); vm.description("Graffiti on the wall")
        assertTrue(vm.submit())
        val own = vm.selectedReport.value!!
        assertEquals("resident@example.com", own.ownerEmail)
        assertEquals(listOf(own), vm.reports.value)
        repository.updateStatus(own.reference, StreetStatus.FIXED)
        assertEquals(StreetStatus.FIXED, vm.reports.value.single().status)
        session.value = Session("another@example.com", Role.RESIDENT)
        assertTrue(vm.reports.value.isEmpty())
        session.value = Session.Guest
        assertTrue(vm.reports.value.isEmpty())
        assertEquals(2, repository.reports.value.size)
    }

    @Test fun ownerIsNormalisedAndSurvivesRoomConversion() = runTest {
        val repository = StreetReportRepository(seedSamples = false)
        val saved = repository.save(StreetCategory.POTHOLE, "Road damage", "Park Street", ownerEmail = " Resident@Example.COM ")
        assertEquals("resident@example.com", saved.toEntity().toModel().ownerEmail)
        assertTrue(saved.belongsTo(Session("RESIDENT@example.com", Role.RESIDENT)))
        assertFalse(saved.belongsTo(Session(null, Role.RESIDENT)))
        assertFalse(saved.belongsTo(Session("resident@example.com", Role.ADMIN)))
    }

    @Test fun unavailableVehicleLookupIsDisclosedBeforeAnyRequest() {
        val client = com.example.mobileapplication.data.remote.VehicleLookupApi("", "")
        val vm = com.example.mobileapplication.ui.cleanairzone.CleanAirZoneViewModel(vehicleLookup = client)
        assertTrue(vm.state.value.liveLookup)
        assertFalse(vm.state.value.lookupConfigured)
        assertNull(vm.state.value.lookupError)
    }

    @Test fun aNewReportDoesNotAssumeAnAddressOrPin() {
        val form = StreetFormState(category = StreetCategory.POTHOLE, description = "Road damage at the crossing")
        assertTrue(form.locationLabel.isEmpty())
        assertFalse(form.pinPlaced)
        assertFalse(StreetReportValidator.validate(form).isValid)
    }

    @Test fun inventedAddressCannotUseANearbyGeocoderResult() {
        assertFalse(addressMatchesQuery("qqqzzz nowhere", "Park Street", "BS1 5TR"))
        assertFalse(addressMatchesQuery("qqqzzz nowhere BS1 5TR", null, "BS1 5TR"))
        assertTrue(addressMatchesQuery("12 Park Street, Bristol", "Park Street", "BS1 5TR"))
        assertTrue(addressMatchesQuery("BS1 5TR", null, "BS1 5TR"))
    }

    @Test fun unverifiedAddressRequiresAPinAndDoesNotKeepTheInventedLabel() = runTest {
        val vm = StreetIssuesViewModel(StreetReportRepository(seedSamples = false), addressFinder = object : com.example.mobileapplication.ui.streetissues.AddressFinder {
            override suspend fun find(address: String): com.example.mobileapplication.ui.parking.GeoPoint? = null
            override suspend fun streetAt(latitude: Double, longitude: Double) = "Park Street, Bristol"
        })
        vm.coordinates(51.45, -2.59, "Park Street")
        vm.category(StreetCategory.POTHOLE); vm.description("A pothole at the crossing")
        vm.address("qqqzzz nowhere")
        assertFalse(vm.submit())
        vm.movePin(51.45, -2.59)
        assertTrue(vm.submit())
        assertFalse(vm.selectedReport.value!!.locationLabel.contains("qqqzzz"))
        assertEquals(51.45, vm.selectedReport.value!!.latitude, 0.0)
    }

    @Test fun missedPermitReminderUsesNextMorningNotAPastDateOrImmediateNotification() {
        val now = LocalDateTime.of(2026, 12, 9, 16, 0)
        val expiry = LocalDate.of(2026, 12, 15)
        assertEquals(LocalDateTime.of(2026, 12, 10, 9, 0), ReminderTiming.scheduledTime(now, expiry))
        assertTrue(ReminderTiming.delayUntilReminder(now, expiry)!!.seconds > 0)
        assertEquals(LocalDateTime.of(2026, 12, 9, 9, 0), ReminderTiming.scheduledTime(now.withHour(8), expiry))
        assertNull(ReminderTiming.scheduledTime(now, now.toLocalDate()))
    }

    @Test fun liveFeedDisablesUnsupportedFiltersButKeepsSupportedOnes() {
        val parks = ParkingRepository().carParks.filter { it.type == ParkingType.CAR_PARK }.map { it.copy(hasEvCharging = false, isReal = true) }
        val state = ParkingUiState(parks, feedStatus = FeedStatus.ONLINE)
        assertFalse(ParkingFinderFilter.PARK_AND_RIDE in state.availableFilters)
        assertFalse(ParkingFinderFilter.EV_CHARGING in state.availableFilters)
        assertTrue(ParkingFinderFilter.ALL in state.availableFilters)
        assertFalse(state.isEmpty)
        assertTrue(ParkingFinderFilter.EV_CHARGING in state.copy(allCarParks = listOf(parks.first().copy(hasEvCharging = true))).availableFilters)
    }
}
