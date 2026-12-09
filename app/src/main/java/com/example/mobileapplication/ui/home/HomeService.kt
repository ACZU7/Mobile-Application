package com.example.mobileapplication.ui.home

import androidx.annotation.StringRes
import com.example.mobileapplication.R

/** The headings the Home tiles are grouped under: the tab each tile opens in. */
enum class HomeGroup(@StringRes val labelRes: Int) {
    PARKING(R.string.nav_parking),
    STREETS(R.string.nav_streets),
    HOUSING(R.string.nav_housing)
}

/**
 * The six service tiles on the Home dashboard: three under Parking (including the
 * Clean Air Zone), one under Streets and two under Housing.
 *
 * @property group The heading the tile is under.
 * @property labelRes The tile label: the same name as the screen it opens.
 * @property keywordsRes Extra words the search also matches, for example
 * "pothole" for Report a street issue. Kept in `strings.xml` so they can be translated.
 */
enum class HomeService(val group: HomeGroup, @StringRes val labelRes: Int, @StringRes val keywordsRes: Int) {
    FIND_PARKING(HomeGroup.PARKING, R.string.home_service_find_parking, R.string.home_service_find_parking_keywords),
    PERMIT_ZONES(HomeGroup.PARKING, R.string.home_service_permit_zones, R.string.home_service_permit_zones_keywords),
    // With parking, as it is about driving in the city.
    CLEAN_AIR_ZONE(HomeGroup.PARKING, R.string.home_service_clean_air_zone, R.string.home_service_clean_air_zone_keywords),
    REPORT_ISSUE(HomeGroup.STREETS, R.string.home_service_report_issue, R.string.home_service_report_issue_keywords),
    REPORT_REPAIR(HomeGroup.HOUSING, R.string.home_service_report_repair, R.string.home_service_report_repair_keywords),
    RENT_ACCOUNT(HomeGroup.HOUSING, R.string.home_service_rent_account, R.string.home_service_rent_account_keywords)
}

/** Which greeting the Home header shows, from the time of day. */
enum class TimeOfDay {
    MORNING,
    AFTERNOON,
    EVENING;

    companion object {
        /** Morning from 5am, afternoon from 12pm, evening from 6pm (and through the night). */
        fun fromHour(hour: Int): TimeOfDay = when (hour) {
            in 5..11 -> MORNING
            in 12..17 -> AFTERNOON
            else -> EVENING
        }
    }
}

/** The search on the Home dashboard. Plain Kotlin, so it can be unit tested. */
object HomeSearch {

    /**
     * True when every word of [query] appears somewhere in [searchableText],
     * ignoring case. An empty query matches everything.
     */
    fun matches(query: String, searchableText: String): Boolean {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val text = searchableText.lowercase()
        return words.all { it in text }
    }
}
