package com.example.mobileapplication

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.RepairRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import java.io.File

/** Exercises the new attachment journey through the real camera and Room-backed app. */
class AssessmentImprovementsUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun tap(text: String) {
        val node = ui.onNodeWithText(text)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }
    private fun waitFor(text: String) = ui.waitUntil(15_000) {
        ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    private fun screenshot(name: String) {
        ui.waitForIdle()
        val dir = File(instrumentation.targetContext.filesDir, "assessment-evidence").apply { mkdirs() }
        instrumentation.uiAutomation.takeScreenshot().also { image ->
            File(dir, "$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
            image.recycle()
        }
    }
    @Test fun repairCameraPhotoIsSavedAndShownOnConfirmationAndProgress() = runBlocking {
        // Set up the camera fixture on the emulator; permission-denied journeys are tested separately.
        android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(
            "pm grant ${instrumentation.targetContext.packageName} android.permission.CAMERA"
        )).use { it.readBytes() }
        val description = "Fictional leaking tap ${java.util.UUID.randomUUID().toString().take(8)}"
        waitFor("Report a repair")
        tap("Report a repair")
        tap("Kitchen"); tap("Next")
        tap("Leak or water damage")
        ui.onNodeWithText("Describe the problem").performScrollTo().performTextInput(description)
        tap("Next")
        waitFor("Add photo"); tap("Add photo")
        // The shutter is enabled only once the camera preview is showing.
        ui.waitUntil(30_000) { ui.onAllNodes(hasContentDescription("Take photo") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Take photo").performClick()
        ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription("Remove photo 1").fetchSemanticsNodes().isNotEmpty() }
        ui.waitUntil(10_000) { ui.onAllNodesWithTag("photo-ready").fetchSemanticsNodes().isNotEmpty() }
        screenshot("01-repair-photo-step")
        tap("Next")
        tap(instrumentation.targetContext.getString(R.string.housing_appointment_morning)); tap("Submit repair request")
        ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription(instrumentation.targetContext.getString(R.string.housing_photo_description, 1)).fetchSemanticsNodes().isNotEmpty() }
        screenshot("02-repair-confirmation-photo")
        val request = RepairRepository.getInstance(instrumentation.targetContext).requests.first()
            .first { it.description == description }
        assertTrue(request.photoUris.isNotEmpty())
        assertTrue(File(android.net.Uri.parse(request.photoUris.first()).path!!).isFile)
        tap("View progress")
        ui.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.housing_photo_description, 1)).assertExists()
        screenshot("03-repair-progress-photo")
    }
    @Test fun streetFormOffersLocationWithoutBlockingManualReporting() {
        waitFor("Report a street issue"); tap("Report a street issue")
        ui.onNodeWithText("Use my location").performScrollTo().assertIsDisplayed()
        screenshot("04-street-location-action")
        tap("Submit report")
        ui.onNodeWithText("Submit report").assertExists()
    }
    @Test fun parkingSearchCombinesWithFiltersAndCanBeCleared() {
        waitFor("Find parking"); tap("Find parking")
        val label = instrumentation.targetContext.getString(R.string.parking_search_hint)
        ui.onNodeWithText(label).performTextInput("NO_MATCH_9384")
        ui.onNodeWithText(label).performImeAction()
        ui.onNodeWithText(instrumentation.targetContext.getString(R.string.parking_empty_title)).assertIsDisplayed()
        ui.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.parking_clear_search)).assertExists()
        screenshot("05-parking-search-empty")
        ui.onNodeWithContentDescription(instrumentation.targetContext.getString(R.string.parking_clear_search)).performClick()
        ui.onNodeWithText(label).performTextInput("Trenchard")
        ui.onNodeWithText(label).performImeAction()
        ui.waitUntil(45_000) { ui.onAllNodesWithText("Trenchard Street").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Trenchard Street").assertIsDisplayed()
        screenshot("06-parking-search-result")
    }
}
