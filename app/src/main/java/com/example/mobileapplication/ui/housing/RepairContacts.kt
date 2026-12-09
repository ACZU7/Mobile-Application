package com.example.mobileapplication.ui.housing

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Bristol City Council's repair contacts, shown in the emergency box on step 2. */
object RepairContacts {

    /** The council's "Report a repair, damp or mould" page. */
    const val REPAIRS_PAGE_URL =
        "https://www.bristol.gov.uk/residents/housing/council-tenants/repairs-and-maintenance/report-a-repair"

    /** Emergency repairs line during the day (8.30am to 6pm). */
    const val DAY_NUMBER = "0117 922 2200"

    /** Emergency repairs line out of hours (6pm to 8.30am). */
    const val OUT_OF_HOURS_NUMBER = "0117 922 2050"

    /** The tel: address for [number], without spaces, for example "tel:01179222200". */
    fun dialUri(number: String): String = "tel:" + number.filter { it.isDigit() || it == '+' }

    /**
     * Opens the phone's dialler with [number] filled in. The user still taps Call, so
     * the app needs no call permission. Returns false if no app can dial.
     */
    fun openDialler(context: Context, number: String): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_DIAL, dialUri(number).toUri()))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
