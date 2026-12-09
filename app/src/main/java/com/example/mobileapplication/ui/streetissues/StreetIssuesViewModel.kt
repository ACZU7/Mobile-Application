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

const val STREET_DESCRIPTION_MAX = 500
const val STREET_MAX_PHOTOS = 3

data class StreetFormState(
    val category: StreetCategory? = null,
    val description: String = "",
    val locationLabel: String = "Demo Nelson Street, Bristol BS1 2JY",
    /** Optional; the report can always be submitted without a photo. */
    val photos: List<String> = emptyList(),
    val categoryError: Int? = null,
    val descriptionError: Int? = null,
    val locationError: Int? = null,
    val latitude: Double = StreetReportRepository.SAMPLE_LATITUDE,
    val longitude: Double = StreetReportRepository.SAMPLE_LONGITUDE,
    val lookingUpAddress: Boolean = false,
    val addressLookupMessage: Int? = null
) {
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
        locationError = if (form.locationLabel.isBlank()) R.string.street_error_location else null
    )
}
class StreetIssuesViewModel(private val repository: StreetReportRepository,
    private val addressLookup: suspend (String) -> android.location.Address? = { null }) : ViewModel() {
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
    val reports = repository.reports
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
        form.update { it.copy(latitude = latitude, longitude = longitude, locationLabel = label, locationError = null) }
    }
    private var addressJob: kotlinx.coroutines.Job? = null
    fun findAddress(query: String) {
        if (query.isBlank()) return
        addressJob?.cancel()
        addressJob = viewModelScope.launch {
            form.update { it.copy(lookingUpAddress = true, addressLookupMessage = null) }
            val previous = form.value
            try {
                val result = addressLookup(query.trim())
                if (form.value.latitude != previous.latitude || form.value.longitude != previous.longitude || form.value.locationLabel != previous.locationLabel) return@launch
                if (result == null) form.update { it.copy(addressLookupMessage = R.string.street_address_not_found) }
                else {
                    coordinates(result.latitude, result.longitude, result.getAddressLine(0) ?: query.trim())
                    form.update { it.copy(addressLookupMessage = R.string.street_address_found) }
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { form.update { it.copy(addressLookupMessage = R.string.street_address_failed) } }
            finally { form.update { it.copy(lookingUpAddress = false) } }
        }
    }
    fun location(value: String) { form.update { it.copy(locationLabel = value, locationError = null) } }
    fun filter(value: StreetStatus?) { statusFilter.value = value }
    fun addPhoto(uri: String) { form.update { if (it.canAddPhoto && uri !in it.photos) it.copy(photos = it.photos + uri) else it } }
    fun removePhoto(uri: String) { form.update { it.copy(photos = it.photos - uri) } }
    fun select(reference: String) { selected.value = repository.get(reference) }
    suspend fun submit(): Boolean {
        if (busy.value) return false
        addressJob?.cancel()
        val checked = StreetReportValidator.validate(form.value)
        form.value = checked
        if (!checked.isValid) return false
        busy.value = true
        return try {
            selected.value = repository.save(checked.category!!, checked.description, checked.locationLabel, checked.photos, checked.latitude, checked.longitude)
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
