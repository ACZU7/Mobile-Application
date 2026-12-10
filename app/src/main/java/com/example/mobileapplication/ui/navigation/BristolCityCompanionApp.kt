package com.example.mobileapplication.ui.navigation

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.ui.admin.AdminDestination
import com.example.mobileapplication.ui.admin.AdminRoutes
import com.example.mobileapplication.ui.admin.adminGraph
import com.example.mobileapplication.ui.auth.LOGIN_ROUTE
import com.example.mobileapplication.ui.auth.SessionState
import com.example.mobileapplication.ui.auth.SessionViewModel
import com.example.mobileapplication.ui.auth.loginScreen
import com.example.mobileapplication.ui.cleanairzone.CLEAN_AIR_ZONE_GRAPH_ROUTE
import com.example.mobileapplication.ui.cleanairzone.cleanAirZoneGraph
import com.example.mobileapplication.ui.home.HOME_ROUTE
import com.example.mobileapplication.ui.home.HomeService
import com.example.mobileapplication.ui.home.homeScreen
import com.example.mobileapplication.ui.housing.HOUSING_GRAPH_ROUTE
import com.example.mobileapplication.ui.housing.HousingRoutes
import com.example.mobileapplication.ui.housing.housingGraph
import com.example.mobileapplication.ui.parking.ParkingRoutes
import com.example.mobileapplication.ui.parking.parkingGraph
import com.example.mobileapplication.ui.profile.profileGraph
import com.example.mobileapplication.ui.streetissues.STREET_CAMERA_ROUTE
import com.example.mobileapplication.ui.streetissues.StreetRoutes
import com.example.mobileapplication.ui.streetissues.streetIssuesGraph
import com.example.mobileapplication.ui.theme.extendedColors
import kotlinx.coroutines.launch

/**
 * The app shell: the tabs and the navigation host. The tabs are a bottom bar, or a side
 * NavigationRail on wide landscape windows ([AdaptiveLayout.usesNavigationRail]).
 *
 * There is no app-wide top bar. Every screen draws its own [com.example.mobileapplication.ui.shared.TopBar],
 * and Home has its own teal header, so the status bar area is teal on Home only.
 *
 * The app opens on Login when nobody is signed in. Guests and residents get the
 * resident tabs and start on Home; admins get the admin section's own tabs and
 * start on Reports. When the saved session changes (sign in, continue as guest,
 * sign out) the shell moves to the right place and clears the old back stack, so
 * Back never returns to Login after signing in, or into the app after signing out.
 *
 * @param openRentAccount True after the rent reminder notification was tapped, until it has been
 * handled. If nobody is signed in, Rent account opens once they are.
 * @param onRentAccountOpened Called once that request has been handled.
 */
@Composable
fun BristolCityCompanionApp(openRentAccount: Boolean = false, onRentAccountOpened: () -> Unit = {}) {
    val sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.Factory)
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()

    if (sessionState == SessionState.Loading) {
        // Wait for the saved session, so Login doesn't flash up for someone already signed in.
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination
    val isHome = currentDestination?.route == HOME_ROUTE
    val isLogin = currentDestination?.route == LOGIN_ROUTE
    val role = (sessionState as? SessionState.SignedIn)?.session?.role
    val startDestination = remember { RouteAccess.startRouteFor(role) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val adminsOnly = stringResource(R.string.admin_only_message)

    LaunchedEffect(sessionState, currentDestination, openRentAccount) {
        if (navController.enforceAccess(sessionState, currentDestination)) {
            // The shell's scope, so the message outlives this effect, which restarts after navigating.
            scope.launch { snackbarHostState.showSnackbar(adminsOnly) }
        }
        if (openRentAccount && currentDestination != null) {
            val area = RouteAccess.areaOf(currentDestination.hierarchy.map { it.route }.toList())
            when {
                role == Role.ADMIN -> onRentAccountOpened() // Admins have no rent account.
                role != null && area == AppArea.RESIDENT -> {
                    navController.openFromHome(HousingRoutes.RENT_ACCOUNT)
                    onRentAccountOpened()
                }
            }
        }
    }
    // A guest tapped "Sign in": Login opens on top, so Back returns to where they were.
    LaunchedEffect(sessionViewModel, navController) {
        sessionViewModel.loginRequests.collect { navController.navigate(LOGIN_ROUTE) { launchSingleTop = true } }
    }
    StatusBarIcons(onTealHeader = isHome)

    // Mockup 5: the camera (street issues and housing repairs) is full screen, so the tabs are hidden there.
    // They are hidden on Login too, because nothing behind it is open until someone signs in.
    val showNavigation = currentDestination != null && currentDestination.route !in fullScreenRoutes && !isLogin
    // Admins get the admin section's tabs; everyone else gets the resident tabs.
    val tabs: List<BottomTab> = if (role == Role.ADMIN) AdminDestination.entries else AppDestination.bottomNavigation
    // Clean Air Zone highlights Parking, unless it was opened from the Streets menu.
    val cazFromStreets = isCleanAirZone(currentDestination) && navController.isOnBackStack(AppDestination.Streets.route)
    val configuration = LocalConfiguration.current
    val useRail = AdaptiveLayout.usesNavigationRail(configuration.screenWidthDp, configuration.screenHeightDp)
    val compactLabels = AdaptiveLayout.usesCompactTabLabels(configuration.screenWidthDp, tabs.size)

    Scaffold(
        // Behind the status bar: teal on Home so its header reaches the top of the screen,
        // and the Login background on Login.
        containerColor = when {
            isHome -> MaterialTheme.extendedColors.homeHeader
            isLogin -> MaterialTheme.extendedColors.surfaceTint
            else -> MaterialTheme.colorScheme.background
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showNavigation && !useRail) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { destination ->
                    val label = stringResource(destination.labelRes)
                    NavigationBarItem(
                        // isSelected also matches nested graphs, so a tab stays selected on every screen inside it.
                        selected = isTabHighlighted(destination, currentDestination, cazFromStreets),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        onClick = { navController.onTabTapped(destination, isTabHighlighted(destination, currentDestination, cazFromStreets)) },
                        // The label below already names the tab, so the icon has no description of its own.
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { TabLabel(label, compact = compactLabels) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // With the rail there is no bottom bar to cover the gap above the system navigation bar,
        // so it is painted in the surface colour rather than showing the teal Home background.
        val layoutDirection = LocalLayoutDirection.current
        val contentPadding = if (showNavigation && useRail) PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection)
        ) else innerPadding
        Column(Modifier.fillMaxSize()) {
        Row(
            // consumeWindowInsets tells screens with their own Scaffold that the system bars
            // are already handled here, so they don't add the same space again.
            modifier = Modifier
                .weight(1f)
                .padding(contentPadding)
                .consumeWindowInsets(innerPadding)
                // With the rail, the space it doesn't fill (below its last tab) is the surface
                // colour, not the teal Home background behind the Scaffold.
                .then(if (showNavigation && useRail) Modifier.background(MaterialTheme.colorScheme.surface) else Modifier)
        ) {
            // Phones on their side and tablets: the tabs go down the side, so the screens keep their height.
            if (showNavigation && useRail) NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.verticalScroll(rememberScrollState()),
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                tabs.forEach { destination ->
                    NavigationRailItem(
                        selected = isTabHighlighted(destination, currentDestination, cazFromStreets),
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        onClick = { navController.onTabTapped(destination, isTabHighlighted(destination, currentDestination, cazFromStreets)) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { TabLabel(stringResource(destination.labelRes), compact = false) }
                    )
                }
            }
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .weight(1f)
                    // Every screen shrinks to fit above the keyboard, so its top bar and buttons stay visible.
                    .imePadding()
            ) {
                loginScreen(navController)
                homeScreen(
                    onServiceSelected = { navController.openService(it) },
                    onSignIn = sessionViewModel::onGuestSignIn,
                    onLatestRepairSelected = { request ->
                        navController.openInTab(
                            AppDestination.Housing,
                            tabStartRoute = HousingRoutes.HOME,
                            screenRoute = HousingRoutes.progressFor(request.reference)
                        )
                    },
                    onStreetReportSelected = { report ->
                        navController.openInTab(
                            AppDestination.Streets,
                            tabStartRoute = StreetRoutes.MENU,
                            screenRoute = StreetRoutes.statusFor(report.reference)
                        )
                    }
                )
                parkingGraph(navController)
                streetIssuesGraph(navController)
                housingGraph(navController)
                cleanAirZoneGraph(navController)
                profileGraph(
                    navController,
                    // On top of Profile, so Back returns there.
                    onRentReminder = { navController.navigate(HousingRoutes.RENT_ACCOUNT) { launchSingleTop = true } },
                    onPermitReminder = { navController.navigate(ParkingRoutes.PERMIT) { launchSingleTop = true } }
                )
                adminGraph(navController)
            }
        }
        if (contentPadding !== innerPadding) Spacer(
            Modifier
                .fillMaxWidth()
                .height(innerPadding.calculateBottomPadding())
                .background(MaterialTheme.colorScheme.surface)
        )
        }
    }
}

/**
 * A tab label. Five labels share the width of the phone, so they grow with
 * the system font only up to [MAX_TAB_FONT_SCALE].
 *
 * On narrow screens ([compact]) the label uses a smaller style and shrinks further
 * until it fits, so it is never cut off ("Parki…").
 */
@Composable
private fun TabLabel(text: String, compact: Boolean) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(MAX_TAB_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped) {
        if (!compact) {
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            return@CompositionLocalProvider
        }
        val start = MaterialTheme.typography.labelSmall
        var fontSize by remember(text) { mutableStateOf(start.fontSize) }
        var fits by remember(text) { mutableStateOf(false) }
        Text(
            text = text,
            style = start.copy(fontSize = fontSize),
            maxLines = 1,
            softWrap = false,
            onTextLayout = { layout ->
                if (layout.hasVisualOverflow && fontSize.value > MIN_TAB_LABEL_SP) {
                    fontSize = (fontSize.value * 0.9f).coerceAtLeast(MIN_TAB_LABEL_SP).sp
                } else {
                    fits = true
                }
            },
            // Not drawn until it fits, so a cut-off label never flashes up.
            modifier = Modifier.drawWithContent { if (fits) drawContent() }
        )
    }
}

/** The smallest a narrow-screen tab label shrinks to. */
private const val MIN_TAB_LABEL_SP = 8f

private const val MAX_TAB_FONT_SCALE = 1.2f

/**
 * Keeps the user in the part of the app their session allows ([RouteAccess]):
 *
 * - On Login once signed in: go to the role's first screen (Reports for admins,
 *   Home otherwise) and remove Login, so Back from there leaves the app. A guest who
 *   opened Login with "Sign in" stays on it until they sign in ([RouteAccess.leavesLogin]).
 * - Signed out anywhere else: go to Login and remove everything, including the
 *   tabs' saved back stacks, so the next person can't get back into the previous one's screens.
 * - In an area the role may not use (a resident in the admin section, or an
 *   admin in the resident tabs): go to the role's first screen instead.
 *
 * @return True when someone who isn't an admin was sent away from the admin
 * section, so the caller can say "Admins only".
 */
private fun NavHostController.enforceAccess(state: SessionState, destination: NavDestination?): Boolean {
    if (state == SessionState.Loading || destination == null) return false
    val role = (state as? SessionState.SignedIn)?.session?.role
    val area = RouteAccess.areaOf(destination.hierarchy.map { it.route }.toList())
    return when {
        area == AppArea.LOGIN && RouteAccess.leavesLogin(role, openedOnTop = previousBackStackEntry != null) -> {
            // Everything underneath goes too: a guest who opened Login and then signed in
            // must not be able to go Back into the guest's screens.
            navigate(RouteAccess.startRouteFor(role)) {
                popUpTo(graph.id) { inclusive = true }
                launchSingleTop = true
            }
            if (role != Role.GUEST) AppDestination.bottomNavigation.forEach { clearBackStack(it.route) }
            false
        }
        area == AppArea.LOGIN -> false
        area != AppArea.LOGIN && role == null -> {
            navigate(LOGIN_ROUTE) { popUpTo(graph.id) { inclusive = true } }
            // Only the resident tabs save back stacks (see switchToTab); the admin tabs don't.
            AppDestination.bottomNavigation.forEach { clearBackStack(it.route) }
            false
        }
        !RouteAccess.isAllowed(area, role) -> {
            navigate(RouteAccess.startRouteFor(role)) { popUpTo(graph.id) { inclusive = true } }
            area == AppArea.ADMIN
        }
        else -> false
    }
}

/**
 * Switches to [tab] like tapping it in the bottom bar. The first screen of the
 * section (Home, or Reports for admins) is always the bottom of the stack, so
 * Back from any tab returns there and then leaves the app.
 *
 * Each resident tab keeps its own back stack, saved when leaving and restored
 * when coming back. The admin tabs are single screens, so they don't save one;
 * that also means signing out has no admin back stacks to clear (the admin tab
 * routes sit inside the admin graph, where clearBackStack can't find them from Login).
 */
private fun NavHostController.switchToTab(tab: BottomTab) {
    val admin = tab is AdminDestination
    navigate(tab.route) {
        val saved = !admin && !openedStraightFromHome()
        popUpTo(if (admin) AdminRoutes.REPORTS else HOME_ROUTE) { saveState = saved }
        launchSingleTop = true
        restoreState = !admin
    }
}

/**
 * Handles a tap in the bottom bar. A tap on the tab that is already open goes back to
 * its first screen, the menu; any other tap switches to that tab.
 */
private fun NavHostController.onTabTapped(tab: BottomTab, highlighted: Boolean) {
    val menu = when (tab) {
        AppDestination.Parking -> ParkingRoutes.MENU
        AppDestination.Streets -> StreetRoutes.MENU
        AppDestination.Housing -> HousingRoutes.HOME
        else -> null
    }
    if (menu == null || !highlighted) return switchToTab(tab)
    if (!popBackStack(menu, inclusive = false)) {
        // Opened straight from Home or Profile, so the menu isn't underneath.
        navigate(tab.route) {
            popUpTo(HOME_ROUTE)
            launchSingleTop = true
        }
    }
}

/**
 * Opens [screenRoute] inside [tab], on top of the tab's first screen
 * ([tabStartRoute]), so Back returns to that tab's first screen and then Home.
 */
private fun NavHostController.openInTab(tab: AppDestination, tabStartRoute: String, screenRoute: String) {
    switchToTab(tab)
    navigate(screenRoute) {
        popUpTo(tabStartRoute)
        launchSingleTop = true
    }
}

/**
 * Opens [screenRoute] straight on top of Home, without the tab's first screen
 * underneath, so Back returns to Home. Whatever was open in a tab is kept for later.
 */
private fun NavHostController.openFromHome(screenRoute: String) {
    val saved = !openedStraightFromHome()
    navigate(screenRoute) {
        popUpTo(HOME_ROUTE) { saveState = saved }
        launchSingleTop = true
    }
}

/**
 * True when the open screen came from [openFromHome], or from a reminder on Profile,
 * so its tab's first screen isn't underneath. Such a stack must not be
 * saved as its tab's back stack: tapping the tab would keep reopening that one
 * screen and the tab's first screen could never be reached.
 */
private fun NavHostController.openedStraightFromHome(): Boolean =
    (isOnBackStack(HOUSING_GRAPH_ROUTE) && !isOnBackStack(HousingRoutes.HOME)) ||
        (isOnBackStack(CLEAN_AIR_ZONE_GRAPH_ROUTE) && !isOnBackStack(AppDestination.Streets.route)) ||
        (isOnBackStack(AppDestination.Parking.route) && !isOnBackStack(ParkingRoutes.MENU))

private fun NavHostController.isOnBackStack(route: String): Boolean = findBackStackEntry(route) != null

/** Full-screen camera routes, where the bottom bar is hidden. */
private val fullScreenRoutes = setOf(STREET_CAMERA_ROUTE, HousingRoutes.CAMERA)

/** Where each Home tile leads. */
private fun NavHostController.openService(service: HomeService) {
    when (service) {
        HomeService.FIND_PARKING -> openInTab(AppDestination.Parking, ParkingRoutes.MENU, ParkingRoutes.LIST)
        HomeService.PERMIT_ZONES -> openInTab(AppDestination.Parking, ParkingRoutes.MENU, ParkingRoutes.PERMIT)
        // Parking is highlighted on Clean Air Zone (see cleanAirZoneTab); Back still returns to Home.
        HomeService.CLEAN_AIR_ZONE -> openFromHome(CLEAN_AIR_ZONE_GRAPH_ROUTE)
        HomeService.REPORT_ISSUE -> openInTab(AppDestination.Streets, StreetRoutes.MENU, StreetRoutes.FORM)
        HomeService.REPORT_REPAIR -> openInTab(AppDestination.Housing, HousingRoutes.HOME, HousingRoutes.FORM)
        HomeService.RENT_ACCOUNT -> openFromHome(HousingRoutes.RENT_ACCOUNT)
    }
}

/**
 * Status bar icons must contrast with what is behind them: the teal Home header,
 * or the plain surface everywhere else.
 */
@Composable
private fun StatusBarIcons(onTealHeader: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val darkTheme = isSystemInDarkTheme()
    val headerIsLight = MaterialTheme.extendedColors.homeHeader.luminance() > 0.5f
    LaunchedEffect(onTealHeader, darkTheme, headerIsLight) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        // "Light status bar" means dark icons, for a light background.
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
            if (onTealHeader) headerIsLight else !darkTheme
    }
}
