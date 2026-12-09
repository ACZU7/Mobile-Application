package com.example.mobileapplication.data.remote

import android.content.Context
import com.example.mobileapplication.data.model.CouncilPermitZone
import com.example.mobileapplication.ui.parking.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

data class PermitZoneDataset(val zones: List<CouncilPermitZone>, val cached: Boolean)

class CouncilPermitZoneApi(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("council_permit_zones", Context.MODE_PRIVATE)
    suspend fun load(): PermitZoneDataset = withContext(Dispatchers.IO) {
        try {
            val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
            val text = try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 20_000
                connection.setRequestProperty("Accept", "application/json")
                check(connection.responseCode == 200)
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val result = StringBuilder()
                    val buffer = CharArray(8192)
                    while (true) {
                        val n = reader.read(buffer)
                        if (n < 0) break
                        check(result.length + n <= 5_000_000)
                        result.append(buffer, 0, n)
                    }
                    result.toString()
                }
            } finally { connection.disconnect() }
            val zones = parse(text)
            check(zones.isNotEmpty())
            preferences.edit().putString("response", text).apply()
            PermitZoneDataset(zones, false)
        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
        catch (error: Exception) {
            val cached = runCatching { preferences.getString("response", null)?.let(::parse) }.getOrNull()
            if (cached.isNullOrEmpty()) throw error
            PermitZoneDataset(cached, true)
        }
    }

    companion object {
        const val ENDPOINT = "https://maps1.bristol.gov.uk/server/rest/services/Pinpoint131/MapServer/204/query?f=json&where=1%3D1&outFields=OBJECTID,CODE,AREA_NAME,STATUS,URL&outSR=4326&returnGeometry=true"
        fun parse(text: String): List<CouncilPermitZone> {
            val root = JSONObject(text)
            check(!root.has("error") && !root.optBoolean("exceededTransferLimit"))
            val features = root.getJSONArray("features")
            return buildList {
                for (i in 0 until features.length()) {
                    val feature = features.getJSONObject(i)
                    val attributes = feature.getJSONObject("attributes")
                    // The Council layer also includes its CAZ polygon with no permit code.
                    val code = attributes.optString("CODE").takeIf { it.matches(Regex("[A-Z]{2,4}")) } ?: continue
                    val sourceRings = feature.getJSONObject("geometry").getJSONArray("rings")
                    val rings = (0 until sourceRings.length()).map { r ->
                        val coordinates = sourceRings.getJSONArray(r)
                        (0 until coordinates.length()).map { p ->
                            val pair = coordinates.getJSONArray(p)
                            val lon = pair.getDouble(0); val lat = pair.getDouble(1)
                            check(lat.isFinite() && lon.isFinite() && lat in 50.0..53.0 && lon in -4.0..-1.0)
                            GeoPoint(lat, lon)
                        }.also { check(it.size >= 4) }
                    }
                    check(rings.isNotEmpty())
                    val uri = runCatching { URI(attributes.optString("URL")) }.getOrNull()
                    val official = uri?.takeIf { it.scheme == "https" && it.host == "www.bristol.gov.uk" }?.toString()
                    add(CouncilPermitZone(attributes.getLong("OBJECTID").toString(), code,
                        attributes.getString("AREA_NAME"), attributes.optString("STATUS"), official, rings))
                }
            }
        }
    }
}
