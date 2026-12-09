package com.example.mobileapplication.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [cleanAirZoneTab]: the tab highlighted on Clean Air Zone. */
class CleanAirZoneTabTest {

    @Test
    fun openedFromHome_highlightsParking_whereTheTileIs() {
        assertEquals(AppDestination.Parking, cleanAirZoneTab(openedFromStreets = false))
    }

    @Test
    fun openedFromTheStreetsMenu_keepsStreetsHighlighted() {
        assertEquals(AppDestination.Streets, cleanAirZoneTab(openedFromStreets = true))
    }
}
