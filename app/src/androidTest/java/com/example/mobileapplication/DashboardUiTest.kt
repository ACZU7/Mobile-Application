package com.example.mobileapplication

import com.example.mobileapplication.data.model.Role
import org.junit.rules.RuleChain
import android.graphics.Bitmap
import androidx.compose.ui.test.*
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
    @Test fun aStaffMapPinOpensTheMatchingReport() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repo = StreetReportRepository.getInstance(context)
        repo.load()
        val fixture = repo.reports.value.find { it.description == "Map selection regression fixture" }
            ?: repo.save(StreetCategory.POTHOLE, "Map selection regression fixture", "North Bristol test point", latitude = 51.52, longitude = -2.70, ownerEmail = "resident@example.com")
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Map").fetchSemanticsNodes().isNotEmpty() }
        tap("Map")
        ui.onNodeWithContentDescription(context.getString(R.string.staff_map_description)).performScrollTo()
        var expectedReference = ""
        androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(org.osmdroid.views.MapView::class.java))
            .perform(androidx.test.espresso.action.GeneralClickAction(androidx.test.espresso.action.Tap.SINGLE, { view ->
                val map = view as org.osmdroid.views.MapView
                val marker = map.overlays.filterIsInstance<org.osmdroid.views.overlay.Marker>().first { kotlin.math.abs(it.position.latitude - fixture.latitude) < 0.000001 && kotlin.math.abs(it.position.longitude - fixture.longitude) < 0.000001 }
                expectedReference = marker.title
                val markers = map.overlays.filterIsInstance<org.osmdroid.views.overlay.Marker>()
                val pixels = markers.map { map.projection.toPixels(it.position, null).let { p -> p.x to p.y } }
                val icon = marker.icon as android.graphics.drawable.BitmapDrawable
                val index = markers.indexOf(marker)
                val offset = com.example.mobileapplication.ui.maps.MapFraming.separate(pixels, icon.bitmap.width, icon.bitmap.height)[index]
                val pixel = pixels[index]
                val origin = IntArray(2).also { map.getLocationOnScreen(it) }
                floatArrayOf(origin[0] + pixel.first + offset.first.toFloat(), origin[1] + pixel.second + offset.second - icon.bitmap.height / 2f)
            }, androidx.test.espresso.action.Press.FINGER))
        screenshot("staff-map-before-assert")
        ui.waitUntil(10_000) { ui.onAllNodes(hasText(expectedReference) and hasAnyAncestor(isDialog())).fetchSemanticsNodes().isNotEmpty() }
        ui.onNode(hasText(expectedReference) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        screenshot("staff-map-selection")
        ui.onNodeWithText(context.getString(R.string.permit_live_close)).performClick()
        Unit
    }

    @Test fun staffStatusUpdatesReachResidentsAndParkingEditingIsAbsent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repo = StreetReportRepository.getInstance(context)
        repo.load()
        val report = repo.save(com.example.mobileapplication.data.model.StreetCategory.POTHOLE, "Staff status ownership regression", "Nelson Street", ownerEmail = "resident@example.com")
        val original = report.status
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
            ui.onAllNodes(hasText("Parking") and isSelectable()).assertCountEquals(0)
            ui.onAllNodesWithText("Edit sample").assertCountEquals(0)
            // The resident screens are outside the admin section: sign out and continue as a guest to check them.
            tap("Account"); tap("Sign out"); tap("Confirm sign out")
            ui.waitUntil(10000) { ui.onAllNodesWithText("Continue as guest").fetchSemanticsNodes().isNotEmpty() }
            AuthRepository.getInstance(context).signIn("resident@example.com", "Resident-Demo-2026")
            ui.waitUntil(10000) { ui.onAllNodes(hasText("Streets") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
            tap("Streets"); tap("My reports")
            ui.onAllNodesWithText(context.getString(desired.labelRes)).onFirst().assertExists()
            screenshot("07-resident-status")
        } finally {
            repo.updateStatus(report.reference, original)
        }
        Unit
    }
}
