package com.example.mobileapplication

import com.example.mobileapplication.data.model.Role
import org.junit.rules.RuleChain
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.Assume.assumeTrue
import java.io.File

/** End-to-end checks on the combined build. Screenshots are retained in app-private files. */
@org.junit.runner.RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
class PhaseFourUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    // Signs in as the demo resident before the activity starts, so the test begins on Home rather than Login.
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    private fun SemanticsNodeInteraction.reveal(): SemanticsNodeInteraction {
        if (!isDisplayed()) performScrollTo()
        return this
    }
    /** The permit tests start with a permit already added. */
    @org.junit.Before fun addAPermit() = kotlinx.coroutines.runBlocking {
        com.example.mobileapplication.data.repository.DataStorePermitStore(InstrumentationRegistry.getInstrumentation().targetContext)
            .savePermit(com.example.mobileapplication.data.repository.SamplePermit.permit)
    }
    private fun tab(label: String) {
        ui.waitUntil(15_000) { runCatching {
            ui.onAllNodes(hasText(label) and isSelectable()).fetchSemanticsNodes().isNotEmpty()
        }.getOrDefault(false) }
        ui.onNode(hasText(label) and isSelectable()).reveal().performClick()
    }
    private fun tap(text: String) = ui.onNodeWithText(text).performClick()
    private fun screenshot(name: String) {
        ui.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val output = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
        val dir = (output?.let { File(it) }
            ?: File(instrumentation.targetContext.filesDir, "phase4-evidence")).apply { mkdirs() }
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        try {
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }

    @Test fun parkingFiltersDetailsAndPermitRemainReachable() {
        tab("Parking"); tap("Find parking")
        ui.onNodeWithText("Search car parks").assertExists()
        ui.waitUntil(45_000) { com.example.mobileapplication.data.repository.ParkingRepository.getLiveInstance(InstrumentationRegistry.getInstrumentation().targetContext).carParks.isNotEmpty() }
        ui.onNodeWithText("EV charging").reveal().assertIsNotEnabled()
        screenshot("01-parking-ev")
        ui.onNode(hasText("All") and isSelectable()).performClick()
        ui.onNodeWithText("Search car parks").performTextInput("Trenchard")
        ui.onNodeWithText("Search car parks").performImeAction()
        ui.waitUntil(45_000) { ui.onAllNodesWithText("Trenchard Street").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Trenchard Street").performScrollTo().performClick()
        screenshot("01b-parking-details-transition")
        ui.onNodeWithText("Parking details").assertIsDisplayed()
        ui.onNodeWithText("Directions").reveal().performClick()
        ui.onNodeWithText("Open in Google Maps?").assertIsDisplayed()
        screenshot("02-directions-confirm")
        tap("Cancel")
        androidx.test.espresso.Espresso.pressBack()
        ui.onNodeWithText("Permit zones").reveal().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText("Remind me before it expires").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Your resident's permit").reveal().assertIsDisplayed()
        screenshot("03-permit")
    }

    @Test fun streetValidationSubmissionAndStatus() {
        try {
        tab("Streets"); tap("Report a street issue")
        ui.onNodeWithText("Submit report").reveal().performClick()
        ui.onNodeWithText("Enter a description.").assertExists()
        screenshot("04-street-validation")
        ui.onNodeWithText("Pothole").reveal().performClick()
        ui.onNode(hasSetTextAction() and hasText("Description (required)")).reveal()
            .performTextInput("Fictional Phase 4 regression report near a sample crossing.")
        ui.onNodeWithTag("street-map-tap").reveal().performTouchInput { click(center) }
        ui.waitUntil(15_000) { ui.onAllNodes(hasText("Submit report") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Submit report").reveal().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText("Your street report has been received").fetchSemanticsNodes().isNotEmpty() }
        screenshot("05-street-saved")
        ui.onNodeWithText("View report status").reveal().performClick()
        ui.onNodeWithText("Report status").assertIsDisplayed()
        screenshot("06-street-status")
        } catch (failure: Throwable) { android.util.Log.e("Phase4Failure", "Original test failure", failure); throw failure }
    }

    @Test fun sharedNavigationAndRentIntegration() {
        tab("Housing")
        ui.onNodeWithText("Rent account").reveal().performClick()
        ui.onNodeWithText("Pay rent").reveal().assertIsDisplayed()
        screenshot("07-rent-integration")
        tab("Streets")
        ui.onNodeWithText("My reports").reveal().performClick()
        tap("Fixed")
        ui.onNodeWithText("No reports match this filter.").assertIsDisplayed()
        screenshot("08-reports-empty")
        tab("Home")
        screenshot("09-home-integration")
    }

    @Test fun deniedPermissionsKeepCoreFlowsUsable() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("permissionMode") == "denied")
        kotlinx.coroutines.runBlocking { com.example.mobileapplication.data.repository.DataStorePermitStore(InstrumentationRegistry.getInstrumentation().targetContext).setReminderEnabled(false) }
        tab("Parking"); tap("Find parking")
        ui.onNodeWithContentDescription("Use my location").performClick()
        ui.onNodeWithText("Location not allowed").assertIsDisplayed()
        screenshot("10-location-denied")
        tap("OK")
        ui.onNodeWithText("Permit zones").reveal().performClick()
        ui.onNodeWithText("Remind me before it expires").reveal().performClick()
        ui.onNodeWithText("Notifications are off").assertIsDisplayed()
        screenshot("11-notifications-denied")
        tap("Not now")
        tab("Streets"); tap("Report a street issue")
        ui.onNodeWithText("Add photo").reveal().performClick()
        ui.onNodeWithText("Camera not allowed").assertIsDisplayed()
        screenshot("12-camera-denied")
        tap("Open app settings")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // Allow the external Settings activity to finish its transition before changing permission.
        android.os.SystemClock.sleep(3_000)
        screenshot("12a-app-settings")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(
            "pm grant ${instrumentation.targetContext.packageName} android.permission.CAMERA"
        )).use { it.readBytes() }
        android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand("input keyevent 4")).use { it.readBytes() }
        waitForShutter()
        screenshot("12b-camera-settings-return")
        ui.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.street_camera_close)).performClick()
        ui.onNodeWithText("Submit report").assertExists()
    }

    /** The shutter is enabled only once the camera preview is showing. */
    private fun waitForShutter() = ui.waitUntil(30000) {
        runCatching { ui.onAllNodes(hasContentDescription("Take photo") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            .getOrDefault(false)
    }

    @Test fun cameraCaptureAndRemoval() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("permissionMode") == "allowed")
        tab("Streets"); tap("Report a street issue")
        ui.onNodeWithText("Add photo").reveal().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithContentDescription("Take photo").fetchSemanticsNodes().isNotEmpty() }
        waitForShutter()
        ui.onAllNodesWithContentDescription("Switch camera").fetchSemanticsNodes().firstOrNull()?.let {
            ui.onNodeWithContentDescription("Switch camera").performClick()
            // Give the first camera time to stop, then wait for the other one's preview.
            Thread.sleep(2000)
            waitForShutter()
        }
        screenshot("13-camera")
        ui.onNodeWithContentDescription("Take photo").performClick()
        ui.waitUntil(15000) { ui.onAllNodesWithContentDescription("Remove photo 1").fetchSemanticsNodes().isNotEmpty() }
        screenshot("14-photo-attached")
        ui.onNodeWithContentDescription("Remove photo 1").reveal().performClick()
        ui.onNodeWithContentDescription("Remove photo 1").assertDoesNotExist()
    }

    @Test fun permittedLocationSortsResults() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("permissionMode") == "allowed")
        tab("Parking"); tap("Find parking")
        ui.onNodeWithContentDescription("Use my location").performClick()
        ui.waitUntil(15000) { ui.onAllNodesWithText("Nearest car parks")
            .fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Nearest car parks").reveal().assertIsDisplayed()
        screenshot("15-location-sorted")
    }

    @Test fun permitReminderAcrossReboot() {
        val mode = InstrumentationRegistry.getArguments().getString("reminderMode")
        assumeTrue(mode == "enable" || mode == "verify")
        tab("Parking")
        ui.onNodeWithText("Permit zones").reveal().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText("Remind me before it expires").fetchSemanticsNodes().isNotEmpty() }
        val toggle = ui.onNodeWithText("Remind me before it expires").reveal()
        if (mode == "enable") toggle.performClick()
        ui.waitUntil(10000) {
            ui.onAllNodes(isToggleable() and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        toggle.assertIsOn()
        val manager = androidx.work.WorkManager.getInstance(InstrumentationRegistry.getInstrumentation().targetContext)
        val name = "resident_permit_expiry_reminder"
        org.junit.Assert.assertTrue(manager.getWorkInfosForUniqueWork(name).get().any { it.state == androidx.work.WorkInfo.State.ENQUEUED })
        screenshot(if (mode == "enable") "16-reminder-enabled" else "17-reminder-after-reboot")
        if (mode == "verify") {
            toggle.performClick()
            ui.waitUntil(10000) { ui.onAllNodes(isToggleable() and isOff()).fetchSemanticsNodes().isNotEmpty() }
            org.junit.Assert.assertTrue(manager.getWorkInfosForUniqueWork(name).get().none { it.state == androidx.work.WorkInfo.State.ENQUEUED })
        }
    }
}
