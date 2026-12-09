package com.example.mobileapplication.data.repository

import com.example.mobileapplication.data.model.ResidentPermit
import com.example.mobileapplication.data.model.UserProfile
import com.example.mobileapplication.domain.cleanairzone.RegistrationValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Profile is the single displayed vehicle; permit zone/expiry remain separate local data. */
class ProfileLinkedPermitStore(
    private val permits: PermitStore,
    private val profiles: ProfileRepository,
    visibleProfile: Flow<UserProfile> = profiles.profile,
    private val canSave: suspend () -> Boolean = { true }
) : PermitStore {
    override val permit: Flow<ResidentPermit?> = combine(permits.permit, visibleProfile) { permit, profile ->
        permit?.copy(vehicleRegistration = profile.vehicleRegistration?.let(RegistrationValidator::format).orEmpty())
    }
    override val reminderEnabled = permits.reminderEnabled

    override suspend fun savePermit(permit: ResidentPermit) {
        check(canSave()) { "A resident session is required" }
        val registration = RegistrationValidator.normalise(permit.vehicleRegistration)
        permits.savePermit(permit.copy(vehicleRegistration = RegistrationValidator.format(registration)))
        profiles.updateVehicleRegistration(registration)
    }

    override suspend fun setReminderEnabled(enabled: Boolean) = permits.setReminderEnabled(enabled)
}
