package com.example.mobileapplication.ui.admin

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.mobileapplication.R
import com.example.mobileapplication.data.repository.ParkingRepository
import com.example.mobileapplication.data.repository.StreetReportRepository
import com.example.mobileapplication.ui.dashboard.AnalyticsScreen
import com.example.mobileapplication.ui.dashboard.DashboardViewModel
import com.example.mobileapplication.ui.dashboard.ParkingAdminScreen
import com.example.mobileapplication.ui.dashboard.ReportsScreen
import com.example.mobileapplication.ui.dashboard.StaffFilters
import com.example.mobileapplication.ui.navigation.ADMIN_GRAPH_ROUTE
import com.example.mobileapplication.ui.navigation.BottomTab

/** The routes of the admin section's screens. */
object AdminRoutes {
    /** Street reports (the first screen admins see). */
    const val REPORTS = "admin/reports"

    /** Housing repair requests. */
    const val REPAIRS = "admin/repairs"

    /** One repair request, opened from Repairs. */
    const val REPAIR = "admin/repairs/{reference}"

    /** The route of the request with [reference]. */
    fun repair(reference: String) = "admin/repairs/$reference"

    /** Sample car park editing. */
    const val PARKING = "admin/parking"

    /** Report and repair counts. */
    const val ANALYTICS = "admin/analytics"

    /** Who is signed in, and Sign out. */
    const val ACCOUNT = "admin/account"
}

/**
 * The admin section's bottom tabs: Reports, Repairs, Parking, Analytics, Account.
 * Admins see these instead of the resident tabs.
 */
enum class AdminDestination(
    override val route: String,
    @StringRes override val labelRes: Int,
    override val icon: ImageVector
) : BottomTab {
    REPORTS(AdminRoutes.REPORTS, R.string.staff_reports, Icons.Default.ReportProblem),
    REPAIRS(AdminRoutes.REPAIRS, R.string.admin_repairs_tab, Icons.Default.Build),
    PARKING(AdminRoutes.PARKING, R.string.staff_parking, Icons.Default.LocalParking),
    ANALYTICS(AdminRoutes.ANALYTICS, R.string.staff_analytics, Icons.Default.BarChart),
    ACCOUNT(AdminRoutes.ACCOUNT, R.string.admin_account_tab, Icons.Default.AccountCircle);

    /** Also selected on screens opened from the tab, such as one repair request. */
    override fun isSelected(destination: NavDestination?): Boolean =
        destination?.hierarchy?.any { it.route == route || it.route?.startsWith("$route/") == true } == true
}

/**
 * Holds the street report filters for the whole admin section, so the Reports
 * and Analytics tabs share them, as the views of the original staff screen did.
 */
class StaffFiltersHolder : ViewModel() {
    val filters = StaffFilters()
}

/**
 * Adds the admin section: one nested graph whose screens share Omar's
 * [DashboardViewModel], the [RepairAdminViewModel] and the street report filters.
 * Only admins may be here; the app shell checks that with RouteAccess.
 */
fun NavGraphBuilder.adminGraph(navController: NavHostController) {
    navigation(startDestination = AdminRoutes.REPORTS, route = ADMIN_GRAPH_ROUTE) {
        composable(AdminRoutes.REPORTS) { entry ->
            ReportsScreen(dashboardViewModel(navController, entry), filtersHolder(navController, entry).filters)
        }
        composable(AdminRoutes.REPAIRS) { entry ->
            val viewModel = repairAdminViewModel(navController, entry)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            RepairAdminScreen(
                state = state,
                onStatusFilterChanged = viewModel::onStatusFilterChanged,
                onRoomFilterChanged = viewModel::onRoomFilterChanged,
                onRetry = viewModel::onRetry,
                onRepairSelected = { request ->
                    viewModel.onRequestOpened()
                    navController.navigate(AdminRoutes.repair(request.reference)) { launchSingleTop = true }
                }
            )
        }
        composable(AdminRoutes.REPAIR) { entry ->
            val viewModel = repairAdminViewModel(navController, entry)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val reference = entry.arguments?.getString("reference").orEmpty()
            RepairAdminDetailScreen(
                reference = reference,
                state = state,
                onRetry = viewModel::onRetry,
                onUpdateStatus = { viewModel.updateStatus(reference, it) },
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable(AdminRoutes.PARKING) { entry ->
            ParkingAdminScreen(dashboardViewModel(navController, entry))
        }
        composable(AdminRoutes.ANALYTICS) { entry ->
            val repairs by repairAdminViewModel(navController, entry).uiState.collectAsStateWithLifecycle()
            AnalyticsScreen(
                vm = dashboardViewModel(navController, entry),
                filters = filtersHolder(navController, entry).filters,
                repairCounts = repairs.counts.takeUnless { repairs.isLoading || repairs.loadFailed }
            )
        }
        composable(AdminRoutes.ACCOUNT) {
            val viewModel: AdminAccountViewModel = viewModel(factory = AdminAccountViewModel.Factory)
            val session by viewModel.session.collectAsStateWithLifecycle()
            AdminAccountScreen(session = session, onSignOut = viewModel::signOut)
        }
    }
}

/** The back-stack entry of the whole admin graph, which owns the shared ViewModels. */
@Composable
private fun adminGraphEntry(navController: NavHostController, entry: NavBackStackEntry): NavBackStackEntry =
    remember(entry) { navController.getBackStackEntry(ADMIN_GRAPH_ROUTE) }

/** Omar's [DashboardViewModel], created the same way as on the original staff route, shared by the admin tabs. */
@Composable
private fun dashboardViewModel(navController: NavHostController, entry: NavBackStackEntry): DashboardViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel(viewModelStoreOwner = adminGraphEntry(navController, entry), factory = viewModelFactory {
        initializer { DashboardViewModel(StreetReportRepository.getInstance(context), ParkingRepository.getInstance(context)) }
    })
}

@Composable
private fun repairAdminViewModel(navController: NavHostController, entry: NavBackStackEntry): RepairAdminViewModel =
    viewModel(viewModelStoreOwner = adminGraphEntry(navController, entry), factory = RepairAdminViewModel.Factory)

@Composable
private fun filtersHolder(navController: NavHostController, entry: NavBackStackEntry): StaffFiltersHolder =
    viewModel(viewModelStoreOwner = adminGraphEntry(navController, entry))
