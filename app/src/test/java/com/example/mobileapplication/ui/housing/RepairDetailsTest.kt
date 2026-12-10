package com.example.mobileapplication.ui.housing

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Unit tests for the date formatting used on the repair details card. */
class RepairDetailsTest {

    @Test
    fun formatDate_usesUkStyle() {
        assertEquals("22 Oct 2026", formatDate(LocalDate.of(2026, 10, 22)))
    }

    @Test
    fun formatDate_writesSeptemberAsSep_likeEveryOtherMonth() {
        assertEquals("14 Sep 2026", formatDate(LocalDate.of(2026, 9, 14)))
        val months = (1..12).map { formatDate(LocalDate.of(2026, it, 1)).split(" ")[1] }
        assertEquals(listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"), months)
    }

    @Test
    fun formatDate_doesNotPadSingleDigitDays() {
        assertEquals("1 Mar 2026", formatDate(LocalDate.of(2026, 3, 1)))
    }

    @Test
    fun everyRepairStatus_hasItsOwnChipColour() {
        val types = com.example.mobileapplication.data.model.RepairStatus.entries.map { it.chipType }
        assertEquals(types.size, types.toSet().size)
        assertEquals(
            com.example.mobileapplication.ui.shared.StatusChipType.APPOINTMENT,
            com.example.mobileapplication.data.model.RepairStatus.APPOINTMENT_BOOKED.chipType
        )
    }
}
