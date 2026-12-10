package com.example.mobileapplication.ui.cleanairzone

import com.example.mobileapplication.data.remote.VehicleLookupError
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [showsLookupError]: "not connected yet" is said once, in the notice at the top. */
class LookupErrorVisibilityTest {

    @Test
    fun notConfigured_isNotRepeatedWhenTheNoticeIsShowing() {
        assertFalse(showsLookupError(VehicleLookupError.NOT_CONFIGURED, lookupNotSetUp = true))
    }

    @Test
    fun notConfigured_isShownWhenThereIsNoNotice() {
        assertTrue(showsLookupError(VehicleLookupError.NOT_CONFIGURED, lookupNotSetUp = false))
    }

    @Test
    fun otherErrors_areAlwaysShown() {
        VehicleLookupError.entries.filter { it != VehicleLookupError.NOT_CONFIGURED }.forEach {
            assertTrue(showsLookupError(it, lookupNotSetUp = true))
            assertTrue(showsLookupError(it, lookupNotSetUp = false))
        }
    }
}
