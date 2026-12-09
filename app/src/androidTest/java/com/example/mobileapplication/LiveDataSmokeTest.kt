package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/** Opt-in live service/UI check: pass instrumentation argument liveDataSmoke=true. */
class LiveDataSmokeTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.GUEST)).around(ui)

    @Test fun parkingMapPinOpensSelectedCarParkDetails() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveDataSmoke") == "true")
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Find parking").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Find parking").performScrollTo().performClick()
        ui.waitUntil(45_000) { ui.onAllNodesWithText("Bristol City Council parking data.", substring = true).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Search car parks or addresses").performTextInput("Trenchard")
        ui.onNodeWithText("Search car parks or addresses").performImeAction()
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Trenchard Street").fetchSemanticsNodes().isNotEmpty() }
        androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(org.osmdroid.views.MapView::class.java))
            .perform(androidx.test.espresso.action.GeneralClickAction(
                androidx.test.espresso.action.Tap.SINGLE,
                { view ->
                    val map = view as org.osmdroid.views.MapView
                    val park = com.example.mobileapplication.data.repository.ParkingRepository.getLiveInstance(map.context)
                        .carParks.single { it.realName == "Trenchard Street" }
                    val marker = map.overlays.filterIsInstance<org.osmdroid.views.overlay.Marker>().first {
                        kotlin.math.abs(it.position.latitude - park.latitude) < 0.000001 &&
                            kotlin.math.abs(it.position.longitude - park.longitude) < 0.000001
                    }
                    val pixel = map.projection.toPixels(marker.position, null)
                    val origin = IntArray(2).also { map.getLocationOnScreen(it) }
                    floatArrayOf(origin[0] + pixel.x.toFloat(), origin[1] + pixel.y - 18 * map.resources.displayMetrics.density)
                }, androidx.test.espresso.action.Press.FINGER))
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Parking details").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Trenchard Street").assertIsDisplayed()
    }

    @Test fun councilParkingLoadsAndCanBeSearched() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveDataSmoke") == "true")
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Find parking").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Find parking").performScrollTo().performClick()
        ui.waitUntil(60_000) {
            ui.onAllNodesWithText("Bristol City Council parking data.", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText("Search car parks or addresses").performTextInput("Trenchard")
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Trenchard Street").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Trenchard Street").performClick()
        ui.onNodeWithText("Capacity and availability").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Council-listed total capacity:", substring = true).assertExists()
    }

    @Test fun realPlateLookupExplainsMissingConfiguration() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveDataSmoke") == "true")
        assumeTrue(BuildConfig.VEHICLE_API_URL.isEmpty())
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Clean Air Zone").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Clean Air Zone").performScrollTo().performClick()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ui.onNodeWithContentDescription(context.getString(R.string.caz_plate_label)).performTextInput("AB12CDE")
        ui.onNodeWithText(context.getString(R.string.caz_check_button)).performScrollTo().performClick()
        ui.onNodeWithText(context.getString(R.string.caz_live_not_configured)).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText(context.getString(R.string.caz_official_checker_button)).assertExists()
    }
}
