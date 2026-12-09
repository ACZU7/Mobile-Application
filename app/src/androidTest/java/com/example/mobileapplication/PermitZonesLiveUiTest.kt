package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.remote.CouncilPermitZoneApi
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import com.example.mobileapplication.ui.parking.GeoPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class PermitZonesLiveUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)

    @Test fun councilBoundariesAndSavedPostcodeWorkWithoutAnApiKey(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveDataSmoke") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val data = CouncilPermitZoneApi(context).load()
        assertFalse("Expected live Council response", data.cached)
        assertTrue(data.zones.size >= 19)
        assertTrue(data.zones.all { it.code != "null" && !it.name.contains("Clean Air Zone") })
        assertEquals(listOf("CM"), data.zones.filter { it.contains(GeoPoint(51.465, -2.60)) }.map { it.code })
        assertEquals(listOf("CV"), data.zones.filter { it.contains(GeoPoint(51.4612, -2.6195)) }.map { it.code })
        assertTrue(data.zones.none { it.contains(GeoPoint(51.5, -2.5)) })
        val profiles = DataStoreProfileRepository(context)
        val original = profiles.profile.first()
        try {
            profiles.save(original.copy(postcode = "BS1 5TR"))
            ui.waitUntil(10_000) { ui.onAllNodesWithText("Permit zones").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Permit zones").performScrollTo().performClick()
            ui.waitUntil(45_000) { ui.onAllNodesWithText("Mapped zone at this location: CPZ").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Official zone rules and permits").assertExists()
            ui.onNodeWithText("Sample resident permit and reminder").assertExists()
            ui.onNodeWithText("CM", useUnmergedTree = false).performScrollTo().performClick()
            ui.onNodeWithText("Zone code: CM").assertIsDisplayed()
            ui.onNodeWithText("Council status: In force").assertIsDisplayed()
            ui.onNodeWithText("Close zone details").performClick()
            // Each code button must reveal its own real data, including when the chip row scrolls.
            data.zones.forEach { zone ->
                ui.onNodeWithText(zone.code).performScrollTo().performClick()
                ui.onNodeWithText(zone.name).assertIsDisplayed()
                ui.onNodeWithText("Zone code: ${zone.code}").assertIsDisplayed()
                ui.onNodeWithText("Council status: ${zone.status}").assertIsDisplayed()
                ui.onNodeWithText("Close zone details").performClick()
            }
        } finally { profiles.save(original) }
    }
}
