package com.example.mobileapplication

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/**
 * First-time user review, issues 12 and 15: Back from Rent account and the Clean Air Zone
 * checker returns to where they were opened, and the rent reminder opens Rent account.
 */
class BackAndReminderUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun waitFor(text: String) =
        ui.waitUntil(10_000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    private fun tap(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
    private fun tab(label: String) = ui.onNode(hasText(label) and isSelectable()).performClick()
    private fun assertTab(label: String) = ui.onNode(hasText(label) and isSelectable()).assertIsSelected()
    private fun tapReminder() = ui.activity.startActivity(MainActivity.rentAccountIntent(context))

    @Test
    fun openedFromHome_backReturnsHome() {
        listOf("Rent account" to "Pay rent", "Clean Air Zone" to "Check vehicle").forEach { (tile, screen) ->
            waitFor("Find parking")
            tap(tile)
            waitFor(screen)
            ui.onNodeWithContentDescription("Back").performClick()
            waitFor("Find parking")
            assertTab("Home")

            tap(tile)
            waitFor(screen)
            pressBack()
            waitFor("Find parking")
            assertTab("Home")
        }
    }

    @Test
    fun rentOpenedFromTheHousingTab_backReturnsToHousing() {
        waitFor("Find parking")
        tab("Housing")
        waitFor("What would you like to do?")
        tap("Rent account")
        waitFor("Pay rent")
        pressBack()
        waitFor("What would you like to do?")
        assertTab("Housing")
    }

    @Test
    fun afterOpeningRentFromHome_theHousingTabStillShowsItsFirstScreen() {
        waitFor("Find parking")
        tap("Rent account")
        waitFor("Pay rent")
        tab("Housing")
        waitFor("What would you like to do?")
        tab("Home")
        waitFor("Find parking")
        tap("Clean Air Zone")
        waitFor("Check vehicle")
        // The tile is under Parking on Home, so Parking is highlighted, and tapping it opens its menu.
        assertTab("Parking")
        tab("Parking")
        waitFor("What would you like to do?")
        assertTab("Parking")
        tab("Streets")
        waitFor("My reports")
    }

    @Test
    fun reminderTapped_whileTheAppIsOpen_opensRentAccount() {
        waitFor("Find parking")
        tab("Streets")
        waitFor("My reports")
        tapReminder()
        waitFor("Pay rent")
        assertTab("Housing")
    }

    @Test
    fun reminderTapped_whenSignedOut_opensRentAccountAfterSigningIn() {
        waitFor("Find parking")
        runBlocking { AuthRepository.getInstance(context).signOut() }
        waitFor("Continue as guest")
        tapReminder()
        ui.waitForIdle()
        ui.onNodeWithText("Continue as guest").assertExists()
        runBlocking { AuthRepository.getInstance(context).signIn("resident@example.com", "Resident-Demo-2026") }
        waitFor("Pay rent")
    }

    @Test
    fun reminderTapped_asAGuest_showsTheSignInCardOnly() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor("Find parking")
        tapReminder()
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Find parking").fetchSemanticsNodes().isEmpty() }
        waitFor("Sign in to see your repairs and rent")
        ui.onNodeWithText("Pay rent").assertDoesNotExist()
    }

    @Test
    fun remindersOnProfile_openTheirScreens_andBackReturnsToProfile() {
        waitFor("Find parking")
        listOf("Rent reminder" to "Pay rent", "Permit reminder" to "Your resident's permit").forEach { (row, screen) ->
            tab("Profile")
            waitFor(row)
            tap(row)
            waitFor(screen)
            pressBack()
            waitFor(row)
            assertTab("Profile")
        }
        // Leaving from the permit screen must not make the tabs reopen it.
        tap("Permit reminder")
        waitFor("Your resident's permit")
        tab("Parking")
        waitFor("What would you like to do?")
        tab("Profile")
        waitFor("Permit reminder")
    }

    @Test
    fun demoLineOnHome_staysDismissed() {
        waitFor("Find parking")
        val dismiss = ui.onAllNodesWithContentDescription("Dismiss")
        // A phone that already dismissed it has no line to dismiss.
        if (dismiss.fetchSemanticsNodes().isNotEmpty()) dismiss.onFirst().performClick()
        ui.waitUntil(10_000) { dismiss.fetchSemanticsNodes().isEmpty() }
        ui.activityRule.scenario.recreate()
        waitFor("Find parking")
        dismiss.assertCountEquals(0)
    }
}
