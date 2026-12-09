package com.example.mobileapplication.data.repository

import com.example.mobileapplication.R
import kotlinx.coroutines.flow.asStateFlow
import com.example.mobileapplication.data.model.CarPark
import com.example.mobileapplication.data.model.ParkingCategory
import com.example.mobileapplication.data.model.ParkingArea
import com.example.mobileapplication.data.model.ParkingType

/** Separate Council parking feed for residents and fictional editable examples for staff. */
class ParkingRepository(private val preferences: android.content.SharedPreferences? = null, val remote: Boolean = false) {
    private val defaults: List<CarPark> = listOf(
        sample("sample-01", R.string.parking_name_01, ParkingType.CAR_PARK, ParkingArea.CENTRE, R.string.parking_address_01, 51.454, -2.593),
        sample("sample-02", R.string.parking_name_02, ParkingType.CAR_PARK, ParkingArea.CENTRE, R.string.parking_address_02, 51.452, -2.599),
        sample("sample-03", R.string.parking_name_03, ParkingType.CAR_PARK, ParkingArea.NORTH, R.string.parking_address_03, 51.49, -2.59),
        sample("sample-04", R.string.parking_name_04, ParkingType.CAR_PARK, ParkingArea.SOUTH, R.string.parking_address_04, 51.43, -2.60),
        sample("sample-05", R.string.parking_name_05, ParkingType.CAR_PARK, ParkingArea.EAST, R.string.parking_address_05, 51.46, -2.55),
        sample("sample-06", R.string.parking_name_06, ParkingType.PARK_AND_RIDE, ParkingArea.NORTH, R.string.parking_address_06, 51.51, -2.60),
        sample("sample-07", R.string.parking_name_07, ParkingType.PARK_AND_RIDE, ParkingArea.SOUTH, R.string.parking_address_07, 51.41, -2.61),
        sample("sample-08", R.string.parking_name_08, ParkingType.PARK_AND_RIDE, ParkingArea.EAST, R.string.parking_address_08, 51.47, -2.52)
    )

    private val records = kotlinx.coroutines.flow.MutableStateFlow((if (remote) emptyList() else defaults).map { park ->
        preferences?.let { prefs -> park.copy(
            sampleSpaces = prefs.getInt("${park.id}.spaces", park.sampleSpaces),
            sampleHourlyPrice = prefs.getFloat("${park.id}.price", park.sampleHourlyPrice.toFloat()).toDouble(),
            hasEvCharging = prefs.getBoolean("${park.id}.ev", park.hasEvCharging),
            category = runCatching { ParkingCategory.valueOf(prefs.getString("${park.id}.category", park.category.name)!!) }.getOrDefault(park.category)
        ) } ?: park
    })
    val changes = records.asStateFlow()
    val feedStatus = kotlinx.coroutines.flow.MutableStateFlow(if (remote) FeedStatus.LOADING else FeedStatus.SAMPLE)
    private val refreshLock = kotlinx.coroutines.sync.Mutex()
    suspend fun refresh() {
        if (!remote || !refreshLock.tryLock()) return
        try {
            feedStatus.value = FeedStatus.LOADING
            if (records.value.isEmpty()) {
                records.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching { preferences?.getString("council_json_v1", null)?.let {
                        com.example.mobileapplication.data.remote.CouncilParkingApi.parse(it)
                    } }.getOrNull().orEmpty()
                }
            }
            val parks = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val json = com.example.mobileapplication.data.remote.CouncilParkingApi.fetch()
                val parsed = com.example.mobileapplication.data.remote.CouncilParkingApi.parse(json)
                check(parsed.isNotEmpty())
                preferences?.edit()?.putString("council_json_v1", json)?.apply()
                parsed
            }
            records.value = parks
            feedStatus.value = FeedStatus.ONLINE
        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
        catch (_: Exception) {
            val cached = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { preferences?.getString("council_json_v1", null)?.let {
                    com.example.mobileapplication.data.remote.CouncilParkingApi.parse(it)
                } }.getOrNull().orEmpty()
            }
            if (records.value.isEmpty()) records.value = cached
            feedStatus.value = if (records.value.isEmpty()) FeedStatus.ERROR else FeedStatus.CACHED
        } finally { refreshLock.unlock() }
    }
    val carParks: List<CarPark> get() = records.value
    fun getCarPark(id: String): CarPark? = carParks.find { it.id == id }

    @Synchronized
    fun updateSample(id: String, spaces: Int, price: Double, ev: Boolean, category: ParkingCategory) {
        require(spaces in 0..10000 && price.isFinite() && price in 0.0..100.0)
        check(!remote) { "Live data cannot be edited" }
        requireNotNull(getCarPark(id))
        val saved = preferences?.edit()?.putInt("$id.spaces", spaces)?.putFloat("$id.price", price.toFloat())
            ?.putBoolean("$id.ev", ev)?.putString("$id.category", category.name)?.commit()
        check(saved != false) { "Could not save parking sample" }
        records.value = carParks.map { if (it.id == id) it.copy(sampleSpaces = spaces, sampleHourlyPrice = price,
            hasEvCharging = ev, category = category) else it }
    }

    companion object {
        @Volatile private var liveInstance: ParkingRepository? = null
        fun getLiveInstance(context: android.content.Context): ParkingRepository = liveInstance ?: synchronized(this) {
            liveInstance ?: ParkingRepository(context.applicationContext.getSharedPreferences("parking_live", android.content.Context.MODE_PRIVATE), true)
                .also { liveInstance = it }
        }
        @Volatile private var instance: ParkingRepository? = null
        fun getInstance(context: android.content.Context): ParkingRepository = instance ?: synchronized(this) {
            instance ?: ParkingRepository(context.applicationContext.getSharedPreferences("parking_samples", android.content.Context.MODE_PRIVATE))
                .also { instance = it }
        }
    }

    private fun sample(
        id: String, name: Int, type: ParkingType, area: ParkingArea,
        address: Int, latitude: Double, longitude: Double
    ) = CarPark(
        id, name, type, area, address,
        R.string.parking_sample_opening,
        if (type == ParkingType.CAR_PARK) R.string.parking_sample_price else R.string.parking_sample_ride_price,
        R.string.parking_sample_spaces, latitude, longitude,
        category = if (id in listOf("sample-01", "sample-02", "sample-03")) ParkingCategory.MULTI_STOREY else ParkingCategory.SURFACE,
        hasEvCharging = id in listOf("sample-01", "sample-04", "sample-06"),
        sampleDistanceMiles = listOf(0.4, 0.6, 0.8, 1.2, 1.5, 2.0, 2.4, 2.8)[id.takeLast(2).toInt() - 1],
        sampleSpaces = listOf(120, 450, 320, 80, 65, 200, 180, 150)[id.takeLast(2).toInt() - 1],
        sampleHourlyPrice = if (type == ParkingType.CAR_PARK) 2.5 else 1.0
    )
}

enum class FeedStatus { SAMPLE, LOADING, ONLINE, CACHED, ERROR }
