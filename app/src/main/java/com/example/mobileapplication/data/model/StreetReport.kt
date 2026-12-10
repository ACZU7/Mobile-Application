package com.example.mobileapplication.data.model

import com.example.mobileapplication.R
import java.time.LocalDate

enum class StreetCategory(val labelRes: Int) {
    POTHOLE(R.string.street_pothole), STREET_LIGHT(R.string.street_light),
    FLY_TIPPING(R.string.street_fly_tipping), GRAFFITI(R.string.street_graffiti)
}
enum class StreetStatus(val labelRes: Int) {
    SUBMITTED(R.string.street_submitted), IN_PROGRESS(R.string.street_in_progress), FIXED(R.string.street_fixed)
}
/** A street report, saved only on this device, with the location of its own map pin. */
data class StreetReport(
    val reference: String,
    val category: StreetCategory,
    val description: String,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    /** Optional photos, saved in this app's private storage (file URIs). Never uploaded. */
    val imageUris: List<String> = emptyList(),
    val createdDate: LocalDate,
    val status: StreetStatus,
    /** Null for guest and legacy reports; never infer an owner from the current session. */
    val ownerEmail: String? = null
)

fun StreetReport.belongsTo(session: Session?): Boolean =
    session?.role == Role.RESIDENT && ownerEmail != null &&
        ownerEmail.equals(session.email, ignoreCase = true)
