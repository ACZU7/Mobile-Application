package com.example.mobileapplication

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.UserProfile
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/** First-time user review, issue 1: a guest never sees the previous resident's name, repairs or rent. */
class GuestPrivacyUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val signInTitle = "Sign in to see your repairs and rent"

    private fun count(text: String, substring: Boolean = false) =
        ui.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().size
    private fun waitFor(text: String, substring: Boolean = false) = ui.waitUntil(10_000) { count(text, substring) > 0 }
    private fun tab(label: String) = ui.onNode(hasText(label) and isSelectable()).performClick()

    @Test
    fun afterAResidentSignsOut_aGuestSeesOnlyTheSignInCards() {
        val profile = DataStoreProfileRepository(context)
        runBlocking { profile.save(UserProfile(name = "Aisha Khan", email = "aisha@example.com")) }
        waitFor("Aisha", substring = true)
        waitFor("Your activity")
        waitFor("Latest repair")
        waitFor("Next rent payment")

        tab("Profile")
        waitFor("Signed in as resident@example.com (Resident)")
        ui.onNodeWithText("Sign out").performScrollTo().performClick()
        ui.onNodeWithText("Confirm sign out").performClick()
        waitFor("Continue as guest")
        ui.waitForIdle()
        Thread.sleep(1_500)
        assertTrue(runBlocking { profile.profile.first() }.name == "Aisha Khan")
        ui.onNodeWithText("Continue as guest").performScrollTo().performClick()

        // Home: the sign-in card instead of Aisha's name and repair.
        waitFor(signInTitle)
        ui.onAllNodesWithText("Aisha", substring = true).assertCountEquals(0)
        listOf("Your activity", "Latest repair", "Latest street report", "Next rent payment").forEach {
            ui.onAllNodesWithText(it).assertCountEquals(0)
        }

        // Housing, My repairs and Rent account.
        tab("Housing")
        waitFor("Sign in to see your repairs")
        ui.onAllNodesWithText("saved", substring = true).assertCountEquals(0)
        ui.onNodeWithText("My repairs").performScrollTo().performClick()
        waitFor(signInTitle)
        ui.onAllNodesWithText("HR-", substring = true).assertCountEquals(0)
        pressBack()
        ui.onNodeWithText("Rent account").performScrollTo().performClick()
        waitFor(signInTitle)
        ui.onAllNodesWithText("Pay rent").assertCountEquals(0)
        ui.onAllNodesWithText("£", substring = true).assertCountEquals(0)

        // Profile: "Sign in", not "Sign out", and it leads to Login.
        tab("Profile")
        waitFor("Guest")
        ui.onAllNodesWithText("Sign out").assertCountEquals(0)
        ui.onNodeWithText("Sign in").performScrollTo().performClick()
        waitFor("Continue as guest")
    }

    @Test
    fun theSignInCardOnHome_opensLogin() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor(signInTitle)
        ui.onNodeWithText("Sign in").performScrollTo().performClick()
        waitFor("Continue as guest")
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val folder = java.io.File(context.filesDir, "review-evidence").apply { mkdirs() }
        java.io.File(folder, "${InstrumentationRegistry.getArguments().getString("reviewSize") ?: "default"}-login.png").outputStream().use {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
        ui.onNodeWithText(context.getString(R.string.login_demo_admin)).performScrollTo().assertExists()
        ui.waitForIdle()
        Thread.sleep(1_500)
        val footer = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        java.io.File(folder, "${InstrumentationRegistry.getArguments().getString("reviewSize") ?: "default"}-login-accounts.png").outputStream().use {
            footer.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        footer.recycle()
        pressBack()
        waitFor("Find parking")
        ui.onAllNodesWithText("Continue as guest").assertCountEquals(0)
    }

    @Test
    fun aGuestWhoReportsARepair_seesTheSignInCard_fromHomeAndHousing() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor(signInTitle)
        ui.onNodeWithText("Report a repair").performScrollTo().performClick()
        assertRepairNeedsSignIn()
        pressBack()
        waitFor("What would you like to do?")
        ui.onNodeWithText("Report a repair").performScrollTo().performClick()
        assertRepairNeedsSignIn()
        ui.onNodeWithText("Sign in").performClick()
        waitFor("Continue as guest")
    }

    private fun assertRepairNeedsSignIn() {
        waitFor("Sign in")
        waitFor("Sign in to report a repair")
        ui.onAllNodesWithText("Which room is the problem in?").assertCountEquals(0)
    }
}
