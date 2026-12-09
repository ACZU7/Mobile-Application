package com.example.mobileapplication.ui.streetissues

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material3.*
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R
import com.example.mobileapplication.data.repository.StreetReportRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

const val STREET_GRAPH_ROUTE = "streets"
private const val FORM = "streets/form"
private const val CONFIRMATION = "streets/confirmation"
private const val REPORTS = "streets/reports"
private const val STATUS = "streets/status/{reference}"
/** Full-screen camera; the app hides the bottom bar on this route. */
const val STREET_CAMERA_ROUTE = "streets/camera"

fun NavGraphBuilder.streetIssuesGraph(navController: NavHostController) {
    navigation(startDestination = FORM, route = STREET_GRAPH_ROUTE) {
        composable(FORM) { entry ->
            val vm = streetViewModel(navController, entry)
            val form by vm.formState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val saving by vm.saving.collectAsStateWithLifecycle()
            StreetFormScreen(form, vm::category, vm::description, vm::location,
                onAddPhoto = { navController.navigate(STREET_CAMERA_ROUTE) { launchSingleTop = true } },
                onRemovePhoto = { vm.removePhoto(it); StreetPhotoStorage.delete(context, it) },
                onSubmit = { scope.launch(Dispatchers.Main.immediate) {
                    if (vm.submit()) navController.navigate(CONFIRMATION) { popUpTo(FORM) }
                } },
                onReports = { navController.navigate(REPORTS) }, onBack = { navController.popBackStack() }, saving = saving, onCoordinates = vm::coordinates, onFindAddress = vm::findAddress)
        }
        composable(STREET_CAMERA_ROUTE) { entry ->
            val vm = streetViewModel(navController, entry)
            val form by vm.formState.collectAsStateWithLifecycle()
            StreetCameraScreen(form.category, vm::category,
                onPhoto = { vm.addPhoto(it); navController.popBackStack() },
                onClose = { navController.popBackStack() })
        }
        composable(CONFIRMATION) { entry ->
            val vm = streetViewModel(navController, entry)
            val report by vm.selectedReport.collectAsStateWithLifecycle()
            StreetConfirmationScreen(report,
                onStatus = { report?.let { navController.navigate("streets/status/${it.reference}") } },
                onAnother = { navController.popBackStack(FORM, false) }, onBack = { navController.popBackStack() })
        }
        composable(REPORTS) { entry ->
            val vm = streetViewModel(navController, entry)
            val reports by vm.reports.collectAsStateWithLifecycle()
            val filter by vm.filter.collectAsStateWithLifecycle()
            StreetReportsScreen(reports, filter, vm::filter,
                onReport = { navController.navigate("streets/status/$it") }, onBack = { navController.popBackStack() })
        }
        composable(STATUS, arguments = listOf(navArgument("reference") { type = NavType.StringType })) { entry ->
            val vm = streetViewModel(navController, entry)
            val reports by vm.reports.collectAsStateWithLifecycle()
            val report = reports.find { it.reference == entry.arguments?.getString("reference") }
            StreetStatusScreen(report, onReports = {
                navController.navigate(REPORTS) { popUpTo(FORM); launchSingleTop = true }
            }, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun streetViewModel(navController: NavHostController, entry: NavBackStackEntry): StreetIssuesViewModel {
    val graph = remember(entry) { navController.getBackStackEntry(STREET_GRAPH_ROUTE) }
    val context = LocalContext.current.applicationContext
    val vm: StreetIssuesViewModel = viewModel(viewModelStoreOwner = graph, factory = viewModelFactory {
        initializer { StreetIssuesViewModel(StreetReportRepository.getInstance(context)) { query ->
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                check(android.location.Geocoder.isPresent())
                @Suppress("DEPRECATION")
                val matches = android.location.Geocoder(context, java.util.Locale.UK)
                    .getFromLocationName(query, 5, 51.38, -2.75, 51.55, -2.45).orEmpty()
                matches.firstOrNull { it.hasLatitude() && it.hasLongitude() && it.latitude in 51.38..51.55 && it.longitude in -2.75..-2.45 }
            }
        } }
    })
    val failed by vm.storageError.collectAsStateWithLifecycle()
    if (failed) AlertDialog(onDismissRequest = vm::dismissStorageError,
        title = { Text(stringResource(R.string.street_storage_error_title)) },
        text = { Text(stringResource(R.string.street_storage_error)) },
        confirmButton = { TextButton(onClick = vm::dismissStorageError) { Text(stringResource(R.string.street_cancel)) } })
    return vm
}
