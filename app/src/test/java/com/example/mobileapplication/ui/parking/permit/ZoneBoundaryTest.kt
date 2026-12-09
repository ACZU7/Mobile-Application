package com.example.mobileapplication.ui.parking.permit

import com.example.mobileapplication.data.model.CouncilPermitZone
import com.example.mobileapplication.ui.parking.GeoPoint
import org.junit.Assert.*
import org.junit.Test

class ZoneBoundaryTest {
    private fun square(low: Double, high: Double) = listOf(
        GeoPoint(low, low), GeoPoint(low, high), GeoPoint(high, high), GeoPoint(high, low), GeoPoint(low, low))

    @Test fun holesAndDisconnectedPartsAreHandledRegardlessOfWinding() {
        val zone = CouncilPermitZone("1", "CM", "Test", "In force", null,
            listOf(square(0.0, 10.0), square(2.0, 4.0).reversed(), square(20.0, 22.0)))
        assertTrue(zone.contains(GeoPoint(1.0, 1.0)))
        assertFalse(zone.contains(GeoPoint(3.0, 3.0)))
        assertTrue(zone.contains(GeoPoint(21.0, 21.0)))
        assertFalse(zone.contains(GeoPoint(15.0, 15.0)))
        assertEquals(2, zone.polygons.size)
        assertEquals(1, zone.polygons.first().holes.size)
    }

    @Test fun missingPositionAndInactiveZonesNeverProduceAnInsideResult() {
        val zone = CouncilPermitZone("1", "CM", "Test", "Proposed", null, listOf(square(0.0, 10.0)))
        val state = PermitUiState(liveZones = true, zones = listOf(zone), point = GeoPoint(1.0, 1.0))
        assertTrue(state.matchingZones.isEmpty())
        assertTrue(state.copy(point = null).matchingZones.isEmpty())
    }
}
