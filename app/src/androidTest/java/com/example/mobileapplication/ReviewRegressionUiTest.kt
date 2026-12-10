package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.data.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class ReviewRegressionUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun waitFor(text: String) = ui.waitUntil(45_000) { ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun tab(text: String) = ui.onNode(hasText(text) and isSelectable()).performClick()
    private fun tap(text: String) {
        val node = ui.onNodeWithText(text)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }

    @Test fun signOutAndGuestEntryPreserveDetailsButHideThemUntilResidentSignsBackIn() = runBlocking {
        val profiles = DataStoreProfileRepository(context)
        val saved = UserProfile("Casey Retained", "casey@example.com", "BS1 5TR", "ZZ99ZZZ")
        profiles.save(saved)
        DataStorePermitStore(context).savePermit(SamplePermit.permit)
        waitFor("Casey")
        tab("Profile"); tap("Sign out"); tap("Yes, sign out"); waitFor("Continue as guest")
        assertTrue(profiles.profile.first().isEmpty)
        tap("Continue as guest"); waitFor("Find parking")
        ui.onAllNodesWithText("Casey", substring = true).assertCountEquals(0)
        assertTrue(profiles.profile.first().isEmpty)
        val auth = AuthRepository.getInstance(context)
        auth.signOut(); waitFor("Continue as guest")
        auth.signIn("admin@example.com", "Admin-Demo-2026")
        waitFor("Reports")
        assertNotEquals(saved, profiles.profile.first())
        profiles.save(UserProfile(name = "Staff Separate"))
        auth.signOut(); waitFor("Continue as guest")
        auth.signIn("resident@example.com", "Resident-Demo-2026")
        waitFor("Casey")
        tap("Permit zones"); waitFor("ZZ99 ZZZ")
        assertEquals(saved, profiles.profile.first())
    }

    @Test fun guestSubmissionNeverAppearsInResidentHomeOrMyReports() = runBlocking {
        val auth = AuthRepository.getInstance(context)
        auth.signOut(); waitFor("Continue as guest"); tap("Continue as guest")
        waitFor("Find parking"); tab("Streets"); tap("Report a street issue")
        tap("Pothole")
        val description = "Private guest issue regression ${System.nanoTime()}"
        ui.onNode(hasSetTextAction() and hasText("Description (required)")).performScrollTo().performTextReplacement(description)
        tap("Edit address")
        ui.onNode(hasSetTextAction() and hasText("Address")).performTextReplacement("Nelson Street, Bristol")
        tap("Save")
        ui.waitUntil(15_000) { ui.onAllNodes(hasText("Submit report") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        tap("Submit report"); waitFor("Your street report has been received")
        val repo = StreetReportRepository.getInstance(context)
        val guest = repo.reports.value.single { it.description == description }
        assertNull(guest.ownerEmail)
        tap("View report status"); waitFor("Report status")
        ui.onNodeWithText(description).performScrollTo().assertIsDisplayed()
        auth.signOut(); waitFor("Continue as guest")
        auth.signIn("resident@example.com", "Resident-Demo-2026")
        waitFor("Find parking")
        ui.onAllNodesWithText(description).assertCountEquals(0)
        tab("Streets"); tap("My reports"); waitFor("My reports")
        ui.onAllNodesWithText(description).assertCountEquals(0)
        assertNotNull(repo.get(guest.reference))
    }
}

/** Run with adb wm size 720x1280 and the normal density to reproduce the reported narrow viewport. */
class ReviewSmallScreenUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    private fun waitFor(text: String) = ui.waitUntil(60_000) { ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun tap(text: String) {
        val node = ui.onNodeWithText(text)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }
    @Test fun finderAndPermitRemainFullWidthAndReachableOnNarrowScreens() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            DataStorePermitStore(context).savePermit(SamplePermit.permit)
            DataStoreProfileRepository(context).updateVehicleRegistration("AB12CDE")
        }
        waitFor("Find parking"); tap("Find parking")
        ui.onNode(hasSetTextAction() and hasText("Search car parks")).performTextInput("Trenchard")
        ui.onNode(hasSetTextAction() and hasText("Search car parks")).performImeAction()
        waitFor("Trenchard Street")
        ui.onNodeWithTag("parking_results_list").performScrollToNode(hasText("Trenchard Street"))
        ui.waitForIdle()
        val row = ui.onNodeWithText("Trenchard Street")
        screenshot("parking-before-assert")
        row.assertIsDisplayed()
        assertTrue(row.fetchSemanticsNode().boundsInRoot.width > 100f)
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        ui.onNodeWithText("Trenchard Street", useUnmergedTree = true).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue("Car park name is fully readable", layouts.single().let { it.lineCount <= 2 && (0 until it.lineCount).none { line -> it.isLineEllipsized(line) } })
        screenshot("parking")
        if (ui.activity.resources.configuration.fontScale > 1.3f) ui.onNodeWithTag("parking_results_list").performScrollToIndex(0)
        tap("Permit zones"); waitFor("Your resident's permit")
        if (ui.onAllNodesWithText("Show zone and permit details").fetchSemanticsNodes().isNotEmpty()) tap("Show zone and permit details")
        ui.onNodeWithText("Your resident's permit").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("AB12 CDE").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Change my permit").performScrollTo().assertIsDisplayed()
        ui.onAllNodesWithContentDescription("Back").assertCountEquals(1)
        ui.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        screenshot("permit")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val housingTab = ui.onNode(hasText("Housing") and isSelectable())
        if (!housingTab.isDisplayed()) housingTab.performScrollTo()
        housingTab.performClick()
        tap("Report a repair")
        waitFor(context.getString(R.string.housing_room_title))
        ui.onNodeWithText(context.getString(R.string.housing_room_kitchen)).let { if (!it.isDisplayed()) it.performScrollTo(); it.assertIsDisplayed() }
        screenshot("repair-room")
        tap(context.getString(R.string.housing_room_kitchen))
        tap(context.getString(R.string.housing_form_next))
        waitFor(context.getString(R.string.housing_problem_title))
        ui.onNodeWithText(context.getString(R.string.housing_issue_leak)).let { if (!it.isDisplayed()) it.performScrollTo(); it.assertIsDisplayed() }
        screenshot("repair-problem")
        runBlocking { DataStoreProfileRepository(context).updateVehicleRegistration("") }
        val streetsTab = ui.onNode(hasText("Streets") and isSelectable())
        if (!streetsTab.isDisplayed()) streetsTab.performScrollTo()
        streetsTab.performClick()
        tap("Clean Air Zone")
        ui.onNodeWithContentDescription(context.getString(R.string.caz_plate_label)).assertExists()
        screenshot("caz-top")
        ui.onNodeWithContentDescription(context.getString(R.string.caz_plate_label)).performScrollTo().assertIsDisplayed()
        screenshot("caz")
    }
    private fun screenshot(name: String) {
        ui.mainClock.advanceTimeBy(500)
        ui.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        Thread.sleep(1_500)
        instrumentation.waitForIdleSync()
        val folder = java.io.File(instrumentation.targetContext.filesDir, "review-evidence").apply { mkdirs() }
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        java.io.File(folder, "${InstrumentationRegistry.getArguments().getString("reviewSize") ?: "default"}-$name.png").outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
