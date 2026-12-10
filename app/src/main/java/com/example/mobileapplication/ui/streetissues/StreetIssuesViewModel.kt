package com.example.mobileapplication.ui.streetissues

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.data.repository.StreetReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

const val STREET_DESCRIPTION_MAX = 500
const val STREET_MAX_PHOTOS = 3
private const val DEFAULT_LOCATION = ""

data class StreetFormState(
    val category: StreetCategory? = null,
    val description: String = "",
    val locationLabel: String = DEFAULT_LOCATION,
    /** Optional; the report can always be submitted without a photo. */
    val photos: List<String> = emptyList(),
    val categoryError: Int? = null,
    val descriptionError: Int? = null,
    val locationError: Int? = null,
    val latitude: Double = StreetReportRepository.SAMPLE_LATITUDE,
    val longitude: Double = StreetReportRepository.SAMPLE_LONGITUDE,
    /** The address is being looked up, so the pin may be about to move. */
    val findingAddress: Boolean = false,
    /** The address couldn't be found, so the pin is placed by tapping the map. */
    val addressNotFound: Boolean = false,
    /** False while the pin still shows an earlier address. */
    val pinPlaced: Boolean = false,
    /** Goes up each time Submit finds an error, so the screen scrolls to it. */
    val failedSubmits: Int = 0
) {
    /** True once there is something to lose by leaving the form. */
    val hasChanges get() = category != null || description.isNotBlank() || photos.isNotEmpty() || locationLabel != DEFAULT_LOCATION

    val isValid get() = categoryError == null && descriptionError == null && locationError == null
    val canAddPhoto get() = photos.size < STREET_MAX_PHOTOS
}
object StreetReportValidator {
    fun validate(form: StreetFormState) = form.copy(
        categoryError = if (form.category == null) R.string.street_error_category else null,
        descriptionError = when {
            form.description.isBlank() -> R.string.street_error_required
            form.description.trim().length < 10 -> R.string.street_error_short
            form.description.length > STREET_DESCRIPTION_MAX -> R.string.street_error_long
            else -> null
        },
        locationError = when {
            form.locationLabel.isBlank() -> R.string.street_error_location
            !form.pinPlaced -> R.string.street_error_pin
            else -> null
        }
    )
}
class StreetIssuesViewModel(private val repository: StreetReportRepository,
    private val session: Flow<Session?> = flowOf(null),
    private val addressFinder: AddressFinder = AddressFinder { null }) : ViewModel() {
    private val storageFailure = MutableStateFlow(false)
    val storageError = storageFailure.asStateFlow()
    private val busy = MutableStateFlow(false)
    val saving = busy.asStateFlow()
    init {
        if (repository.persistent) viewModelScope.launch {
            try { repository.load() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { storageFailure.value = true }
        }
    }
    fun dismissStorageError() { storageFailure.value = false }
    private val form = MutableStateFlow(StreetFormState())
    val formState = form.asStateFlow()
    val reports = combine(repository.reports, session) { records, current ->
        records.filter { it.belongsTo(current) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val selected = MutableStateFlow<StreetReport?>(null)
    val selectedReport = selected.asStateFlow()
    private val statusFilter = MutableStateFlow<StreetStatus?>(null)
    val filter = statusFilter.asStateFlow()
    fun category(value: StreetCategory) { form.update { it.copy(category = value, categoryError = null) } }
    fun description(value: String) { form.update { it.copy(description = value, descriptionError = null) } }
    /** Coordinates and label change together so the saved report matches its map pin. */
    fun coordinates(latitude: Double, longitude: Double, label: String) {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
        form.update { it.copy(latitude = latitude, longitude = longitude, locationLabel = label, locationError = null,
            findingAddress = false, addressNotFound = false, pinPlaced = true) }
    }
    fun location(value: String) { form.update { it.copy(locationLabel = value, locationError = null, pinPlaced = false) } }
    /** Saves a typed address and moves the pin to it. If it can't be found, the pin is placed by tapping the map. */
    suspend fun address(value: String) {
        pinLookup?.cancel()
        val label = value.trim()
        form.update { it.copy(locationLabel = label, locationError = null, findingAddress = true, addressNotFound = false, pinPlaced = false) }
        val point = addressFinder.find(label)
        form.update {
            when {
                // The form was sent, or another location was chosen, while this one was being found.
                !it.findingAddress || it.locationLabel != label -> it
                point == null -> it.copy(findingAddress = false, addressNotFound = true, pinPlaced = false)
                else -> it.copy(latitude = point.latitude, longitude = point.longitude, findingAddress = false, pinPlaced = true)
            }
        }
    }
    private var pinLookup: kotlinx.coroutines.Job? = null
    fun movePin(latitude: Double, longitude: Double) {
        require(latitude.isFinite() && latitude in -90.0..90.0 && longitude.isFinite() && longitude in -180.0..180.0)
        pinLookup?.cancel()
        form.update { it.copy(latitude = latitude, longitude = longitude, pinPlaced = true, locationError = null,
            findingAddress = true, addressNotFound = false, locationLabel = "") }
        pinLookup = viewModelScope.launch {
            val label = addressFinder.streetAt(latitude, longitude)
            form.update {
                if (!it.findingAddress || it.latitude != latitude || it.longitude != longitude) it
                else it.copy(locationLabel = label.orEmpty(), findingAddress = false, addressNotFound = label == null)
            }
        }
    }
    fun discard() { pinLookup?.cancel(); form.value = StreetFormState() }
    fun filter(value: StreetStatus?) { statusFilter.value = value }
    fun addPhoto(uri: String) { form.update { if (it.canAddPhoto && uri !in it.photos) it.copy(photos = it.photos + uri) else it } }
    fun removePhoto(uri: String) { form.update { it.copy(photos = it.photos - uri) } }
    fun select(reference: String) { selected.value = repository.get(reference) }
    suspend fun submit(): Boolean {
        if (busy.value || form.value.findingAddress) return false
        val checked = StreetReportValidator.validate(form.value)
        form.value = if (checked.isValid) checked else checked.copy(failedSubmits = checked.failedSubmits + 1)
        if (!checked.isValid) return false
        busy.value = true
        return try {
            val current = session.first()
            selected.value = repository.save(checked.category!!, checked.description, checked.locationLabel, checked.photos, checked.latitude, checked.longitude,
                ownerEmail = current?.email?.takeIf { current.role == Role.RESIDENT })
            storageFailure.value = false
            form.value = StreetFormState()
            true
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { storageFailure.value = true; false }
        finally { busy.value = false }
    }
    companion object {
        fun filtered(reports: List<StreetReport>, status: StreetStatus?) = reports.filter { status == null || it.status == status }
    }
}
