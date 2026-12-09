package com.example.mobileapplication.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [AdaptiveLayout]: rail or bottom bar, tab label size and short headers. */
class AdaptiveLayoutTest {

    @Test
    fun widthClasses_followMaterialsBreakpoints() {
        assertEquals(WidthClass.COMPACT, WidthClass.of(411))
        assertEquals(WidthClass.MEDIUM, WidthClass.of(600))
        assertEquals(WidthClass.MEDIUM, WidthClass.of(839))
        assertEquals(WidthClass.EXPANDED, WidthClass.of(914))
    }

    @Test
    fun phoneOnItsSide_usesTheRail() {
        assertTrue(AdaptiveLayout.usesNavigationRail(widthDp = 914, heightDp = 411))
        assertTrue(AdaptiveLayout.usesNavigationRail(widthDp = 640, heightDp = 360))
    }

    @Test
    fun uprightPhonesAndTabletsKeepTheBottomBar() {
        assertFalse(AdaptiveLayout.usesNavigationRail(widthDp = 411, heightDp = 914))
        assertFalse(AdaptiveLayout.usesNavigationRail(widthDp = 800, heightDp = 1280))
        // A small phone on its side is still Compact, so it keeps the bottom bar.
        assertFalse(AdaptiveLayout.usesNavigationRail(widthDp = 560, heightDp = 300))
    }

    @Test
    fun narrowScreens_useCompactTabLabels() {
        assertTrue(AdaptiveLayout.usesCompactTabLabels(widthDp = 274, tabCount = 5))
        assertFalse(AdaptiveLayout.usesCompactTabLabels(widthDp = 411, tabCount = 5))
        assertFalse(AdaptiveLayout.usesCompactTabLabels(widthDp = 274, tabCount = 0))
    }

    @Test
    fun shortHeight_isOnlyForLandscapePhones() {
        assertTrue(AdaptiveLayout.isShortHeight(411))
        assertFalse(AdaptiveLayout.isShortHeight(640))
    }
}
