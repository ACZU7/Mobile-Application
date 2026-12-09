package com.example.mobileapplication.data.model

import com.example.mobileapplication.ui.parking.GeoPoint
import kotlin.math.abs

data class ZonePolygon(val outer: List<GeoPoint>, val holes: List<List<GeoPoint>>)

data class CouncilPermitZone(
    val id: String, val code: String, val name: String, val status: String,
    val officialUrl: String?, val rings: List<List<GeoPoint>>
) {
    val active get() = status.equals("In force", ignoreCase = true)
    /** Even/odd containment handles holes and disconnected parts, independent of ring winding. */
    fun contains(point: GeoPoint): Boolean = rings.count { inRing(point, it) } % 2 == 1

    val polygons: List<ZonePolygon> by lazy {
        val areas = rings.map { ring -> abs(ring.indices.sumOf { i ->
            val a = ring[i]; val b = ring[(i + 1) % ring.size]
            a.longitude * b.latitude - b.longitude * a.latitude
        }) }
        val parents = rings.indices.map { child -> rings.indices.filter { parent ->
            areas[parent] > areas[child] && inRing(rings[child].first(), rings[parent])
        }.minByOrNull { areas[it] } }
        fun depth(index: Int): Int = parents[index]?.let { 1 + depth(it) } ?: 0
        rings.indices.filter { depth(it) % 2 == 0 }.map { outer ->
            ZonePolygon(rings[outer], rings.indices.filter { parents[it] == outer }.map { rings[it] })
        }
    }
}

private fun inRing(point: GeoPoint, ring: List<GeoPoint>): Boolean {
    var inside = false
    for (i in ring.indices) {
        val a = ring[i]; val b = ring[(i + 1) % ring.size]
        if ((a.latitude > point.latitude) != (b.latitude > point.latitude) &&
            point.longitude < (b.longitude - a.longitude) * (point.latitude - a.latitude) / (b.latitude - a.latitude) + a.longitude) inside = !inside
    }
    return inside
}
