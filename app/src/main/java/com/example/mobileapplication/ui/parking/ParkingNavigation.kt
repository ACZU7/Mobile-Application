package com.example.mobileapplication.ui.parking

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import com.example.mobileapplication.data.repository.DataStoreProfileRepository
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.runtime.Composable

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelStoreOwner
import com.example.mobileapplication.ui.navigation.rememberGraphEntry
import com.example.mobileapplication.R
import com.example.mobileapplication.data.repository.DataStorePermitStore
import com.example.mobileapplication.data.repository.ParkingRepository
import com.example.mobileapplication.ui.auth.canSeePersonalData
import com.example.mobileapplication.ui.auth.sharedSessionViewModel
import com.example.mobileapplication.ui.parking.permit.PermitFormScreen
import com.example.mobileapplication.ui.parking.permit.PermitViewModel
import com.example.mobileapplication.ui.parking.permit.PermitZoneScreen
import com.example.mobileapplication.ui.parking.permit.WorkManagerPermitReminderScheduler
import com.example.mobileapplication.ui.parking.permit.openNotificationSettings
import com.example.mobileapplication.ui.parking.permit.rememberNotificationPermissionRequest
import com.example.mobileapplication.ui.shared.MenuItem
import com.example.mobileapplication.ui.shared.MenuScreen

const val PARKING_GRAPH_ROUTE = "parking"

object ParkingRoutes {
    /** The Parking tab's first screen. */
    const val MENU = "parking/menu"
    const val LIST = "parking/list"
    const val DETAILS = "parking/details"
    const val PERMIT = "parking/permit"
    /** "Add my permit", always opened from [PERMIT]. */
    const val PERMIT_FORM = "parking/permit/form"
}

/** Graph-scoped state keeps the selected location and filters across the finder and details screens. */
fun NavGraphBuilder.parkingGraph(navController: NavHostController) {
    navigation(startDestination = ParkingRoutes.MENU, route = PARKING_GRAPH_ROUTE) {
        composable(ParkingRoutes.MENU) {
            MenuScreen(
                title = stringResource(R.string.nav_parking),
                intro = stringResource(R.string.menu_intro),
                items = listOf(
                    MenuItem(
                        Icons.Filled.DirectionsCar, stringResource(R.string.parking_title),
                        stringResource(R.string.parking_menu_find)
                    ) { navController.navigate(ParkingRoutes.LIST) { launchSingleTop = true } },
                    MenuItem(
                        Icons.Filled.LocalParking, stringResource(R.string.permit_entry),
                        stringResource(R.string.parking_menu_permit)
                    ) { navController.navigate(ParkingRoutes.PERMIT) { launchSingleTop = true } }
                )
            )
        }
        composable(ParkingRoutes.LIST) { entry ->
            val graphEntry = rememberGraphEntry(navController, entry, PARKING_GRAPH_ROUTE)
            val appContext = LocalContext.current.applicationContext
            val viewModel: ParkingViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = viewModelFactory {
                initializer {
                    ParkingViewModel(ParkingRepository.getLiveInstance(appContext),
                        savedPostcode = com.example.mobileapplication.data.repository.residentProfile(appContext).map { it.postcode }) { park ->
                        listOf(appContext.getString(park.nameRes), appContext.getString(park.addressRes),
                            appContext.getString(park.area.labelRes), appContext.getString(park.typeLabelRes)).joinToString(" ")
                    }
                }
            })
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val requestLocation = rememberLocationRequest(
                onLocating = viewModel::onLocating,
                onLocation = viewModel::onLocationReceived,
                onUnavailable = viewModel::onLocationUnavailable,
                onDenied = viewModel::onLocationDenied
            )
            ParkingListScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSearchChanged = viewModel::onSearchChanged,
                onRefresh = viewModel::refresh,

                onAreaSelected = viewModel::onAreaSelected,
                onClearFilters = viewModel::clearFilters,
                onFinderFilterSelected = viewModel::onFinderFilterSelected,
                onMapPinSelected = { id ->
                    viewModel.highlightCarPark(id)
                    viewModel.selectCarPark(id)
                    navController.navigate(ParkingRoutes.DETAILS) { launchSingleTop = true }
                },
                onFiltersVisibleChanged = viewModel::setFiltersVisible,
                onFindLocation = requestLocation,
                onDismissLocationMessage = viewModel::dismissLocationMessage,
                onOpenPermitZones = { navController.navigate(ParkingRoutes.PERMIT) { launchSingleTop = true } },
                onCarParkSelected = {
                    viewModel.selectCarPark(it)
                    navController.navigate(ParkingRoutes.DETAILS) { launchSingleTop = true }
                }
            )
        }
        composable(ParkingRoutes.DETAILS) { entry ->
            val graphEntry = rememberGraphEntry(navController, entry, PARKING_GRAPH_ROUTE)
            val appContext = LocalContext.current.applicationContext
            val viewModel: ParkingViewModel = viewModel(viewModelStoreOwner = graphEntry, factory = viewModelFactory {
                initializer {
                    ParkingViewModel(ParkingRepository.getLiveInstance(appContext),
                        savedPostcode = com.example.mobileapplication.data.repository.residentProfile(appContext).map { it.postcode }) { park ->
                        listOf(appContext.getString(park.nameRes), appContext.getString(park.addressRes),
                            appContext.getString(park.area.labelRes), appContext.getString(park.typeLabelRes)).joinToString(" ")
                    }
                }
            })
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val directionsLauncher = remember(context) { MapsDirectionsLauncher(context) }
            val carParkName = state.selectedCarPark?.let { it.realName ?: stringResource(it.nameRes) }.orEmpty()
            ParkingDetailsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onDirections = viewModel::requestDirections,
                onConfirmDirections = {
                    val carPark = state.selectedCarPark
                    viewModel.onDirectionsLaunched(
                        carPark != null && directionsLauncher.open(carPark.latitude, carPark.longitude, carParkName)
                    )
                },
                onDismissDirections = viewModel::dismissDirections,
                onDismissDirectionsUnavailable = viewModel::dismissDirectionsUnavailable
            )
        }
        composable(ParkingRoutes.PERMIT) { entry ->
            val context = LocalContext.current
            val viewModel = permitViewModel(entry)
            val session = sharedSessionViewModel()

            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val enableReminder = rememberNotificationPermissionRequest(
                onAllowed = viewModel::enableReminder,
                onBlocked = viewModel::onNotificationsBlocked
            )
            val locatePermit = rememberLocationRequest(viewModel::locating, viewModel::located,
                viewModel::locationUnavailable, viewModel::locationUnavailable)
            PermitZoneScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onReminderChanged = { on -> if (on) enableReminder() else viewModel.disableReminder() },
                onZoneSelected = viewModel::showZoneInfo,
                onPermitSelected = viewModel::showPermitDetails,
                onDismissDialog = viewModel::dismissDialog,
                onPermitSavedShown = viewModel::dismissPermitSaved,
                onOpenNotificationSettings = { openNotificationSettings(context) },
                onRefreshZones = viewModel::refreshZones,
                onLocate = locatePermit,
                onSelectZone = viewModel::selectZone,
                onOpenZone = {
                    val uri = state.selectedZone?.officialUrl ?: "https://www.bristol.gov.uk/residents/parking/residents-parking-schemes-rps/residents-parking-scheme-areas"
                    try { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri))) }
                    catch (_: android.content.ActivityNotFoundException) { android.widget.Toast.makeText(context, uri, android.widget.Toast.LENGTH_LONG).show() }
                },
                onEditPermit = { navController.navigate(ParkingRoutes.PERMIT_FORM) { launchSingleTop = true } },
                showPermit = canSeePersonalData(session),
                onSignIn = session::onGuestSignIn

            )
        }
        composable(ParkingRoutes.PERMIT_FORM) { entry ->
            val permitEntry = rememberGraphEntry(navController, entry, ParkingRoutes.PERMIT)
            val viewModel = permitViewModel(permitEntry)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            // Wait for the saved permit, so the form starts with its values.
            if (!state.isLoading) {
                // The permit when the form opened: saving must not change the form's title on the way out.
                val permit = remember { state.permit }
                PermitFormScreen(
                    permit = permit,
                    onSave = {
                        viewModel.savePermit(it) {
                            navController.popBackStack(ParkingRoutes.PERMIT, inclusive = false)
                        }
                    },
                    savedVehicle = state.savedVehicle.orEmpty(),
                    zones = state.zones,
                    requireCouncilZones = state.liveZones,
                    saving = state.savingPermit,
                    saveFailed = state.permitSaveFailed,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

/** The permit screen's ViewModel, which the "Add my permit" form shares. */
@Composable
private fun permitViewModel(owner: ViewModelStoreOwner): PermitViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel(viewModelStoreOwner = owner, factory = viewModelFactory {
        initializer { PermitViewModel(
            com.example.mobileapplication.data.repository.ProfileLinkedPermitStore(
                DataStorePermitStore(context), DataStoreProfileRepository(context),
                com.example.mobileapplication.data.repository.residentProfile(context),
                canSave = { com.example.mobileapplication.data.repository.AuthRepository.getInstance(context).session.first()?.role == com.example.mobileapplication.data.model.Role.RESIDENT }
            ), WorkManagerPermitReminderScheduler(context),
            loadZones = com.example.mobileapplication.data.remote.CouncilPermitZoneApi(context)::load,
            savedPostcode = com.example.mobileapplication.data.repository.residentProfile(context).map { it.postcode },
            savedVehicle = com.example.mobileapplication.data.repository.residentProfile(context).map { it.vehicleRegistration },
            maySchedule = { com.example.mobileapplication.data.repository.AuthRepository.getInstance(context).session.first()?.role == com.example.mobileapplication.data.model.Role.RESIDENT }) }
    })
}
