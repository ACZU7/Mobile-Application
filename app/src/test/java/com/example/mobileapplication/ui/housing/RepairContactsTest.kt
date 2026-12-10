package com.example.mobileapplication.ui.housing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [RepairContacts]: the dialler addresses and the repairs page. */
class RepairContactsTest {

    @Test
    fun dialUri_dropsTheSpaces() {
        assertEquals("tel:01179222200", RepairContacts.dialUri(RepairContacts.DAY_NUMBER))
        assertEquals("tel:01179222050", RepairContacts.dialUri(RepairContacts.OUT_OF_HOURS_NUMBER))
    }

    @Test
    fun repairsPage_isTheCouncilsHttpsPage() {
        assertTrue(RepairContacts.REPAIRS_PAGE_URL.startsWith("https://www.bristol.gov.uk/"))
        assertTrue(RepairContacts.REPAIRS_PAGE_URL.endsWith("/report-a-repair"))
    }
}
