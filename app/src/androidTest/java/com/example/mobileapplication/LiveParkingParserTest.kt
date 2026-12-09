package com.example.mobileapplication

import com.example.mobileapplication.data.model.ParkingCategory
import com.example.mobileapplication.data.remote.CouncilParkingApi
import org.junit.Assert.*
import org.junit.Test

class LiveParkingParserTest {
    @Test fun missingFieldsStayUnknownAndCouncilCoordinatesArePreserved() {
        val parks = CouncilParkingApi.parse("""{"features":[
          {"geometry":{"y":51.45,"x":-2.59},"attributes":{"OBJECTID":42,"NAME":"Real parking"}},
          {"geometry":{"y":52.0,"x":-2.59},"attributes":{"OBJECTID":43,"NAME":"Outside Bristol"}}
        ]}""")
        assertEquals(1, parks.size)
        val park = parks.single()
        assertTrue(park.isReal)
        assertEquals("bcc-42", park.id)
        assertEquals(51.45, park.latitude, 0.00001)
        assertNull(park.capacity)
        assertNull(park.realOpeningHours)
        assertNull(park.realAddress)
        assertEquals(ParkingCategory.UNKNOWN, park.category)
    }

    @Test fun capacityIsTotalCapacityAndUntimestampedOccupancyIsIgnored() {
        val park = CouncilParkingApi.parse("""{"features":[
          {"geometry":{"y":51.45,"x":-2.59},"attributes":{"OBJECTID":1,
            "NAME":"Parking","SPACES":250,"OCCUPANCY":0,"OCCUPANCYCURRENT":null,"NUMBER_LEVELS":"MSCP"
          }}
        ]}""").single()
        assertEquals(250, park.capacity)
        assertFalse(park.hasEvCharging)
        assertEquals(ParkingCategory.MULTI_STOREY, park.category)
    }

    @Test(expected = IllegalStateException::class)
    fun partialServiceResponsesAreRejected() {
        CouncilParkingApi.parse("""{"error":{"message":"Query failed"},"features":[]}""")
    }
}
