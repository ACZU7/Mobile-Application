package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.remote.PostcodeLookupApi
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import com.example.mobileapplication.data.repository.ParkingRepository
import com.example.mobileapplication.ui.parking.DistanceCalculator
import com.example.mobileapplication.ui.parking.GeoPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class ProfilePersonalisationUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)

    @Test fun savedProfilePersonalisesParkingAndVehicleTab(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveDataSmoke") == "true")
        assumeTrue(BuildConfig.VEHICLE_API_URL.isBlank())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val profiles = DataStoreProfileRepository(context)
        val original = profiles.profile.first()
        try {
            ui.waitUntil(10_000) { ui.onAllNodes(hasText("Profile") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
            ui.onNode(hasText("Profile") and isSelectable()).performClick()
            ui.onNode(hasText("Set up profile") or hasText("Edit details")).performScrollTo().performClick()
            ui.onNodeWithText("Postcode").performScrollTo().performTextReplacement("BS1 5TR")
            ui.onNodeWithText("Saved vehicle registration").performScrollTo().performTextReplacement("AB12CDE")
            ui.onNodeWithText("Save").performScrollTo().performClick()
            ui.waitUntil(10_000) { ui.onAllNodesWithText("Your details").fetchSemanticsNodes().isNotEmpty() }
            ui.onNode(hasText("Parking") and isSelectable()).performClick()
            ui.waitUntil(45_000) { ui.onAllNodesWithText("Nearest to saved postcode BS1 5TR.", substring = true).fetchSemanticsNodes().isNotEmpty() }
            val parking = ParkingRepository.getLiveInstance(context)
            ui.waitUntil(45_000) { parking.carParks.isNotEmpty() }
            val point = requireNotNull(PostcodeLookupApi.find("BS1 5TR"))
            val nearest = parking.carParks.minBy { DistanceCalculator.miles(point, GeoPoint(it.latitude, it.longitude)) }
            ui.onNodeWithText(requireNotNull(nearest.realName)).assertIsDisplayed()
            ui.onNode(hasText("Home") and isSelectable()).performClick()
            ui.onNodeWithText("Clean Air Zone").performScrollTo().performClick()
            ui.onNodeWithContentDescription(context.getString(R.string.caz_plate_label)).assertTextContains("AB12 CDE")
            ui.onNodeWithText(context.getString(R.string.caz_live_not_configured)).performScrollTo().assertIsDisplayed()
        } finally { profiles.save(original) }
    }
}
