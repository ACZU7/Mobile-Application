package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/** End-to-end profile consistency using real DataStore and the installed navigation graph. */
class ProfileConsistencyUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val profiles get() = DataStoreProfileRepository(context)
    private fun waitFor(text: String) {
        try { ui.waitUntil(20_000) { ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() } }
        catch (failure: Throwable) { android.util.Log.e("ProfileConsistencyTree", ui.onRoot(useUnmergedTree = true).printToString()); throw failure }
    }
    private fun tap(text: String) {
        val node = ui.onNodeWithText(text)
        if (text == "Clear my details" || !node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }
    private fun tab(text: String) = ui.onNode(hasText(text) and isSelectable()).performClick()
    private fun field(text: String) = ui.onNode(hasSetTextAction() and hasText(text))
    private fun editProfile(name: String, postcode: String, plate: String) {
        tab("Profile"); waitFor("Your details"); tap("Edit details")
        field("Name").performScrollTo().performTextReplacement(name)
        field("Email").performScrollTo().performTextReplacement("casey@example.com")
        field("Postcode").performScrollTo().performTextReplacement(postcode)
        field("Saved vehicle registration").performScrollTo().performTextReplacement(plate)
        tap("Save"); waitFor("Your details")
    }
    private fun openPermit() { tab("Home"); waitFor("Permit zones"); tap("Permit zones"); waitFor("Your resident's permit") }
    private fun openCaz() { tab("Home"); waitFor("Clean Air Zone"); tap("Clean Air Zone"); waitFor(vehicleCheckActionLabel()) }
    private fun plateValue(): String = ui.onNodeWithContentDescription(context.getString(R.string.caz_plate_label))
        .fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private fun assertPlate(expected: String) {
        ui.waitUntil(10_000) { runCatching { plateValue() == expected }.getOrDefault(false) }
        assertEquals(expected, plateValue())
    }

    @Test fun profileChangesReachHomeParkingPermitAndCaz_andClearNeverRestoresOldVehicle() = runBlocking {
        val raw = DataStorePermitStore(context)
        raw.savePermit(SamplePermit.permit)
        val expiry = SamplePermit.permit.expiryDate
        val reports = StreetReportRepository.getInstance(context).also { it.load() }
        val originalReports = reports.reports.value
        waitFor("Find parking")
        editProfile("Casey Morgan", "BS1 5TR", "ZZ99ZZZ")
        assertEquals("ZZ99ZZZ", profiles.profile.first().vehicleRegistration)
        tab("Home"); waitFor("Casey")
        tap("Find parking"); ui.onNodeWithTag("parking_results_list").performScrollToNode(hasText("Nearest to saved postcode BS1 5TR", substring = true)); waitFor("Nearest to saved postcode BS1 5TR")
        openPermit(); waitFor("ZZ99 ZZZ")
        ui.onAllNodesWithText("SA25 MPL").assertCountEquals(0)
        assertEquals(expiry, raw.permit.first()!!.expiryDate)
        tap("Change my permit")
        field("Vehicle registration").assertTextContains("ZZ99 ZZZ")
        ui.onNodeWithTag("permit_zone_select").performScrollTo().performClick()
        ui.onNodeWithText("Central Parking Zone (CPZ)").performClick()
        field("Vehicle registration").performScrollTo().performTextReplacement("YY88YYY")
        tap("Save"); waitFor("Your resident's permit"); waitFor("YY88 YYY")
        assertEquals("YY88YYY", profiles.profile.first().vehicleRegistration)
        assertEquals("Casey Morgan", profiles.profile.first().name)
        assertEquals("BS1 5TR", profiles.profile.first().postcode)
        openCaz(); assertPlate("YY88 YYY")
        editProfile("Taylor Morgan", "BS8 2AH", "XX77XXX")
        tab("Home"); waitFor("Taylor")
        openPermit(); waitFor("XX77 XXX"); waitFor("BS8 2AH")
        ui.activityRule.scenario.recreate()
        waitFor("XX77 XXX")
        openCaz(); assertPlate("XX77 XXX")
        editProfile("Taylor Morgan", "BS8 2AH", "")
        openPermit(); waitFor("Not set")
        ui.onAllNodesWithText("XX77 XXX").assertCountEquals(0)
        assertEquals(expiry, raw.permit.first()!!.expiryDate)
        openCaz(); assertPlate("")
        tab("Profile"); tap("Clear my details"); waitFor("Clear your details?")
        tap("Clear details"); ui.waitUntil(10_000) { runBlocking { profiles.profile.first().isEmpty } }
        tab("Home"); waitFor("Find parking")
        ui.onAllNodesWithText("Taylor", substring = true).assertCountEquals(0)
        tap("Find parking")
        ui.onNodeWithTag("parking_results_list").performScrollToNode(hasText("Save a postcode in Profile", substring = true))
        waitFor("Save a postcode in Profile")
        ui.onAllNodesWithText("Nearest to saved postcode", substring = true).assertCountEquals(0)
        assertEquals(originalReports, reports.reports.value)
        tab("Profile"); tap("Sign out"); tap("Confirm sign out"); waitFor("Continue as guest"); tap("Continue as guest")
        waitFor("Find parking")
        openPermit(); waitFor("Sign in to see your permit")
        ui.onAllNodesWithText("XX77 XXX").assertCountEquals(0)
        openCaz(); assertPlate("")
    }

    @Test fun permitFormPrefillsLateProfileChanges_butPreservesAnExplicitVehicleEdit() = runBlocking {
        DataStorePermitStore(context).savePermit(SamplePermit.permit)
        profiles.save(com.example.mobileapplication.data.model.UserProfile(name = "Casey", vehicleRegistration = "ZZ99ZZZ"))
        waitFor("Find parking"); openPermit(); tap("Change my permit")
        field("Vehicle registration").assertTextContains("ZZ99 ZZZ")
        profiles.updateVehicleRegistration("XX77XXX")
        ui.waitUntil(10_000) { field("Vehicle registration").fetchSemanticsNode().config[SemanticsProperties.EditableText].text == "XX77 XXX" }
        field("Vehicle registration").performTextReplacement("YY88YYY")
        profiles.updateVehicleRegistration("ZZ99ZZZ")
        field("Vehicle registration").assertTextContains("YY88YYY")
        tap("Save"); waitFor("Your resident's permit"); waitFor("YY88 YYY")
        assertEquals("YY88YYY", profiles.profile.first().vehicleRegistration)
        assertEquals("Casey", profiles.profile.first().name)
    }
}
