package com.example.mobileapplication.data.remote

import com.example.mobileapplication.ui.parking.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Resolves only the saved postcode; name, email and registration are never sent here. */
object PostcodeLookupApi {
    suspend fun find(postcode: String): GeoPoint? = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(postcode.filterNot(Char::isWhitespace).uppercase(), "UTF-8")
        val connection = URL("https://api.postcodes.io/postcodes/$encoded").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode == 404) return@withContext null
            check(connection.responseCode == 200)
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val result = JSONObject(response).getJSONObject("result")
            val latitude = result.optDouble("latitude", Double.NaN)
            val longitude = result.optDouble("longitude", Double.NaN)
            check(latitude.isFinite() && longitude.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0)
            GeoPoint(latitude, longitude)
        } finally { connection.disconnect() }
    }
}
