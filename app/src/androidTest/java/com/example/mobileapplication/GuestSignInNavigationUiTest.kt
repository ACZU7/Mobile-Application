package com.example.mobileapplication

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertCountEquals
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
 * A guest signing in from inside Housing: the old back stack is cleared and the app moves
 * to Home. A Housing screen still drawn at that moment used to crash with
 * "No destination with route housing is on the NavController's back stack".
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

        ui.onNodeWithText("Sign in").performClick()
        waitFor("Continue as guest")
        ui.onNode(hasSetTextAction() and hasText("Email")).performTextInput("resident@example.com")
        ui.onNode(hasSetTextAction() and hasText("Password")).performTextInput("Resident-Demo-2026")
        ui.onAllNodesWithText("Sign in")[0].performScrollTo().performClick()

        // Home, with Login and the guest's Housing screens gone.
        waitFor("How can we help you today?")
        ui.waitForIdle()
        assertEquals(Role.RESIDENT, runBlocking { AuthRepository.getInstance(context).session.first() }?.role)
        ui.onAllNodesWithText("Sign in to report a repair").assertCountEquals(0)

        // Housing opens normally for the resident, and so does the repair form.
        tab("Housing")
        waitFor("What would you like to do?")
        ui.onNodeWithText("Report a repair").performScrollTo().performClick()
        waitFor("Which room is the problem in?")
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
