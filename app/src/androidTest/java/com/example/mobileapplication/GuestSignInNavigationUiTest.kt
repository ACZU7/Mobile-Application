package com.example.mobileapplication

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.ui.navigation.rememberGraphEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/**
 * A guest signing in from inside a tab: the old back stack is cleared and the app moves
 * to Home. A screen still drawn at that moment used to crash with, for example,
 * "No destination with route housing is on the NavController's back stack".
 * Housing, Parking and Streets are each checked: no crash, Home shows, and the tab then works.
 */
class GuestSignInNavigationUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val guest: RuleChain = RuleChain.outerRule(SignedInRule(Role.GUEST)).around(ui)

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun count(text: String) = ui.onAllNodesWithText(text).fetchSemanticsNodes().size
    private fun waitFor(text: String) = ui.waitUntil(10_000) { count(text) > 0 }
    private fun tab(label: String) = ui.onNode(hasText(label) and isSelectable()).performClick()

    @Test
    fun guestSignsInFromReportARepair_landsOnHome_andHousingStillOpens() {
        tab("Housing")
        waitFor("What would you like to do?")
        ui.onNodeWithText("Report a repair").performScrollTo().performClick()
        waitFor("Sign in to report a repair")

        signInAsResidentFromHere()
        ui.onAllNodesWithText("Sign in to report a repair").assertCountEquals(0)

        // Housing opens normally for the resident, and so does the repair form.
        tab("Housing")
        waitFor("What would you like to do?")
        ui.onNodeWithText("Report a repair").performScrollTo().performClick()
        waitFor("Which room is the problem in?")
    }

    @Test
    fun guestSignsInFromParking_landsOnHome_andParkingStillWorks() {
        tab("Parking")
        waitFor("What would you like to do?")
        // Find parking keeps its ViewModel on the parking graph; leave it on the back stack.
        ui.onNodeWithText("Find parking").performScrollTo().performClick()
        waitFor("Search car parks")
        pressBack()
        waitFor("Permit zones")
        ui.onNodeWithText("Permit zones").performScrollTo().performClick()
        waitFor("Sign in to see your permit")

        signInAsResidentFromHere()
        ui.onAllNodesWithText("Sign in to see your permit").assertCountEquals(0)

        tab("Parking")
        waitFor("What would you like to do?")
        ui.onNodeWithText("Find parking").performScrollTo().performClick()
        waitFor("Search car parks")
        pressBack()
        waitFor("Permit zones")
        ui.onNodeWithText("Permit zones").performScrollTo().performClick()
        waitFor("Your resident's permit")
        ui.onAllNodesWithText("Sign in to see your permit").assertCountEquals(0)
    }

    @Test
    fun guestSignsInFromStreets_landsOnHome_andStreetsStillWorks() {
        tab("Streets")
        waitFor("What would you like to do?")
        // The report form keeps its ViewModel on the streets graph; leave it on the back stack.
        ui.onNodeWithText("Report a street issue").performScrollTo().performClick()
        waitFor("Issue type (required)")
        pressBack()
        waitFor("My reports")
        ui.onNodeWithText("My reports").performScrollTo().performClick()
        waitFor("Sign in to see your reports")

        signInAsResidentFromHere()
        ui.onAllNodesWithText("Sign in to see your reports").assertCountEquals(0)

        tab("Streets")
        waitFor("What would you like to do?")
        ui.onNodeWithText("My reports").performScrollTo().performClick()
        ui.waitForIdle()
        ui.onAllNodesWithText("Sign in to see your reports").assertCountEquals(0)
        pressBack()
        waitFor("Report a street issue")
        ui.onNodeWithText("Report a street issue").performScrollTo().performClick()
        waitFor("Issue type (required)")
    }

    /** Taps the screen's Sign in button, signs in as the resident and waits for Home. */
    private fun signInAsResidentFromHere() {
        ui.onNodeWithText("Sign in").performScrollTo().performClick()
        waitFor("Continue as guest")
        ui.onNode(hasSetTextAction() and hasText("Email")).performTextInput("resident@example.com")
        val password = ui.onNode(hasSetTextAction() and hasText("Password"))
        password.performTextInput("Resident-Demo-2026")
        // Login's own button: the guest screen's "Sign in" can still be in the tree underneath.
        val passwordBottom = password.fetchSemanticsNode().boundsInRoot.bottom
        val buttons = ui.onAllNodes(hasText("Sign in") and hasClickAction())
        val index = buttons.fetchSemanticsNodes().indexOfFirst { it.boundsInRoot.top >= passwordBottom }
        buttons[index].performScrollTo().performClick()

        // Home, with Login and the guest's screens gone.
        waitFor("How can we help you today?")
        ui.waitForIdle()
        assertEquals(Role.RESIDENT, runBlocking { AuthRepository.getInstance(context).session.first() }?.role)
    }

    private fun pressBack() {
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
    }
}

/** [rememberGraphEntry] never throws: without its graph, a screen falls back to its own entry. */
class GraphEntryFallbackTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aScreenWhoseGraphIsNotOnTheBackStack_getsItsOwnEntry() {
        var owner: ViewModelStoreOwner? = null
        var screenEntry: Any? = null
        compose.setContent {
            val navController = rememberNavController()
            NavHost(navController, startDestination = "home") {
                composable("home") { entry ->
                    // "housing" is a real graph in this NavHost, but it isn't on the back stack.
                    owner = rememberGraphEntry(navController, entry, "housing")
                    screenEntry = entry
                    Text("Home")
                }
                navigation(startDestination = "housing_home", route = "housing") {
                    composable("housing_home") { Text("Housing") }
                }
            }
        }
        compose.onNodeWithText("Home").assertExists()
        assertSame(screenEntry, owner)
    }
}
