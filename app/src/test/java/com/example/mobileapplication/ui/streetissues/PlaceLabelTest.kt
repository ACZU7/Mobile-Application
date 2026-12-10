package com.example.mobileapplication.ui.streetissues

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A map tap's label falls back from the street to the area or town, then the postcode. */
class PlaceLabelTest {
    @Test
    fun aStreet_isUsedFirst_withItsNumberTownAndPostcode() {
        val label = placeLabel(listOf(PlaceParts("25", "Saint Nicholas Street", "Old City", "Bristol", "BS1 1DL")))
        assertEquals("25, Saint Nicholas Street, Bristol, BS1 1DL", label)
    }

    @Test
    fun aLaterResultWithAStreet_beatsAnEarlierOneWithout() {
        val label = placeLabel(listOf(
            PlaceParts(area = "Broadmead", town = "Bristol", postcode = "BS1 3HP"),
            PlaceParts(street = "Bond Street", town = "Bristol", postcode = "BS1 3LZ")
        ))
        assertEquals("Bond Street, Bristol, BS1 3LZ", label)
    }

    @Test
    fun noStreet_fallsBackToTheAreaAndTown() {
        val label = placeLabel(listOf(PlaceParts(street = " ", area = "Broadmead", town = "Bristol", postcode = "BS1 3HP")))
        assertEquals("Broadmead, Bristol, BS1 3HP", label)
    }

    @Test
    fun noStreetOrArea_fallsBackToTheTown() {
        assertEquals("Bristol, BS2 0JA", placeLabel(listOf(PlaceParts(town = "Bristol", postcode = "BS2 0JA"))))
    }

    @Test
    fun anAreaWithTheTownsName_isNotRepeated() {
        assertEquals("Bristol", placeLabel(listOf(PlaceParts(area = "Bristol", town = "Bristol"))))
    }

    @Test
    fun onlyAPostcode_isUsedOnItsOwn() {
        assertEquals("BS1 3LZ", placeLabel(listOf(PlaceParts(postcode = "BS1 3LZ"))))
    }

    @Test
    fun nothingFound_isNull_soTheReportIsBlocked() {
        assertNull(placeLabel(emptyList()))
        assertNull(placeLabel(listOf(PlaceParts(houseNumber = "4"), PlaceParts(street = "", postcode = " "))))
    }
}
