package com.example.mobileapplication

import com.example.mobileapplication.data.model.Role
import org.junit.rules.RuleChain
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.repository.*
import com.example.mobileapplication.data.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.io.File

class DashboardUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    // Signs in as the demo admin before the activity starts, so the test begins in the admin section rather than Login.
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.ADMIN)).around(ui)
    private fun tab(label: String) = ui.onNode(hasText(label) and isSelectable()).performClick()
    private fun tap(text: String) {
        val node = if (text in listOf("Home", "Parking", "Streets", "Housing", "Profile", "Reports", "Repairs", "Analytics", "Account"))
            ui.onNode(hasText(text) and isSelectable()) else ui.onNodeWithText(text)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }
    private fun screenshot(name: String) {
        ui.waitForIdle()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val mode = InstrumentationRegistry.getArguments().getString("evidenceMode")
        val dir = File(context.filesDir, if (mode == "responsive") "final-evidence/responsive" else "final-evidence").apply { mkdirs() }
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
    @Test fun staffStatusAndParkingEditsReachResidentScreens() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repo = StreetReportRepository.getInstance(context)
        val parking = ParkingRepository.getInstance(context)
        repo.load()
        val report = repo.reports.value.first()
        val original = report.status
        val park = parking.carParks.first()
        val desired = if (original == StreetStatus.FIXED) StreetStatus.SUBMITTED else StreetStatus.FIXED
        try {
            // Admins start on the Reports tab of their own section.
            ui.waitUntil(10000) { ui.onAllNodesWithText("All statuses").fetchSemanticsNodes().isNotEmpty() }
            ui.onNode(hasText("Reports") and isSelectable()).assertIsSelected()
            screenshot("01-admin-reports")
            screenshot("02-staff-reports")
            // Select just the first report using its current category and status filters.
            val currentLabel = context.getString(original.labelRes)
            ui.onAllNodes(hasText(currentLabel) and hasClickAction()).onFirst().performScrollTo().performClick()
            ui.onNodeWithText(context.getString(desired.labelRes)).performClick()
            ui.onAllNodesWithText("Update").onFirst().performClick()
            ui.waitUntil(10000) { repo.get(report.reference)?.status == desired }
            screenshot("03-status-updated")
            tap("Map"); screenshot("04-staff-map")
            tap("Analytics"); screenshot("05-staff-analytics")
            tab("Parking")
            ui.onAllNodesWithText("Edit").onFirst().performClick()
            ui.onNodeWithText("Spaces (0–10,000)").performTextReplacement("-1")
            tap("Update")
            ui.onNodeWithText("Enter whole spaces from 0 to 10,000 and a price from 0 to 100 with up to two decimal places.").assertExists()
            ui.onNodeWithText("Spaces (0–10,000)").performTextReplacement("17")
            ui.onNodeWithText("Hourly price (£0–£100)").performTextReplacement("3.25")
            tap("Update")
            ui.waitUntil(10000) { parking.carParks.first().sampleSpaces == 17 }
            ui.waitUntil(10000) { ui.onAllNodesWithText("Edit car park").fetchSemanticsNodes().isEmpty() }
            screenshot("06-parking-updated")
            val reopened = ParkingRepository(context.getSharedPreferences("parking_samples", 0))
            assertEquals(17, reopened.carParks.first().sampleSpaces)
            assertEquals(3.25, reopened.carParks.first().sampleHourlyPrice, 0.001)
            // The resident screens are outside the admin section: sign out and back in as a resident to check them.
            tap("Account"); tap("Sign out")
            ui.waitUntil(10000) { ui.onAllNodesWithText("Continue as guest").fetchSemanticsNodes().isNotEmpty() }
            com.example.mobileapplication.data.repository.AuthRepository.getInstance(context).signIn("resident@example.com", "Resident-Demo-2026")
            ui.waitUntil(10000) { ui.onAllNodes(hasText("Streets") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
            tab("Streets"); tap("My reports")
            ui.onAllNodesWithText(context.getString(desired.labelRes)).onFirst().assertExists()
            screenshot("07-resident-status")
            tab("Parking"); tap("Find parking")
            ui.onNodeWithText("17 spaces", substring = true).assertExists()
        } finally {
            repo.updateStatus(report.reference, original)
            parking.updateSample(park.id, park.sampleSpaces, park.sampleHourlyPrice, park.hasEvCharging, park.category)
        }
        Unit
    }
}
