package com.example.mobileapplication.data.repository

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.io.IOException

/**
 * Where the local demonstration [UserProfile] is kept.
 * An interface so ViewModel tests can use an in-memory fake.
 */
interface ProfileRepository {

    /** The saved profile. Emits an empty [UserProfile] when nothing has been saved. */
    val profile: Flow<UserProfile>

    /** Replaces the saved profile. Null fields are removed. */
    suspend fun save(profile: UserProfile)

    /** Changes the shared vehicle without replacing other profile fields. */
    suspend fun updateVehicleRegistration(registration: String?) {
        save(profile.first().copy(vehicleRegistration = registration))
    }

    /** Deletes the current account's profile from the phone. Other accounts' profiles are kept. */
    suspend fun clear()
}

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "demo_profile",
    produceMigrations = { listOf(DropUnownedProfile) }
)

/**
 * Profiles saved before each account had its own were kept under plain keys
 * ("name", "postcode", …) with no owner. They are dropped once, as nobody can
 * tell whose they were.
 */
internal object DropUnownedProfile : DataMigration<Preferences> {
    private val legacyKeys = listOf("name", "email", "postcode", "vehicle_registration", "owner_email")
        .map { stringPreferencesKey(it) }

    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        legacyKeys.any { it in currentData }

    override suspend fun migrate(currentData: Preferences): Preferences =
        currentData.toMutablePreferences().apply { legacyKeys.forEach { remove(it) } }.toPreferences()

    override suspend fun cleanUp() = Unit
}

/**
 * Keeps one demo profile per signed-in account in Preferences DataStore, so it is
 * still there after the app is closed, after signing out, and after someone else
 * has used the phone. It is never sent anywhere.
 *
 * Every field is saved under a key that starts with the account's email
 * ("resident@example.com/name"). [profile] shows the profile of the account in
 * [account]; with no account (signed out, or a guest) it is empty and nothing can be saved.
 *
 * @param store Where the profiles are saved.
 * @param account The email of the signed-in account, or null for a guest or nobody.
 */
class DataStoreProfileRepository(
    private val store: DataStore<Preferences>,
    private val account: Flow<String?>
) : ProfileRepository {

    /** The app's repository: profiles of the account signed in through [AuthRepository]. */
    constructor(context: Context) : this(
        context.applicationContext.profileDataStore,
        AuthRepository.getInstance(context).session.map { session ->
            session?.takeIf { it.role != Role.GUEST }?.email
        }
    )

    override val profile: Flow<UserProfile> = combine(
        account.map { it?.let(::ownerOf) }.distinctUntilChanged(),
        store.data
            // A damaged or unreadable file means "no profile" rather than a crash.
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
    ) { owner, prefs ->
        if (owner == null) UserProfile() else UserProfile(
            name = prefs[keyFor(owner, NAME)],
            email = prefs[keyFor(owner, EMAIL)],
            postcode = prefs[keyFor(owner, POSTCODE)],
            vehicleRegistration = prefs[keyFor(owner, VEHICLE)]
        )
    }.distinctUntilChanged()

    override suspend fun save(profile: UserProfile) {
        val owner = currentOwner()
        store.edit { prefs ->
            prefs.setOrRemove(keyFor(owner, NAME), profile.name)
            prefs.setOrRemove(keyFor(owner, EMAIL), profile.email)
            prefs.setOrRemove(keyFor(owner, POSTCODE), profile.postcode)
            prefs.setOrRemove(keyFor(owner, VEHICLE), profile.vehicleRegistration)
        }
    }

    override suspend fun clear() {
        val owner = currentOwner()
        store.edit { prefs -> FIELDS.forEach { prefs.remove(keyFor(owner, it)) } }
    }

    override suspend fun updateVehicleRegistration(registration: String?) {
        val owner = currentOwner()
        store.edit { it.setOrRemove(keyFor(owner, VEHICLE), registration) }
    }

    /** The account whose profile is changed. Guests and signed-out users have no profile to change. */
    private suspend fun currentOwner(): String =
        account.first()?.let(::ownerOf) ?: throw IllegalStateException("No signed-in account has a profile")

    private fun MutablePreferences.setOrRemove(key: Preferences.Key<String>, value: String?) {
        if (value == null) remove(key) else this[key] = value
    }

    internal companion object {
        const val NAME = "name"
        const val EMAIL = "email"
        const val POSTCODE = "postcode"
        const val VEHICLE = "vehicle_registration"
        private val FIELDS = listOf(NAME, EMAIL, POSTCODE, VEHICLE)

        /** The same account however its email was typed. */
        fun ownerOf(email: String): String = email.trim().lowercase()

        /** The key of one [field] of [owner]'s profile, for example "resident@example.com/name". */
        fun keyFor(owner: String, field: String): Preferences.Key<String> = stringPreferencesKey("$owner/$field")
    }
}
