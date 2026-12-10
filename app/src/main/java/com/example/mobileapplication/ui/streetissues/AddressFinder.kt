package com.example.mobileapplication.ui.streetissues

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.mobileapplication.ui.parking.GeoPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/** Finds where a typed address is, so the map pin can move there. An interface so tests can use a fake. */
fun interface AddressFinder {
    /** Null when the address can't be found in Bristol. */
    suspend fun find(address: String): GeoPoint?

    suspend fun streetAt(latitude: Double, longitude: Double): String? = null
}

/** A nearby postal area is not proof that the requested street exists. */
internal fun addressMatchesQuery(query: String, street: String?, postcode: String?): Boolean {
    fun normalise(value: String) = value.lowercase(Locale.UK).replace(Regex("[^a-z0-9]+"), " ").trim()
    val requested = normalise(query)
    val road = street?.let(::normalise)?.takeIf { it.isNotBlank() }
    val postal = postcode?.let(::normalise)?.takeIf { it.isNotBlank() }
    return (road != null && Regex("\\b${Regex.escape(road)}\\b").containsMatchIn(requested)) ||
        (postal != null && requested.removeSuffix(" bristol").replace(" ", "") == postal.replace(" ", ""))
}

/** A few main streets (approximate middle points), so the pin still moves with no internet connection. */
object BristolStreets {
    private val streets = mapOf(
        "nelson street" to GeoPoint(51.4566, -2.5937),
        "park street" to GeoPoint(51.4547, -2.6046),
        "gloucester road" to GeoPoint(51.4770, -2.5890),
        "whiteladies road" to GeoPoint(51.4650, -2.6110),
        "stapleton road" to GeoPoint(51.4625, -2.5715),
        "north street" to GeoPoint(51.4415, -2.6095),
        "college road" to GeoPoint(51.4612, -2.6195),
        "college green" to GeoPoint(51.4525, -2.6010)
    )

    fun find(address: String): GeoPoint? {
        val text = address.lowercase(Locale.UK)
        return streets.entries.firstOrNull { (name, _) -> Regex("\\b$name\\b").containsMatchIn(text) }?.value
    }
}

/** Asks Android's own address search, and falls back to [BristolStreets]. */
class BristolAddressFinder(context: Context) : AddressFinder {
    private val appContext = context.applicationContext

    override suspend fun find(address: String): GeoPoint? = try {
        withTimeoutOrNull(TIMEOUT_MILLIS) { search(address) }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null // No connection, or the phone has no address search.
    } ?: BristolStreets.find(address)

    override suspend fun streetAt(latitude: Double, longitude: Double): String? = try {
        withTimeoutOrNull(TIMEOUT_MILLIS) {
            if (!Geocoder.isPresent()) return@withTimeoutOrNull null
            val geocoder = Geocoder(appContext, Locale.UK)
            val found = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<List<Address>> { continuation ->
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) { if (continuation.isActive) continuation.resume(addresses) }
                        override fun onError(errorMessage: String?) { if (continuation.isActive) continuation.resume(emptyList()) }
                    })
                }
            } else withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1).orEmpty()
            }
            found.firstOrNull()?.let { address ->
                address.thoroughfare?.takeIf { it.isNotBlank() }?.let { street ->
                    listOfNotNull(address.subThoroughfare, street, address.locality, address.postalCode).joinToString(", ")
                }
            }
        }
    } catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) { null }

    private suspend fun search(address: String): GeoPoint? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale.UK)
        val query = if (address.contains("bristol", ignoreCase = true)) address else "$address, Bristol"
        val found: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocationName(query, MAX_RESULTS, SOUTH, WEST, NORTH, EAST, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) { if (continuation.isActive) continuation.resume(addresses) }
                    override fun onError(errorMessage: String?) { if (continuation.isActive) continuation.resume(emptyList()) }
                })
            }
        } else withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(query, MAX_RESULTS, SOUTH, WEST, NORTH, EAST).orEmpty()
        }
        // A result with no street is only "Bristol" itself: the address was not really found.
        return found.firstOrNull { it.latitude in SOUTH..NORTH && it.longitude in WEST..EAST &&
            addressMatchesQuery(address, it.thoroughfare, it.postalCode) }
            ?.let { GeoPoint(it.latitude, it.longitude) }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 6_000L
        const val MAX_RESULTS = 3
        const val SOUTH = 51.39
        const val NORTH = 51.55
        const val WEST = -2.73
        const val EAST = -2.45
    }
}
