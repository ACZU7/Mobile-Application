package com.example.mobileapplication.ui.streetissues

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewModelScope
import com.example.mobileapplication.R
import com.example.mobileapplication.data.repository.StreetReportRepository
import com.example.mobileapplication.ui.auth.canSeePersonalData
import com.example.mobileapplication.ui.auth.sharedSessionViewModel
import com.example.mobileapplication.ui.cleanairzone.CLEAN_AIR_ZONE_GRAPH_ROUTE
import com.example.mobileapplication.ui.navigation.rememberGraphEntry
import com.example.mobileapplication.ui.shared.MenuItem
import com.example.mobileapplication.ui.shared.MenuScreen
import com.example.mobileapplication.ui.shared.SignInRequiredScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

const val STREET_GRAPH_ROUTE = "streets"

object StreetRoutes {
    /** The Streets tab's first screen. */
    const val MENU = "streets/menu"
    const val FORM = "streets/form"
    const val CONFIRMATION = "streets/confirmation"
    const val REPORTS = "streets/reports"
    const val STATUS = "streets/status/{reference}"
    fun statusFor(reference: String) = "streets/status/$reference"
}
/** Full-screen camera; the app hides the bottom bar on this route. */
const val STREET_CAMERA_ROUTE = "streets/camera"

fun NavGraphBuilder.streetIssuesGraph(navController: NavHostController) {
    navigation(startDestination = StreetRoutes.MENU, route = STREET_GRAPH_ROUTE) {
        composable(StreetRoutes.MENU) {
            val signedIn = canSeePersonalData(sharedSessionViewModel())
            MenuScreen(
                title = stringResource(R.string.nav_streets),
                intro = stringResource(R.string.menu_intro),
                items = listOf(
                    MenuItem(Icons.Filled.Warning, stringResource(R.string.street_title), stringResource(R.string.street_menu_report)) {
                        navController.navigate(StreetRoutes.FORM) { launchSingleTop = true }
                    },
                    MenuItem(Icons.AutoMirrored.Filled.ListAlt, stringResource(R.string.street_reports),
                        stringResource(if (signedIn) R.string.street_menu_reports else R.string.guest_my_reports)) {
                        navController.navigate(StreetRoutes.REPORTS) { launchSingleTop = true }
                    },
                    MenuItem(Icons.Filled.Eco, stringResource(R.string.caz_title), stringResource(R.string.street_menu_caz)) {
                        navController.navigate(CLEAN_AIR_ZONE_GRAPH_ROUTE) { launchSingleTop = true }
                    }
                )
            )
        }
        composable(StreetRoutes.FORM) { entry ->
            val vm = streetViewModel(navController, entry)
            val form by vm.formState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val saving by vm.saving.collectAsStateWithLifecycle()
            StreetFormScreen(form, vm::category, vm::description,
                // Not the screen's own scope: the pin must still move if the user leaves before the address is found.
                onLocation = { vm.viewModelScope.launch { vm.address(it) } },
                onAddPhoto = { navController.navigate(STREET_CAMERA_ROUTE) { launchSingleTop = true } },
                onRemovePhoto = { vm.removePhoto(it); StreetPhotoStorage.delete(context, it) },
                onSubmit = { scope.launch(Dispatchers.Main.immediate) {
                    if (vm.submit()) navController.navigate(StreetRoutes.CONFIRMATION) {
                        popUpTo(StreetRoutes.FORM) { inclusive = true }
                    }
                } },
                onBack = { navController.popBackStack() },
                onDiscard = {
                    form.photos.forEach { StreetPhotoStorage.delete(context, it) }
                    vm.discard()
                    navController.popBackStack()
                }, guest = !canSeePersonalData(sharedSessionViewModel()), saving = saving, onMovePin = vm::movePin)
        }
        composable(STREET_CAMERA_ROUTE) { entry ->
            val vm = streetViewModel(navController, entry)
            val form by vm.formState.collectAsStateWithLifecycle()
            StreetCameraScreen(form.category, vm::category,
                onPhoto = { vm.addPhoto(it); navController.popBackStack() },
                onClose = { navController.popBackStack() })
        }
        composable(StreetRoutes.CONFIRMATION) { entry ->
            val vm = streetViewModel(navController, entry)
            val report by vm.selectedReport.collectAsStateWithLifecycle()
            StreetConfirmationScreen(report,
                onStatus = { report?.let { navController.navigate(StreetRoutes.statusFor(it.reference)) { popUpTo(StreetRoutes.CONFIRMATION) { inclusive = true } } } },
                onAnother = {
                    navController.navigate(StreetRoutes.FORM) { popUpTo(StreetRoutes.CONFIRMATION) { inclusive = true } }
                }, onBack = { navController.popBackStack() })
        }
        composable(StreetRoutes.REPORTS) { entry ->
            val session = sharedSessionViewModel()
            if (!canSeePersonalData(session)) {
                SignInRequiredScreen(stringResource(R.string.street_reports), session::onGuestSignIn,
                    onBack = { navController.popBackStack() }, message = stringResource(R.string.guest_my_reports))
                return@composable
            }
            val vm = streetViewModel(navController, entry)
            val reports by vm.reports.collectAsStateWithLifecycle()
            val filter by vm.filter.collectAsStateWithLifecycle()
            StreetReportsScreen(reports, filter, vm::filter,
                onReport = { navController.navigate(StreetRoutes.statusFor(it)) }, onBack = { navController.popBackStack() })
        }
        composable(StreetRoutes.STATUS, arguments = listOf(navArgument("reference") { type = NavType.StringType })) { entry ->
            val vm = streetViewModel(navController, entry)
            val reports by vm.reports.collectAsStateWithLifecycle()
            val submitted by vm.selectedReport.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val current by com.example.mobileapplication.data.repository.AuthRepository.getInstance(context).session
                .collectAsStateWithLifecycle(initialValue = null)
            val reference = entry.arguments?.getString("reference")
            val report = reports.find { it.reference == reference } ?: submitted?.takeIf {
                current?.role == com.example.mobileapplication.data.model.Role.GUEST &&
                    it.ownerEmail == null && it.reference == reference
            }
            StreetStatusScreen(report, onReports = {
                navController.navigate(StreetRoutes.REPORTS) { popUpTo(StreetRoutes.MENU); launchSingleTop = true }
            }, onBack = { navController.popBackStack() },
                showReportsAction = navController.previousBackStackEntry?.destination?.route != StreetRoutes.REPORTS)
        }
    }
}

@Composable
private fun streetViewModel(navController: NavHostController, entry: NavBackStackEntry): StreetIssuesViewModel {
    val graph = rememberGraphEntry(navController, entry, STREET_GRAPH_ROUTE)
    val context = LocalContext.current.applicationContext
    val vm: StreetIssuesViewModel = viewModel(viewModelStoreOwner = graph, factory = viewModelFactory {
        initializer { StreetIssuesViewModel(StreetReportRepository.getInstance(context),
            session = com.example.mobileapplication.data.repository.AuthRepository.getInstance(context).session,
            addressFinder = BristolAddressFinder(context)) }
    })
    val failed by vm.storageError.collectAsStateWithLifecycle()
    if (failed) AlertDialog(onDismissRequest = vm::dismissStorageError,
        title = { Text(stringResource(R.string.street_storage_error_title)) },
        text = { Text(stringResource(R.string.street_storage_error)) },
        confirmButton = { TextButton(onClick = vm::dismissStorageError) { Text(stringResource(R.string.street_cancel)) } })
    return vm
}
