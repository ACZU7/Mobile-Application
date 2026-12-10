package com.example.mobileapplication.ui.shared

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [wordFitScale]: step labels shrink a little rather than split a word (#72). */
class StepperLabelTest {

    @Test
    fun aWordThatFits_keepsItsSize() {
        assertEquals(1f, wordFitScale(widestWord = 80f, availableWidth = 100f), 0f)
    }

    @Test
    fun aWordThatIsTooWide_shrinksToFit() {
        assertEquals(0.8f, wordFitScale(widestWord = 125f, availableWidth = 100f), 0.0001f)
    }

    @Test
    fun aVeryLongWord_neverShrinksBelowTheMinimum() {
        assertEquals(0.6f, wordFitScale(widestWord = 500f, availableWidth = 100f), 0f)
    }

    @Test
    fun beforeLayout_keepsItsSize() {
        assertEquals(1f, wordFitScale(widestWord = 0f, availableWidth = 0f), 0f)
    }
}
