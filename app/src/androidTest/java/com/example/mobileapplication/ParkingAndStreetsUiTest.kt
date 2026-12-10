package com.example.mobileapplication

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.data.repository.DataStorePermitStore
import com.example.mobileapplication.data.repository.StreetReportRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import java.time.LocalDate
import java.util.UUID

/** The Parking and Streets menus, the permit form, and the street report's pin, discard and error fixes. */
class ParkingAndStreetsUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun waitFor(text: String) = ui.waitUntil(10_000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    private fun tap(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
    private fun tab(label: String) = ui.onNode(hasText(label) and isSelectable()).performClick()
    private fun keyboardShown(): Boolean {
        var shown = false
        ui.runOnUiThread {
            shown = androidx.core.view.ViewCompat.getRootWindowInsets(ui.activity.window.decorView)
                ?.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()) == true
        }
        return shown
    }
    private fun openStreetForm() {
        waitFor("Find parking")
        tab("Streets")
        waitFor("My reports")
        tap("Report a street issue")
        waitFor("Submit report")
    }

    @Test
    fun tappingATabAgain_returnsToItsMenu() {
        waitFor("Find parking")
        tab("Parking")
        waitFor("What would you like to do?")
        tap("Find parking")
        waitFor("Search car parks")
        tab("Parking")
        waitFor("What would you like to do?")
        tap("Permit zones")
        waitFor("Bristol permit zones")
        tab("Parking")
        waitFor("What would you like to do?")

        tab("Streets")
        listOf("Report a street issue" to "Submit report", "My reports" to "All", "Clean Air Zone" to vehicleCheckActionLabel()).forEach { (row, screen) ->
            waitFor("What would you like to do?")
            tap(row)
            waitFor(screen)
            ui.onNode(hasText("Streets") and isSelectable()).assertIsSelected()
            tab("Streets")
        }
        waitFor("What would you like to do?")
    }

    @Test
    fun aGuestWhoOpensMyReports_seesTheSignInCard() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor("Find parking")
        tab("Streets")
        waitFor("My reports")
        tap("My reports")
        waitFor("Sign in")
        waitFor("Sign in to see your reports")
        ui.onAllNodesWithText("SR-", substring = true).assertCountEquals(0)
        tap("Sign in")
        waitFor("Continue as guest")
    }

    @Test
    fun aGuestOnPermitZones_seesTheSignInCardInsteadOfAPermit() {
        runBlocking { AuthRepository.getInstance(context).continueAsGuest() }
        waitFor("Find parking")
        tap("Permit zones")
        waitFor("Sign in to see your permit")
        ui.onAllNodesWithText("Remind me before it expires").assertCountEquals(0)
    }

    @Test
    fun permitForm_checksTheFieldsThenSavesThePermit() {
        waitFor("Find parking")
        tap("Permit zones")
        waitFor("Your resident's permit")
        ui.waitUntil(10_000) {
            listOf("Add my permit", "Change my permit").any { ui.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        }
        val adding = ui.onAllNodesWithText("Add my permit").fetchSemanticsNodes().isNotEmpty()
        tap(if (adding) "Add my permit" else "Change my permit")
        waitFor("Choose date")
        fun field(label: String) = ui.onNode(hasSetTextAction() and hasText(label))
        waitForPermitZones(ui)
        ui.onNodeWithTag("permit_zone_select").assertExists()
        field("Vehicle registration").performTextReplacement("HELLO")
        tap("Save")
        waitFor("Enter a vehicle registration, for example AB12 CDE.")
        ui.onNodeWithTag("permit_zone_select").performClick()
        ui.onNodeWithText("Central Parking Zone (CPZ)").performClick()
        field("Vehicle registration").performTextReplacement("ab12cde")
        tap("Choose date")
        ui.onNodeWithContentDescription("Switch to text input mode").performClick()
        // The same date whichever way round the phone writes the day and month.
        ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement("10102028")
        ui.onNodeWithText("OK").performClick()
        waitFor("10 Oct 2028")
        tap("Save")
        waitFor("Expires 10 Oct 2028")
        waitFor("Remind me before it expires")
        val saved = runBlocking { DataStorePermitStore(context).permit.first() }!!
        assertEquals("CPZ", saved.zoneCode)
        assertEquals("AB12 CDE", saved.vehicleRegistration)
        assertEquals(LocalDate.of(2028, 10, 10), saved.expiryDate)
    }

    @Test
    fun changingTheAddress_movesThePinThatIsSaved() {
        val description = "Pin test ${UUID.randomUUID()}"
        openStreetForm()
        tap("Edit address")
        ui.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement("Gloucester Road, Bristol")
        ui.onNodeWithText("Save").performClick()
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Finding the address…").fetchSemanticsNodes().isEmpty() }
        ui.onNodeWithText("Gloucester Road, Bristol").performScrollTo().assertIsDisplayed()
        tap("Pothole")
        ui.onNodeWithText("Description (required)").performScrollTo().performTextInput(description)
        tap("Submit report")
        waitFor("Your street report has been received")
        val saved = StreetReportRepository.getInstance(context).reports.value.first { it.description == description }
        assertEquals("Gloucester Road, Bristol", saved.locationLabel)
        assertTrue("The pin is on Gloucester Road, not Nelson Street: $saved", saved.latitude in 51.465..51.52)
        tap("Done")
        waitFor("What would you like to do?")
    }

    @Test
    fun backOnAHalfFilledReport_asksBeforeDiscardingIt() {
        openStreetForm()
        tap("Graffiti")
        ui.onNodeWithText("Description (required)").performScrollTo().performTextInput("Half a report")
        // Back must reach the form, not just close the keyboard: wait until the keyboard has gone.
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        ui.waitUntil(10_000) { !keyboardShown() }
        pressBack()
        waitFor("Discard this report?")
        ui.onNodeWithText("Keep editing").performClick()
        ui.onNodeWithText("Half a report").assertExists()
        ui.onNodeWithContentDescription("Back").performClick()
        waitFor("Discard this report?")
        ui.onNodeWithText("Discard").performClick()
        waitFor("What would you like to do?")
        // Discarded: the form is empty again, so Back leaves it straight away.
        tap("Report a street issue")
        waitFor("Submit report")
        ui.onAllNodesWithText("Half a report").assertCountEquals(0)
        pressBack()
        waitFor("What would you like to do?")
        ui.onAllNodesWithText("Discard this report?").assertCountEquals(0)
    }

    @Test
    fun aFailedSubmit_scrollsToTheFirstError() {
        openStreetForm()
        ui.onNodeWithText("Submit report").performScrollTo().performClick()
        waitFor("Choose an issue type.")
        ui.waitForIdle()
        ui.onNodeWithText("Choose an issue type.").assertIsDisplayed()
    }
}
