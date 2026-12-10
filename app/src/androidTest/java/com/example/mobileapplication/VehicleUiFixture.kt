package com.example.mobileapplication

import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.remote.VehicleLookupApi

internal fun vehicleLookupConfigured() = VehicleLookupApi(BuildConfig.VEHICLE_API_URL, BuildConfig.VEHICLE_API_TOKEN).isConfigured

internal fun vehicleCheckActionLabel(): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(
    if (vehicleLookupConfigured()) R.string.caz_check_button else R.string.caz_official_checker_button
)
