package com.example.mobileapplication.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileapplication.data.model.Session
import com.example.mobileapplication.data.model.UserProfile
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.data.repository.DataStorePermitStore
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import com.example.mobileapplication.data.repository.DataStoreRentReminderSettings
import com.example.mobileapplication.data.repository.ProfileRepository
import com.example.mobileapplication.data.repository.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Everything the Profile screen shows.
 *
 * @property profile The saved profile, or null while it is still loading.
 * @property session Who is signed in (a guest, resident or admin), or null if nobody is.
 * @property rentReminderOn True when the rent reminder is on.
 * @property permitReminderOn True when the parking permit reminder is on.
 * @property showClearDialog True while the "Clear my details" confirmation is open.
 * @property message A one-off message to show in a snackbar, or null.
 */
data class ProfileUiState(
    val profile: UserProfile? = null,
    val session: Session? = null,
    val rentReminderOn: Boolean = false,
    val permitReminderOn: Boolean = false,
    val showClearDialog: Boolean = false,
    val message: ProfileMessage? = null
)

/** One-off messages the Profile screen shows after an action. */
enum class ProfileMessage {
    SAVED,

    /** The form was empty and nothing had been saved before. */
    NOTHING_TO_SAVE,
    CLEARED,
    SAVE_FAILED,
    CLEAR_FAILED
}

/**
 * The ViewModel for the Profile and Edit details screens (the "VM" in MVVM).
 *
 * It reads the saved demo profile from the [ProfileRepository], holds what the
 * user types on the edit form, validates it with [ProfileFormValidator], saves
 * it, and clears it after the user confirms.
 *
 * It also shows who is signed in and signs out through the [SessionManager].
 * Signing out preserves the profile; guest and signed-out views hide it.
 *
 * Both screens share one instance (scoped to the profile navigation graph).
 */
class ProfileViewModel(
    private val repository: ProfileRepository,
    private val sessions: SessionManager,
    rentReminderOn: Flow<Boolean> = flowOf(false),
    permitReminderOn: Flow<Boolean> = flowOf(false)
) : ViewModel() {

    private val dialogAndMessage = MutableStateFlow(ProfileUiState())

    /** The state of the Profile screen. */
    val uiState: StateFlow<ProfileUiState> =
        combine(
            repository.profile, sessions.session, rentReminderOn, permitReminderOn, dialogAndMessage
        ) { profile, session, rent, permit, extra ->
            extra.copy(profile = profile, session = session, rentReminderOn = rent, permitReminderOn = permit)
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState())

    private val _form = MutableStateFlow(ProfileFormState())

    /** The state of the Edit details form. */
    val form: StateFlow<ProfileFormState> = _form.asStateFlow()

    /**
     * Called when the user opens the Edit screen: fills the form with the saved values.
     * With no saved email, it uses the one the resident signed in with.
     */
    fun startEditing() {
        val profile = uiState.value.profile ?: UserProfile()
        _form.value = ProfileFormState.from(profile.copy(email = profile.email ?: uiState.value.session?.email))
    }

    /** Called when the name text changes. Also clears its error. */
    fun onNameChanged(text: String) = _form.update { it.copy(name = text, nameError = null) }

    /** Called when the email text changes. Also clears its error. */
    fun onEmailChanged(text: String) = _form.update { it.copy(email = text, emailError = null) }

    /**
     * Called when the postcode text changes. Also clears its error.
     *
     * The text is kept exactly as typed (changing it here while the keyboard is
     * still composing can lose letters); the screen shows it in capitals, and
     * [save] stores the standard form, for example "BS1 5TR".
     */
    fun onPostcodeChanged(text: String) = _form.update { it.copy(postcode = text, postcodeError = null) }

    /** Called when the registration text changes. Also clears its error. Kept as typed, like the postcode. */
    fun onVehicleChanged(text: String) = _form.update { it.copy(vehicleRegistration = text, vehicleError = null) }

    /**
     * Called when the user taps Save. Shows an error next to every wrong field;
     * if there are none, saves the profile in the background.
     *
     * @return True when validation accepted the save. Navigation waits for [onSaved].
     */
    fun save(onSaved: () -> Unit = {}): Boolean {
        if (_form.value.saving) return false
        val checked = ProfileFormValidator.validate(_form.value)
        _form.value = checked
        if (!checked.isValid) return false
        val profile = ProfileFormValidator.toProfile(checked)
        _form.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val message = try {
                val hadDetails = !repository.profile.first().isEmpty
                repository.save(profile)
                when {
                    !profile.isEmpty -> ProfileMessage.SAVED
                    hadDetails -> ProfileMessage.CLEARED
                    else -> ProfileMessage.NOTHING_TO_SAVE
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ProfileMessage.SAVE_FAILED
            }
            dialogAndMessage.update { it.copy(message = message) }
            _form.update { it.copy(saving = false, saveFailed = message == ProfileMessage.SAVE_FAILED) }
            if (message != ProfileMessage.SAVE_FAILED) onSaved()
        }
        return true
    }

    /** Called when the user taps "Clear my details": asks for confirmation first. */
    fun onClearRequested() = dialogAndMessage.update { it.copy(showClearDialog = true) }

    /** Called when the user cancels the confirmation. Nothing is deleted. */
    fun onClearDismissed() = dialogAndMessage.update { it.copy(showClearDialog = false) }

    /** Called when the user confirms: deletes the profile from the phone. */
    fun onClearConfirmed() {
        dialogAndMessage.update { it.copy(showClearDialog = false) }
        viewModelScope.launch {
            val message = try {
                repository.clear()
                _form.value = ProfileFormState()
                ProfileMessage.CLEARED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ProfileMessage.CLEAR_FAILED
            }
            dialogAndMessage.update { it.copy(message = message) }
        }
    }

    /**
     * Called when the user taps "Sign out" (or "Sign in" as a guest). Ends the session
     * while retaining the profile. The app shell then returns to Login.
     */
    fun signOut() {
        viewModelScope.launch { sessions.signOut() }
    }

    /** Called once the screen has shown [ProfileUiState.message]. */
    fun onMessageShown() = dialogAndMessage.update { it.copy(message = null) }

    /** Creates the ViewModel with the DataStore-backed repository. */
    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        /** Factory used by `viewModel(factory = ProfileViewModel.Factory)`. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                ProfileViewModel(
                    repository = DataStoreProfileRepository(app),
                    sessions = AuthRepository.getInstance(app),
                    rentReminderOn = DataStoreRentReminderSettings(app).reminderEnabled,
                    permitReminderOn = DataStorePermitStore(app).reminderEnabled
                )
            }
        }
    }
}
