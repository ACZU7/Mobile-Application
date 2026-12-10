package com.example.mobileapplication.data.remote

import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Read-only public Council map query. No device location or account data is sent. */
object CouncilParkingApi {
    fun fetch(): String {
        val query = "f=json&where=1%3D1&outFields=OBJECTID,NAME,NUMBER_LEVELS,AREA_NAME,SPACES,OPERATING_TIMES,TYPE_DESCRIPTION&outSR=4326&returnGeometry=true"
        val connection = URL("https://maps1.bristol.gov.uk/server/rest/services/Pinpoint131/MapServer/180/query?$query").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 35_000
            connection.setRequestProperty("User-Agent", "BristolCityCompanion/1.0 (Android coursework pilot)")
            connection.setRequestProperty("Accept", "application/json")
            check(connection.responseCode == 200) { "Parking service unavailable" }
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val text = StringBuilder()
                val buffer = CharArray(8192)
                while (true) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    check(text.length + count <= 2_000_000) { "Parking response too large" }
                    text.append(buffer, 0, count)
                }
                text.toString()
            }
        } finally { connection.disconnect() }
    }

    fun parse(json: String): List<CarPark> {
        val root = JSONObject(json)
        check(!root.has("error") && !root.optBoolean("exceededTransferLimit")) { "Incomplete parking response" }
        val elements = root.getJSONArray("features")
        return buildList {
            for (i in 0 until elements.length()) {
                val item = elements.getJSONObject(i)
                val tags = item.optJSONObject("attributes") ?: continue
                val name = tags.optString("NAME").trim().takeIf { it.isNotEmpty() && it != "null" } ?: continue
                val point = item.optJSONObject("geometry") ?: continue
                val lat = point.optDouble("y", Double.NaN)
                val lon = point.optDouble("x", Double.NaN)
                if (!lat.isFinite() || !lon.isFinite() || lat !in 51.38..51.55 || lon !in -2.75..-2.45) continue
                add(CarPark(
                    id = "bcc-${tags.getLong("OBJECTID")}",
                    nameRes = R.string.parking_live_unnamed,
                    type = ParkingType.CAR_PARK,
                    area = when { lat > 51.48 -> ParkingArea.NORTH; lat < 51.44 -> ParkingArea.SOUTH; lon > -2.56 -> ParkingArea.EAST; else -> ParkingArea.CENTRE },
                    addressRes = R.string.parking_live_unknown,
                    openingInformationRes = R.string.parking_live_unknown,
                    priceNoteRes = R.string.parking_live_tariff,
                    spacesNoteRes = R.string.parking_live_availability,
                    latitude = lat, longitude = lon,
                    category = when (tags.optString("NUMBER_LEVELS")) {
                        "MSCP", "U/ground" -> ParkingCategory.MULTI_STOREY
                        "Surface" -> ParkingCategory.SURFACE
                        else -> ParkingCategory.UNKNOWN
                    },
                    hasEvCharging = false,
                    realName = name, realAddress = null, // AREA_NAME is a dataset grouping, not a street address.
                    realOpeningHours = tags.optString("OPERATING_TIMES").takeIf { it.isNotBlank() && it != "null" }
                        ?.replace(Regex("24hrs?\\s+7\\s+days?\\s+a\\s+week", RegexOption.IGNORE_CASE), "24 hours, 7 days a week"),
                    capacity = tags.optDouble("SPACES", Double.NaN).takeIf { it.isFinite() && it > 0 }?.toInt(),
                    fee = tags.optString("TYPE_DESCRIPTION").takeIf { it.isNotBlank() && it != "null" },
                    isReal = true
                ))
            }
        }.distinctBy { it.realName to (it.latitude to it.longitude) }.sortedBy { it.realName }
    }
}
