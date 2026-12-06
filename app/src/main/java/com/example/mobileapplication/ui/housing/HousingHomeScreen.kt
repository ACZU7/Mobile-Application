package com.example.mobileapplication.ui.housing

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.shared.MenuItem
import com.example.mobileapplication.ui.shared.MenuScreen
import com.example.mobileapplication.ui.theme.MobileApplicationTheme

/**
 * The start of the Housing tab: a [MenuScreen] of housing services.
 *
 * - "Report a repair" opens the repair wizard.
 * - "My repairs" opens the list of saved repair requests.
 * - "Rent account" opens the sample rent account.
 *
 * @param repairCount How many repair requests are saved, or null while they are loading.
 * @param showPersonalData False for guests, who are asked to sign in instead of seeing a repair count.
 * @param onReportRepair Called when "Report a repair" is tapped.
 * @param onMyRepairs Called when "My repairs" is tapped.
 * @param onRentAccount Called when "Rent account" is tapped.
 */
@Composable
fun HousingHomeScreen(
    repairCount: Int?,
    onReportRepair: () -> Unit,
    onMyRepairs: () -> Unit,
    onRentAccount: () -> Unit,
    modifier: Modifier = Modifier,
    showPersonalData: Boolean = true
) {
    MenuScreen(
        title = stringResource(R.string.housing_home_title),
        intro = stringResource(R.string.menu_intro),
        items = listOf(
            MenuItem(
                icon = Icons.Filled.Build,
                title = stringResource(R.string.housing_home_report_repair),
                description = stringResource(
                    if (showPersonalData) R.string.housing_home_report_repair_subtitle else R.string.guest_report_repair
                ),
                onClick = onReportRepair
            ),
            MenuItem(
                icon = Icons.AutoMirrored.Filled.ListAlt,
                title = stringResource(R.string.housing_home_my_repairs),
                description = if (!showPersonalData) stringResource(R.string.guest_my_repairs_subtitle) else when (repairCount) {
                    null -> stringResource(R.string.housing_loading)
                    0 -> stringResource(R.string.housing_home_my_repairs_none)
                    else -> pluralStringResource(R.plurals.housing_home_my_repairs_count, repairCount, repairCount)
                },
                onClick = onMyRepairs
            ),
            MenuItem(
                icon = Icons.Filled.Home,
                title = stringResource(R.string.housing_home_rent_account),
                description = stringResource(
                    if (showPersonalData) R.string.housing_home_rent_account_subtitle else R.string.guest_rent_subtitle
                ),
                onClick = onRentAccount
            )
        ),
        modifier = modifier
    )
}

/** Preview of the Housing home with saved repairs. */
@Preview(showBackground = true)
@Composable
private fun HousingHomeScreenPreview() {
    MobileApplicationTheme {
        HousingHomeScreen(repairCount = 4, onReportRepair = {}, onMyRepairs = {}, onRentAccount = {})
    }
}

/** Preview of the Housing home before any repairs exist. */
@Preview(showBackground = true)
@Composable
private fun HousingHomeScreenNoRepairsPreview() {
    MobileApplicationTheme {
        HousingHomeScreen(repairCount = 0, onReportRepair = {}, onMyRepairs = {}, onRentAccount = {})
    }
}

/** Preview of the Housing home while the repair count is loading. */
@Preview(showBackground = true)
@Composable
private fun HousingHomeScreenLoadingPreview() {
    MobileApplicationTheme {
        HousingHomeScreen(repairCount = null, onReportRepair = {}, onMyRepairs = {}, onRentAccount = {})
    }
}
