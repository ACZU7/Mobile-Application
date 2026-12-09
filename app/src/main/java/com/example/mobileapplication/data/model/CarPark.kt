package com.example.mobileapplication.data.model

import androidx.annotation.StringRes
import com.example.mobileapplication.R

/** Fictional prototype location. Coordinates and all information are illustrative only. */
data class CarPark(
    val id: String,
    @param:StringRes val nameRes: Int,
    val type: ParkingType,
    val area: ParkingArea,
    @param:StringRes val addressRes: Int,
    @param:StringRes val openingInformationRes: Int,
    @param:StringRes val priceNoteRes: Int,
    @param:StringRes val spacesNoteRes: Int,
    val latitude: Double,
    val longitude: Double,
    val category: ParkingCategory = ParkingCategory.SURFACE,
    val hasEvCharging: Boolean = false,
    val sampleDistanceMiles: Double = 0.4,
    val sampleSpaces: Int = 120,
    val sampleHourlyPrice: Double = 2.5,
    val realName: String? = null,
    val realAddress: String? = null,
    val realOpeningHours: String? = null,
    val capacity: Int? = null,
    val fee: String? = null,
    val isReal: Boolean = false
) {
    /** The type name shown everywhere: "Park & Ride", or the kind of car park. The same names as the filters. */
    val typeLabelRes: Int
        @StringRes get() = if (type == ParkingType.PARK_AND_RIDE) R.string.parking_type_park_and_ride else category.labelRes
}


enum class ParkingCategory(@param:StringRes val labelRes: Int) {
    UNKNOWN(R.string.parking_category_unknown),
    MULTI_STOREY(R.string.parking_multi_storey),
    SURFACE(R.string.parking_surface)
}

enum class ParkingType { CAR_PARK, PARK_AND_RIDE }

enum class ParkingArea(@param:StringRes val labelRes: Int) {
    CENTRE(R.string.parking_area_centre),
    NORTH(R.string.parking_area_north),
    SOUTH(R.string.parking_area_south),
    EAST(R.string.parking_area_east)
}
