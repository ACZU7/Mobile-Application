package com.example.mobileapplication.ui.streetissues

import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.data.repository.StreetReportRepository
import com.example.mobileapplication.ui.parking.GeoPoint
import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceUntilIdle
import java.time.LocalDate

class StreetIssuesTest {
    @get:org.junit.Rule val dispatcher = com.example.mobileapplication.testutil.MainDispatcherRule()
    private fun repository(samples: Boolean = true) = StreetReportRepository({ LocalDate.of(2026, 10, 30) }, samples)
    private fun valid() = StreetFormState(StreetCategory.POTHOLE, "A fictional pothole by the crossing.", locationLabel = "Park Street", pinPlaced = true)
    @Test fun categoryRequired() = runTest { assertEquals(R.string.street_error_category, StreetReportValidator.validate(valid().copy(category = null)).categoryError) }
    @Test fun descriptionRequired() = runTest { assertEquals(R.string.street_error_required, StreetReportValidator.validate(valid().copy(description = "  ")).descriptionError) }
    @Test fun minimumLength() = runTest {
        assertEquals(R.string.street_error_short, StreetReportValidator.validate(valid().copy(description = "123456789")).descriptionError)
        assertTrue(StreetReportValidator.validate(valid().copy(description = "1234567890")).isValid)
    }
    @Test fun maximumLength() = runTest {
        assertTrue(StreetReportValidator.validate(valid().copy(description = "x".repeat(500))).isValid)
        assertEquals(R.string.street_error_long, StreetReportValidator.validate(valid().copy(description = "x".repeat(501))).descriptionError)
    }
    @Test fun minimumIgnoresWhitespace() = runTest { assertFalse(StreetReportValidator.validate(valid().copy(description = "  short  ")).isValid) }
    @Test fun blankLocationRejected() = runTest { assertEquals(R.string.street_error_location, StreetReportValidator.validate(valid().copy(locationLabel = " ")).locationError) }
    @Test fun referenceFormat() = runTest { assertEquals("SR-2026-0004", StreetReportRepository.formatReference(2026, 4)) }
    @Test fun saveRetrieveAndUniqueReferences() = runTest {
        val repo = repository()
        val first = repo.save(StreetCategory.GRAFFITI, " Fictional graffiti on wall ", "Demo road")
        val second = repo.save(StreetCategory.POTHOLE, "Fictional road damage", "Demo road")
        assertEquals("SR-2026-0004", first.reference)
        assertEquals("SR-2026-0005", second.reference)
        assertEquals(first, repo.get(first.reference))
        assertEquals("Fictional graffiti on wall", first.description)
        assertEquals(StreetStatus.SUBMITTED, first.status)
        assertNull(repo.get("missing"))
        assertEquals(second, repo.reports.value.first())
    }
    @Test fun validSubmission() = runTest {
        val repo = repository(); val vm = StreetIssuesViewModel(repo)
        vm.category(StreetCategory.FLY_TIPPING); vm.description("  Fictional dumped rubbish  "); vm.coordinates(51.45, -2.59, "Demo lane")
        assertTrue(vm.submit())
        assertEquals("SR-2026-0004", vm.selectedReport.value?.reference)
        assertEquals("Demo lane", vm.selectedReport.value?.locationLabel)
        assertEquals("Fictional dumped rubbish", vm.selectedReport.value?.description)
        assertEquals(StreetFormState(), vm.formState.value)
        assertEquals(3, repo.reports.value.size)
    }
    @Test fun invalidSubmissionSavesNothingAndCanRecover() = runTest {
        val repo = repository(); val vm = StreetIssuesViewModel(repo)
        assertFalse(vm.submit()); assertEquals(2, repo.reports.value.size); assertNull(vm.selectedReport.value)
        assertNotNull(vm.formState.value.categoryError)
        vm.category(StreetCategory.POTHOLE); vm.description("Fictional pothole at crossing")
        assertNull(vm.formState.value.categoryError); assertNull(vm.formState.value.descriptionError)
        vm.coordinates(51.45, -2.59, "Park Street")
        assertTrue(vm.submit())
    }
    @Test fun overlongSubmissionPreservesInput() = runTest {
        val repo = repository(); val vm = StreetIssuesViewModel(repo)
        vm.category(StreetCategory.POTHOLE); vm.description("x".repeat(501))
        assertFalse(vm.submit()); assertEquals(501, vm.formState.value.description.length); assertEquals(2, repo.reports.value.size)
    }
    @Test fun filtersEveryStatusAndAll() = runTest {
        val reports = repository().reports.value
        assertEquals(reports, StreetIssuesViewModel.filtered(reports, null))
        StreetStatus.entries.forEach { status -> assertTrue(StreetIssuesViewModel.filtered(reports, status).all { it.status == status }) }
        assertEquals(1, StreetIssuesViewModel.filtered(reports, StreetStatus.IN_PROGRESS).size)
    }
    @Test fun emptyFilterResults() = runTest { assertTrue(StreetIssuesViewModel.filtered(repository().reports.value, StreetStatus.FIXED).isEmpty()) }
    @Test fun emptyRepository() = runTest { assertTrue(StreetIssuesViewModel.filtered(repository(false).reports.value, null).isEmpty()) }
    @Test fun filterAndSelectionEvents() = runTest {
        val repo = repository(); val vm = StreetIssuesViewModel(repo)
        vm.filter(StreetStatus.IN_PROGRESS); assertEquals(StreetStatus.IN_PROGRESS, vm.filter.value)
        vm.filter(null); assertNull(vm.filter.value)
        vm.select("SR-2026-0003"); assertEquals(repo.get("SR-2026-0003"), vm.selectedReport.value)
    }
    @Test fun changingTheAddressMovesThePinAndIsSavedWithTheReport() = runTest {
        val repo = repository(); val vm = StreetIssuesViewModel(repo) { GeoPoint(51.4770, -2.5890) }
        vm.address(" Gloucester Road ")
        assertEquals("Gloucester Road", vm.formState.value.locationLabel)
        assertEquals(51.4770, vm.formState.value.latitude, 0.0)
        vm.category(StreetCategory.POTHOLE); vm.description("A pothole at the crossing")
        assertTrue(vm.submit())
        assertEquals(51.4770, vm.selectedReport.value!!.latitude, 0.0)
        assertEquals(-2.5890, vm.selectedReport.value!!.longitude, 0.0)
    }
    @Test fun unknownAddressNeedsThePinToBePlacedByHand() = runTest {
        val vm = StreetIssuesViewModel(repository()) { null }
        vm.category(StreetCategory.POTHOLE); vm.description("A pothole at the crossing")
        vm.address("Nowhere Lane")
        assertTrue(vm.formState.value.addressNotFound)
        assertFalse(vm.submit())
        assertEquals(R.string.street_error_pin, vm.formState.value.locationError)
        vm.movePin(51.46, -2.60)
        advanceUntilIdle()
        assertFalse(vm.submit())
        assertTrue(vm.formState.value.locationLabel.isBlank())
    }
    @Test fun currentLocationAfterAnUnknownAddressIsAccepted() = runTest {
        val vm = StreetIssuesViewModel(repository()) { null }
        vm.address("Nowhere Lane"); vm.coordinates(51.46, -2.60, "Your current location")
        assertFalse(vm.formState.value.addressNotFound)
        assertTrue(vm.formState.value.pinPlaced)
    }
    @Test fun pinLookupSavesTheStreetForStaffAndLatestSelectionWins() = runTest {
        val repo = repository(false)
        val finder = object : AddressFinder {
            override suspend fun find(address: String): GeoPoint? = null
            override suspend fun streetAt(latitude: Double, longitude: Double): String {
                kotlinx.coroutines.delay(if (latitude == 51.45) 100 else 10)
                return if (latitude == 51.45) "Park Street, Bristol" else "Nelson Street, Bristol"
            }
        }
        val vm = StreetIssuesViewModel(repo, addressFinder = finder)
        vm.category(StreetCategory.POTHOLE); vm.description("A pothole at the crossing")
        vm.movePin(51.45, -2.60)
        assertFalse(vm.submit())
        vm.movePin(51.46, -2.59)
        advanceUntilIdle()
        assertTrue(vm.submit())
        assertEquals("Nelson Street, Bristol", repo.reports.value.single().locationLabel)
    }
    @Test fun mainStreetsAreFoundWithoutTheInternet() {
        assertNotNull(BristolStreets.find("12 Gloucester Road, Bristol"))
        assertNull(BristolStreets.find("Nowhere Lane"))
    }
    @Test fun discardEmptiesAHalfFilledForm() = runTest {
        val vm = StreetIssuesViewModel(repository())
        assertFalse(vm.formState.value.hasChanges)
        vm.description("Half"); assertTrue(vm.formState.value.hasChanges)
        vm.discard(); assertEquals(StreetFormState(), vm.formState.value)
    }
    @Test fun everyFailedSubmitIsCountedSoTheScreenScrollsAgain() = runTest {
        val vm = StreetIssuesViewModel(repository())
        vm.submit(); vm.submit()
        assertEquals(2, vm.formState.value.failedSubmits)
    }
    @Test fun sampleReportsAreInDifferentPlaces() {
        val samples = repository().reports.value
        assertEquals(samples.size, samples.map { it.latitude to it.longitude }.distinct().size)
    }
}
