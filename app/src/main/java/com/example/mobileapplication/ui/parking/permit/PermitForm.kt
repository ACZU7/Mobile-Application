package com.example.mobileapplication.ui.parking.permit

import androidx.annotation.StringRes
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.ResidentPermit
import com.example.mobileapplication.domain.cleanairzone.RegistrationValidation
import com.example.mobileapplication.domain.cleanairzone.RegistrationValidator
import java.time.LocalDate

/** What was typed on "Add my permit". Free of Android types so it can be unit tested. */
data class PermitForm(val zone: String = "", val vehicle: String = "", val expiry: LocalDate? = null) {

    /** The permit to save, or null if [errors] finds a problem. */
    fun toPermit(today: LocalDate): ResidentPermit? =
        if (errors(today).any) null
        else ResidentPermit(zone.trim().uppercase(), "", RegistrationValidator.format(vehicle), expiry!!)

    fun errors(today: LocalDate) = PermitFormErrors(
        zone = R.string.permit_error_zone.takeUnless { zone.trim().matches(ZONE) },
        vehicle = R.string.permit_error_vehicle.takeUnless { RegistrationValidator.validate(vehicle) is RegistrationValidation.Valid },
        expiry = R.string.permit_error_expiry.takeIf { expiry == null || expiry.isBefore(today) }
    )

    private companion object {
        val ZONE = Regex("[A-Za-z0-9]{1,4}")
    }
}

/** The message under each field, or null where there is no problem. */
data class PermitFormErrors(
    @param:StringRes val zone: Int? = null,
    @param:StringRes val vehicle: Int? = null,
    @param:StringRes val expiry: Int? = null
) {
    val any get() = zone != null || vehicle != null || expiry != null
}
