package com.example.mobileapplication.ui.parking.permit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplication.data.model.ParkingZone
import com.example.mobileapplication.data.model.ResidentPermit
import com.example.mobileapplication.data.repository.PermitStore
import com.example.mobileapplication.data.repository.SamplePermit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Dialogs the permit screen can show. */
enum class PermitDialog { ZONE_INFO, PERMIT_DETAILS, NOTIFICATIONS_BLOCKED, PERMIT_EXPIRED, REMINDER_PASSED }

data class PermitUiState(
    val zone: ParkingZone = SamplePermit.zone,
    val permit: ResidentPermit? = null,
    val reminderEnabled: Boolean = false,
    val dialog: PermitDialog? = null,
    val isLoading: Boolean = true,
    val liveZones: Boolean = false,
    val zones: List<com.example.mobileapplication.data.model.CouncilPermitZone> = emptyList(),
    val zoneStatus: com.example.mobileapplication.data.repository.FeedStatus = com.example.mobileapplication.data.repository.FeedStatus.LOADING,
    val point: com.example.mobileapplication.ui.parking.GeoPoint? = null,
    val postcode: String? = null,
    val fromPostcode: Boolean = false,
    val locationLoading: Boolean = false,
    val locationFailed: Boolean = false,
    val selectedZoneId: String? = null,
    val savedVehicle: String? = null,
    val savingPermit: Boolean = false,
    val permitSaved: Boolean = false,
    val permitSaveFailed: Boolean = false
) {
    val matchingZones get() = point?.let { p -> zones.filter { it.active && it.contains(p) } }.orEmpty()
    val selectedZone get() = zones.find { it.id == selectedZoneId } ?: matchingZones.firstOrNull() ?: zones.firstOrNull()
}


/**
 * Screen 4: zone result, the stored resident's permit and the expiry-reminder switch.
 * Notification permission is handled by the screen; this only acts on the outcome.
 */
class PermitViewModel(
    private val store: PermitStore,
    private val scheduler: PermitReminderScheduler,
    private val loadZones: (suspend () -> com.example.mobileapplication.data.remote.PermitZoneDataset)? = null,
    savedPostcode: kotlinx.coroutines.flow.Flow<String?> = kotlinx.coroutines.flow.flowOf(null),
    private val postcodeLookup: suspend (String) -> com.example.mobileapplication.ui.parking.GeoPoint? = com.example.mobileapplication.data.remote.PostcodeLookupApi::find,
    savedVehicle: kotlinx.coroutines.flow.Flow<String?> = kotlinx.coroutines.flow.flowOf(null),
    private val maySchedule: suspend () -> Boolean = { true }
) : ViewModel() {
    private val _uiState = MutableStateFlow(PermitUiState(liveZones = loadZones != null))
    private var locationVersion = 0
    private var postcodeJob: kotlinx.coroutines.Job? = null
    private var refreshJob: kotlinx.coroutines.Job? = null
    val uiState = _uiState.asStateFlow()

    fun refreshZones() {
        val loader = loadZones ?: return
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(zoneStatus = com.example.mobileapplication.data.repository.FeedStatus.LOADING) }
            try {
                val result = loader()
                _uiState.update { it.copy(zones = result.zones, zoneStatus = if (result.cached)
                    com.example.mobileapplication.data.repository.FeedStatus.CACHED else com.example.mobileapplication.data.repository.FeedStatus.ONLINE) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) {
                _uiState.update { it.copy(zoneStatus = if (it.zones.isEmpty()) com.example.mobileapplication.data.repository.FeedStatus.ERROR else com.example.mobileapplication.data.repository.FeedStatus.CACHED) }
            }
        }
    }

    fun selectZone(id: String) {
        _uiState.update { state ->
            if (state.zones.none { it.id == id }) state
            else state.copy(selectedZoneId = id, dialog = PermitDialog.ZONE_INFO)
        }
    }
    fun locating() {
        locationVersion++
        postcodeJob?.cancel()
        _uiState.update { it.copy(locationLoading = true, locationFailed = false) }
    }
    fun located(point: com.example.mobileapplication.ui.parking.GeoPoint) {
        locationVersion++
        postcodeJob?.cancel()
        _uiState.update { it.copy(point = point, fromPostcode = false, locationLoading = false, locationFailed = false, selectedZoneId = null) }
    }
    fun locationUnavailable() { _uiState.update { it.copy(locationLoading = false, locationFailed = true) } }

    init {
        viewModelScope.launch {
            savedVehicle.distinctUntilChanged().collect { registration ->
                _uiState.update { it.copy(savedVehicle = registration?.let(com.example.mobileapplication.domain.cleanairzone.RegistrationValidator::format)) }
            }
        }
        if (loadZones != null) {
            refreshZones()
            viewModelScope.launch {
                savedPostcode.distinctUntilChanged().catch { error ->
                    if (error is kotlinx.coroutines.CancellationException) throw error else emit(null)
                }.collect { postcode ->
                    val version = ++locationVersion
                    postcodeJob?.cancel()
                    _uiState.update { it.copy(postcode = postcode, point = null, fromPostcode = false,
                        selectedZoneId = null, locationFailed = false, locationLoading = !postcode.isNullOrBlank()) }
                    if (!postcode.isNullOrBlank()) postcodeJob = viewModelScope.launch {
                        try {
                            val point = postcodeLookup(postcode)
                            if (version != locationVersion) return@launch
                            _uiState.update { it.copy(point = point, fromPostcode = point != null, locationLoading = false, locationFailed = point == null) }
                        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                        catch (_: Exception) { if (version == locationVersion) locationUnavailable() }
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(store.permit, store.reminderEnabled, ::Pair).collect { (permit, enabled) ->
                _uiState.update { it.copy(permit = permit, reminderEnabled = enabled, isLoading = false) }
                // Re-arm stored preferences after an update/reopen; never retain a past scheduled date.
                if (enabled && permit != null && maySchedule() && !scheduler.schedule(permit)) {
                    scheduler.cancel()
                    store.setReminderEnabled(false)
                }
            }
        }
    }

    /** Called only once notifications are allowed. */
    fun enableReminder() {
        val permit = _uiState.value.permit ?: return
        viewModelScope.launch {
            if (scheduler.schedule(permit)) {
                store.setReminderEnabled(true)
            } else {
                store.setReminderEnabled(false)
                _uiState.update { it.copy(dialog = if (permit.isExpired(java.time.LocalDate.now())) PermitDialog.PERMIT_EXPIRED else PermitDialog.REMINDER_PASSED) }
            }
        }
    }

    /** Saves the permit. If the reminder is already on, it is moved to the new expiry date. */
    fun dismissPermitSaved() { _uiState.update { it.copy(permitSaved = false) } }

    fun savePermit(permit: ResidentPermit, onSaved: () -> Unit = {}) {
        if (_uiState.value.savingPermit) return
        _uiState.update { it.copy(savingPermit = true, permitSaveFailed = false) }
        viewModelScope.launch {
            try {
                store.savePermit(permit)
                if (_uiState.value.reminderEnabled && !scheduler.schedule(permit)) {
                    scheduler.cancel()
                    store.setReminderEnabled(false)
                }
                _uiState.update { it.copy(savingPermit = false, permitSaved = true) }
                onSaved()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(savingPermit = false, permitSaveFailed = true) }
            }
        }
    }

    fun disableReminder() {
        scheduler.cancel()
        viewModelScope.launch { store.setReminderEnabled(false) }
    }

    /** Permission refused or notifications blocked: leave the switch off and explain. */
    fun onNotificationsBlocked() {
        _uiState.update { it.copy(dialog = PermitDialog.NOTIFICATIONS_BLOCKED) }
    }

    fun showZoneInfo() = _uiState.update { it.copy(dialog = PermitDialog.ZONE_INFO) }

    fun showPermitDetails() = _uiState.update { it.copy(dialog = PermitDialog.PERMIT_DETAILS) }

    fun dismissDialog() = _uiState.update { it.copy(dialog = null) }
}
