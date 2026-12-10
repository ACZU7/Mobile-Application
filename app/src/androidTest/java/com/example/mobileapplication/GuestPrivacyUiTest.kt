package com.example.mobileapplication

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.UserProfile
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import com.example.mobileapplication.data.repository.SignInResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
        ui.onNodeWithText("Yes, sign out").performClick()
        waitFor("Continue as guest")
        ui.onNodeWithText("Continue as guest").performScrollTo().performClick()
        // A guest sees no saved profile.
        ui.waitUntil(10_000) { runBlocking { profile.profile.first() }.isEmpty }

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
    fun theSignInCardOnHome_opensLogin_andBackReturnsAsAGuest() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor(signInTitle)
        ui.onNodeWithText("Sign in").performScrollTo().performClick()
        waitFor("Continue as guest")

        pressBack()
        waitFor(signInTitle)
        assertEquals(Role.GUEST, runBlocking { AuthRepository.getInstance(context).session.first() }?.role)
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

    /** Each account keeps its own profile: a staff sign-in in between doesn't touch the resident's. */
    @Test
    fun residentThenStaffThenResident_keepsTheResidentsProfile() {
        val auth = AuthRepository.getInstance(context)
        val profile = DataStoreProfileRepository(context)
        val resident = UserProfile(name = "Aisha Khan", postcode = "BS1 5TR", vehicleRegistration = "IB15PTL")
        runBlocking { profile.save(resident) }
        waitFor("Aisha", substring = true)

        runBlocking {
            auth.signOut()
            assertTrue(auth.signIn("admin@example.com", "Admin-Demo-2026") is SignInResult.Success)
            assertTrue(profile.profile.first().isEmpty)
            auth.signOut()
            assertTrue(auth.signIn("resident@example.com", "Resident-Demo-2026") is SignInResult.Success)
            assertEquals(resident, profile.profile.first())
        }

        tab("Profile")
        waitFor("Aisha Khan")
        listOf("Postcode, BS1 5TR", "Saved vehicle registration, IB15 PTL").forEach { row ->
            ui.waitUntil(10_000) { ui.onAllNodesWithContentDescription(row).fetchSemanticsNodes().isNotEmpty() }
        }
    }
}
