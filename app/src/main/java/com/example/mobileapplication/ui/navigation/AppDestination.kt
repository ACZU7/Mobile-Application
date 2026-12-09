package com.example.mobileapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Signpost
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.cleanairzone.CLEAN_AIR_ZONE_GRAPH_ROUTE
import com.example.mobileapplication.ui.home.HOME_ROUTE
import com.example.mobileapplication.ui.profile.PROFILE_GRAPH_ROUTE

/**
 * The five resident (and guest) bottom navigation tabs, in the order of the mockups.
 * Admins get the admin section's tabs instead.
 *
 * @property route The tab's route (a nested graph for every tab except Home).
 * @property labelRes The tab label.
 * @property alsoSelectedFor Other top-level graphs that are shown inside this tab.
 * Clean Air Zone is its own graph: see [cleanAirZoneTab] for which tab it highlights.
 */
sealed class AppDestination(
    override val route: String,
    @StringRes override val labelRes: Int,
    override val icon: ImageVector,
    private val alsoSelectedFor: Set<String> = emptySet()
) : BottomTab {
    data object Home : AppDestination(HOME_ROUTE, R.string.nav_home, Icons.Default.Home)
    data object Parking : AppDestination("parking", R.string.nav_parking, Icons.Default.LocalParking)
    data object Streets : AppDestination("streets", R.string.nav_streets, Icons.Default.Signpost)
    data object Housing : AppDestination("housing", R.string.nav_housing, Icons.Default.Apartment)
    data object Profile : AppDestination(PROFILE_GRAPH_ROUTE, R.string.nav_profile, Icons.Default.Person)

    /** True when [destination] belongs to this tab, so its icon is highlighted. */
    override fun isSelected(destination: NavDestination?): Boolean =
        destination?.hierarchy?.any { it.route == route || it.route in alsoSelectedFor } == true

    companion object {
        val bottomNavigation get() = listOf(Home, Parking, Streets, Housing, Profile)
    }
}

/** True when [destination] is a Clean Air Zone screen. */
fun isCleanAirZone(destination: NavDestination?): Boolean =
    destination?.hierarchy?.any { it.route == CLEAN_AIR_ZONE_GRAPH_ROUTE } == true

/**
 * The tab highlighted on Clean Air Zone. It is under Parking on Home, so Parking; but when
 * it was opened from the Streets menu, Streets stays highlighted, as the user is still in that tab.
 */
fun cleanAirZoneTab(openedFromStreets: Boolean): AppDestination =
    if (openedFromStreets) AppDestination.Streets else AppDestination.Parking

/**
 * Whether [tab] is highlighted: on Clean Air Zone only the tab from [cleanAirZoneTab],
 * everywhere else the tab the screen belongs to.
 */
fun isTabHighlighted(tab: BottomTab, destination: NavDestination?, cazOpenedFromStreets: Boolean): Boolean =
    if (tab is AppDestination && isCleanAirZone(destination)) tab == cleanAirZoneTab(cazOpenedFromStreets)
    else tab.isSelected(destination)
