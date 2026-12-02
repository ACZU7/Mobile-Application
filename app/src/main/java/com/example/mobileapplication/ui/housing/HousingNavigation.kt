package com.example.mobileapplication.ui.housing

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation

/** Route of the whole Housing section. The main navigation navigates here to open it. */
const val HOUSING_GRAPH_ROUTE = "housing"
const val REPAIR_CAMERA_ROUTE = "housing/camera"

/** The routes of the individual screens inside the Housing section. */
object HousingRoutes {
    /** The Housing home with its list of options (the first screen). */
    const val HOME = "housing/home"

    /** The repair form wizard. */
    const val FORM = "housing/form"

    /** The list of saved repair requests. */
    const val MY_REPAIRS = "housing/my-repairs"

    /** The sample rent account. */
    const val RENT_ACCOUNT = "housing/rent-account"

    /** The confirmation shown after a successful submit. */
    const val CONFIRMATION = "housing/confirmation"

    /** The progress screen for the selected request. */
    const val PROGRESS = "housing/progress"

    /** The progress screen for one request, chosen by its reference. Build it with [progressFor]. */
    const val PROGRESS_FOR_REFERENCE = "housing/progress/{$REFERENCE_ARG}"

    /** The route that opens the progress screen for [reference], for example from the Home dashboard. */
    fun progressFor(reference: String): String = "housing/progress/${Uri.encode(reference)}"
}

/** Name of the reference argument in [HousingRoutes.PROGRESS_FOR_REFERENCE]. */
private const val REFERENCE_ARG = "reference"

/**
 * Adds the Housing screens to the app's navigation as one nested graph, starting
 * at the Housing home ([HousingRoutes.HOME]).
 *
 * To plug it into the main app, call `housingGraph(navController)` inside the
 * main `NavHost { ... }` and navigate to [HOUSING_GRAPH_ROUTE].
 *
 * The repair screens share one [HousingViewModel] (see [housingViewModel]), so the
 * request saved on the form is still available on the confirmation and progress screens,
 * and "My repairs" can pass the tapped request to the progress screen.
 */
fun NavGraphBuilder.housingGraph(navController: NavHostController) {
    navigation(startDestination = HousingRoutes.HOME, route = HOUSING_GRAPH_ROUTE) {

        composable(HousingRoutes.HOME) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val requests by viewModel.requests.collectAsStateWithLifecycle()
            HousingHomeScreen(
                repairCount = requests?.size,
                onReportRepair = { navController.navigate(HousingRoutes.FORM) },
                onMyRepairs = { navController.navigate(HousingRoutes.MY_REPAIRS) },
                onRentAccount = { navController.navigate(HousingRoutes.RENT_ACCOUNT) }
            )
        }

        composable(HousingRoutes.RENT_ACCOUNT) {
            // The rent screen has its own ViewModel; it doesn't need the repair state.
            val viewModel: RentViewModel = viewModel(factory = RentViewModel.Factory)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            RentAccountScreen(
                state = state,
                onPayRent = viewModel::onPayRentClicked,
                onPaymentMessageShown = viewModel::onPaymentMessageShown,
                onReminderSwitchedOn = viewModel::onReminderSwitchedOn,
                onNotificationsAllowed = viewModel::onNotificationsAllowed,
                onNotificationsBlocked = viewModel::onNotificationsBlocked,
                onReminderSwitchedOff = viewModel::onReminderSwitchedOff,
                onReminderDialogDismissed = viewModel::onReminderDialogDismissed,
                onReportIssue = { navController.navigate(HousingRoutes.FORM) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(HousingRoutes.MY_REPAIRS) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val requests by viewModel.requests.collectAsStateWithLifecycle()
            MyRepairsScreen(
                requests = requests,
                onRequestClick = { request ->
                    viewModel.selectRequest(request)
                    navController.navigate(HousingRoutes.PROGRESS)
                },
                onReportRepair = {
                    navController.navigate(HousingRoutes.FORM) {
                        popUpTo(HousingRoutes.MY_REPAIRS) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(HousingRoutes.FORM) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val state by viewModel.formState.collectAsStateWithLifecycle()
            val context = androidx.compose.ui.platform.LocalContext.current
            // Only offer a back arrow on the first step if there is a screen to go back to.
            val canLeave = remember(entry) { navController.previousBackStackEntry != null }
            RepairFormScreen(
                state = state,
                onAddPhoto = { navController.navigate(REPAIR_CAMERA_ROUTE) },
                onRemovePhoto = {
                    state.imageUri?.let { com.example.mobileapplication.ui.streetissues.StreetPhotoStorage.delete(context, it) }
                    viewModel.onPhotoChanged(null)
                },
                onRoomSelected = viewModel::onRoomSelected,
                onIssueTypeSelected = viewModel::onIssueTypeSelected,
                onDescriptionChanged = viewModel::onDescriptionChanged,
                onAppointmentSelected = viewModel::onAppointmentSelected,
                onPreviousStep = { viewModel.onPreviousStep() },
                onExit = if (canLeave) ({ navController.popBackStack() }) else null,
                onNext = {
                    if (viewModel.onNext()) {
                        // Remove the form from the back stack so pressing Back on the
                        // confirmation screen cannot resubmit the same request.
                        navController.navigate(HousingRoutes.CONFIRMATION) {
                            popUpTo(HousingRoutes.FORM) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(REPAIR_CAMERA_ROUTE) { entry ->
            val vm = housingViewModel(navController, entry)
            com.example.mobileapplication.ui.streetissues.StreetCameraScreen(
                selectedCategory = null, onCategory = {},
                onPhoto = { vm.onPhotoChanged(it); navController.popBackStack() },
                onClose = { navController.popBackStack() }, showCategories = false
            )
        }

        composable(HousingRoutes.CONFIRMATION) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val request by viewModel.selectedRequest.collectAsStateWithLifecycle()
            val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
            RepairConfirmationScreen(
                request = request,
                saveStatus = saveStatus,
                onViewProgress = { navController.navigate(HousingRoutes.PROGRESS) },
                onDone = {
                    navController.navigate(HousingRoutes.FORM) {
                        popUpTo(HousingRoutes.CONFIRMATION) { inclusive = true }
                    }
                }
            )
        }

        composable(
            HousingRoutes.PROGRESS_FOR_REFERENCE,
            arguments = listOf(navArgument(REFERENCE_ARG) { type = NavType.StringType })
        ) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val reference = entry.arguments?.getString(REFERENCE_ARG).orEmpty()
            LaunchedEffect(reference) { viewModel.selectRequest(reference) }
            val selected by viewModel.selectedRequest.collectAsStateWithLifecycle()
            RepairProgressScreen(
                // Ignore a request selected earlier until the one asked for has loaded.
                request = selected?.takeIf { it.reference == reference },
                onBack = { navController.popBackStack() }
            )
        }

        composable(HousingRoutes.PROGRESS) { entry ->
            val viewModel = housingViewModel(navController, entry)
            val request by viewModel.selectedRequest.collectAsStateWithLifecycle()
            RepairProgressScreen(
                request = request,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Returns the [HousingViewModel] shared by every screen in the Housing graph.
 *
 * Normally `viewModel()` gives each screen its own ViewModel. Here we tie it to
 * the back-stack entry of the whole Housing graph instead, so all three screens
 * get the same instance, and it is cleared when the user leaves the Housing section.
 */
@Composable
private fun housingViewModel(
    navController: NavHostController,
    entry: NavBackStackEntry
): HousingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry(HOUSING_GRAPH_ROUTE) }
    return viewModel(viewModelStoreOwner = graphEntry, factory = HousingViewModel.Factory)
}
