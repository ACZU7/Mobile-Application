package com.example.mobileapplication.ui.streetissues

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for how many photo tiles fit on one row before wrapping (#59). */
class PhotoRowLayoutTest {

    @Test
    fun aPhoneFitsTwoTiles_soTheThirdWraps() {
        assertEquals(2, photoTilesPerRow(379.dp, 150.dp, 12.dp))
    }

    @Test
    fun aWideScreenFitsAllThreePhotosAndTheAddTile() {
        assertEquals(4, photoTilesPerRow(648.dp, 150.dp, 12.dp))
    }

    @Test
    fun aVeryNarrowScreenStillShowsOneTileARow() {
        assertEquals(1, photoTilesPerRow(100.dp, 150.dp, 12.dp))
    }
}
