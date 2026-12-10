package com.example.mobileapplication.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI

data class VehicleDetails(
    val registration: String, val make: String?, val colour: String?,
    val fuel: String?, val euroStatus: String?, val year: String?,
    val taxStatus: String?, val motStatus: String?
)

enum class VehicleLookupError { NOT_CONFIGURED, NOT_FOUND, RATE_LIMITED, UNAVAILABLE }
class VehicleLookupException(val reason: VehicleLookupError) : Exception()
fun interface VehicleLookup {
    suspend fun find(registration: String): VehicleDetails

    /** False when the lookup can't work at all (no server address or token), so screens can say so before anyone taps. */
    val isConfigured: Boolean get() = true
}

/**
 * True when [endpoint] and [token] can be used: an https address (or http on this
 * computer, for testing) and a token. They come from local.properties through BuildConfig.
 */
fun isVehicleLookupConfigured(endpoint: String, token: String): Boolean {
    val uri = runCatching { URI(endpoint) }.getOrNull() ?: return false
    val local = uri.host in listOf("127.0.0.1", "10.0.2.2", "localhost")
    return !uri.host.isNullOrBlank() && (uri.scheme == "https" || (uri.scheme == "http" && local)) && token.isNotBlank()
}

/** Calls our server, which holds the DVLA API key. Never calls DVLA with a key in the APK. */
class VehicleLookupApi(private val endpoint: String, private val token: String) : VehicleLookup {
    override val isConfigured: Boolean = isVehicleLookupConfigured(endpoint, token)

    override suspend fun find(registration: String): VehicleDetails = withContext(Dispatchers.IO) {
        if (!isConfigured) throw VehicleLookupException(VehicleLookupError.NOT_CONFIGURED)
        val uri = URI(endpoint)
        val connection = uri.toURL().openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.outputStream.use { it.write(JSONObject().put("registrationNumber", registration).toString().toByteArray(Charsets.UTF_8)) }
            when (connection.responseCode) {
                200 -> Unit
                404 -> throw VehicleLookupException(VehicleLookupError.NOT_FOUND)
                429 -> throw VehicleLookupException(VehicleLookupError.RATE_LIMITED)
                else -> throw VehicleLookupException(VehicleLookupError.UNAVAILABLE)
            }
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText().also { value -> check(value.length < 32_000) } }
            val json = JSONObject(text)
            fun field(name: String) = json.optString(name).takeIf { it.isNotBlank() && it != "null" }
            check(field("registrationNumber") == registration)
            VehicleDetails(registration, field("make"), field("colour"), field("fuelType"), field("euroStatus"), field("yearOfManufacture"), field("taxStatus"), field("motStatus"))
        } finally { connection.disconnect() }
    }
}
