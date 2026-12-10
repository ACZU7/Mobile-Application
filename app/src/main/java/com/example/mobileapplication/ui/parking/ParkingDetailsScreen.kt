package com.example.mobileapplication.ui.parking

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.shared.PrimaryButton
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens

@Composable
fun ParkingDetailsScreen(
    state: ParkingUiState,
    onBack: () -> Unit,
    onDirections: () -> Unit,
    onConfirmDirections: () -> Unit,
    onDismissDirections: () -> Unit,
    onDismissDirectionsUnavailable: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(stringResource(R.string.parking_details_title), onBack) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = Dimens.MaxContentWidth).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)
            ) {

                val carPark = state.selectedCarPark
                if (carPark == null) {
                    Text(stringResource(R.string.parking_missing_selection))
                    SecondaryButton(stringResource(R.string.parking_back_to_list), onBack)
                } else {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            carPark.realName ?: stringResource(carPark.nameRes),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(Dimens.ScreenPadding)
                        )
                    }
                    ParkingDetail(R.string.parking_filter_type, carPark.typeLabelRes)
                    ParkingDetail(R.string.parking_filter_area, carPark.area.labelRes)
                    if (!carPark.isReal || carPark.realAddress != null) ParkingDetailText(R.string.parking_address_label, carPark.realAddress ?: stringResource(carPark.addressRes))
                    ParkingDetailText(R.string.parking_opening_label, carPark.realOpeningHours ?: stringResource(carPark.openingInformationRes))
                    ParkingDetailText(R.string.parking_price_label, if (carPark.isReal) stringResource(R.string.parking_live_tariff) else stringResource(R.string.parking_details_sample_price, carPark.sampleHourlyPrice))
                    ParkingDetailText(R.string.parking_spaces_label, if (carPark.isReal) carPark.capacity?.let { stringResource(R.string.parking_live_capacity, it) } ?: stringResource(R.string.parking_live_availability) else stringResource(R.string.parking_details_sample_spaces, carPark.sampleSpaces))

                    PrimaryButton(stringResource(R.string.parking_directions), onDirections)
                    Text(stringResource(feedNotice(state.feedStatus)), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    val selected = state.selectedCarPark
    if (state.directionsConfirmVisible && selected != null) {
        AlertDialog(
            onDismissRequest = onDismissDirections,
            icon = { Icon(Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.parking_directions_confirm_title)) },
            text = { Text(stringResource(if (selected.isReal) R.string.parking_live_directions else R.string.parking_directions_confirm_message, selected.realName ?: stringResource(selected.nameRes))) },
            confirmButton = {
                TextButton(onClick = onConfirmDirections) { Text(stringResource(R.string.parking_directions_open)) }
            },
            dismissButton = {
                TextButton(onClick = onDismissDirections) { Text(stringResource(R.string.parking_cancel)) }
            }
        )
    }
    if (state.directionsUnavailableVisible) {
        AlertDialog(
            onDismissRequest = onDismissDirectionsUnavailable,
            icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.parking_directions_unavailable_title)) },
            text = { Text(stringResource(R.string.parking_directions_unavailable)) },
            confirmButton = {
                TextButton(onClick = onDismissDirectionsUnavailable) { Text(stringResource(R.string.parking_understood)) }
            }
        )
    }
}

@Composable
private fun ParkingDetail(@StringRes label: Int, @StringRes value: Int) {
    ParkingDetailText(label, stringResource(value))
}

@Composable
private fun ParkingDetailText(@StringRes label: Int, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
        Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
