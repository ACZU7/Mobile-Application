package com.example.mobileapplication.ui.parking.permit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.ResidentPermit
import com.example.mobileapplication.ui.housing.formatDate
import com.example.mobileapplication.ui.shared.PrimaryButton
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.shared.SignInCard
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.extendedColors

/**
 * Mockup screen 4: permit zone checker with the stored resident's permit and expiry reminder.
 *
 * @param onEditPermit Called to add or change the permit.
 * @param showPermit False for guests, who are asked to sign in instead.
 */
@Composable
fun PermitZoneScreen(
    state: PermitUiState,
    onBack: () -> Unit,
    onReminderChanged: (Boolean) -> Unit,
    onZoneSelected: () -> Unit,
    onPermitSelected: () -> Unit,
    onDismissDialog: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRefreshZones: () -> Unit = {},
    onLocate: () -> Unit = {},
    onSelectZone: (String) -> Unit = {},
    onOpenZone: () -> Unit = {},
    onEditPermit: () -> Unit,
    showPermit: Boolean = true,
    onSignIn: () -> Unit = {},
    onPermitSavedShown: () -> Unit = {}

) {
    val snackbar = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.permit_saved_message)
    LaunchedEffect(state.permitSaved) {
        if (state.permitSaved) { snackbar.showSnackbar(savedMessage); onPermitSavedShown() }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(stringResource(R.string.permit_entry), onBack) }
    ) { padding ->
    BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
        val viewportHeight = maxHeight
        val compact = maxWidth >= 600.dp && maxHeight < 480.dp
        val scrollPage = !compact && maxHeight < 600.dp
        val pageScroll = rememberScrollState()
        val scope = rememberCoroutineScope()
        val density = LocalDensity.current
        val contentHeight = if (scrollPage) maxHeight + 360.dp * density.fontScale.coerceAtLeast(1f) else maxHeight
        Box(Modifier.fillMaxSize().then(if (scrollPage) Modifier.verticalScroll(pageScroll) else Modifier)) {
        Box(Modifier.fillMaxWidth().height(contentHeight)) {
        val panelWidth = if (compact) 0.5f else 1f
        val sheetHeight = if (compact || scrollPage) viewportHeight else contentHeight * 0.50f
        PermitZoneMap(state.zone.code, Modifier.fillMaxWidth(panelWidth).height(if (compact) contentHeight else contentHeight - sheetHeight + 24.dp), state, onSelectZone)
        Column(
            Modifier.align(if (compact) Alignment.TopStart else Alignment.TopCenter)
                .fillMaxWidth(panelWidth).widthIn(max = Dimens.MaxContentWidth)
                .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.GroupSpacing),
            verticalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)
        ) {
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface) {
            Text(
                if (state.liveZones) state.postcode?.let { stringResource(R.string.permit_live_postcode, it) }
                    ?: stringResource(R.string.permit_live_title) else stringResource(R.string.permit_sample_address),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(Dimens.GroupSpacing)
            )
        }
        if (scrollPage) {
            SecondaryButton(stringResource(R.string.permit_show_details), onClick = {
                scope.launch { pageScroll.animateScrollTo(with(density) { (contentHeight - sheetHeight).roundToPx() }) }
            })
        }
        // Boundary attribution is informational, not a validation warning.
        Surface(
            shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                Modifier.padding(horizontal = Dimens.CardSpacing, vertical = Dimens.GroupSpacing),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing), verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text(
                    if (state.liveZones) stringResource(R.string.permit_live_source) else stringResource(R.string.permit_map_sample_banner, state.zone.code),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        }

        Surface(
            modifier = Modifier.align(if (compact) Alignment.BottomEnd else Alignment.BottomCenter).fillMaxWidth(panelWidth).height(sheetHeight),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = Dimens.MaxContentWidth).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(Dimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)
                ) {
                    if (state.liveZones) {
                        LiveZoneResult(state)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
                            TextButton(onClick = onRefreshZones, enabled = state.zoneStatus != com.example.mobileapplication.data.repository.FeedStatus.LOADING) { Text(stringResource(R.string.permit_live_refresh)) }
                            TextButton(onClick = onLocate, enabled = !state.locationLoading) { Text(stringResource(R.string.parking_location_action)) }
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
                            state.zones.forEach { zone ->
                                FilterChip(selected = state.selectedZone?.id == zone.id, onClick = { onSelectZone(zone.id) }, label = { Text(zone.code) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                            }
                        }
                        state.selectedZone?.let { zone ->
                            OutlinedCard(onClick = onZoneSelected, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(Dimens.CardSpacing)) {
                                    Text(stringResource(R.string.permit_live_selected, zone.name, zone.code, zone.status), style = MaterialTheme.typography.bodyMedium)
                                    Text(stringResource(R.string.permit_live_details_action), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        com.example.mobileapplication.ui.shared.SecondaryButton(stringResource(R.string.permit_live_official), onOpenZone)
                    } else ZoneResultCard(state, onZoneSelected)
                    Text(
                        stringResource(R.string.permit_your_permit), style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() }
                    )
                    val permit = state.permit
                    if (!showPermit) {
                        SignInCard(onSignIn, message = stringResource(R.string.guest_permit))
                    } else if (state.isLoading) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    } else if (permit == null) {
                        Text(stringResource(R.string.permit_none), style = MaterialTheme.typography.bodyMedium)
                        PrimaryButton(stringResource(R.string.permit_add), onEditPermit)
                    } else {
                        PermitCard(permit, onPermitSelected)
                        ReminderRow(permit, state.reminderEnabled, onReminderChanged)
                        SecondaryButton(stringResource(R.string.permit_change), onEditPermit)
                    }
                    Text(
                        stringResource(if (state.liveZones) R.string.permit_live_account_notice else R.string.permit_sample_notice), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                }
            }
        }
    }
    }
    }
    }
    PermitDialogs(state, onDismissDialog, onOpenNotificationSettings, onOpenZone)

}

@Composable
private fun ZoneResultCard(state: PermitUiState, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.extendedColors.statusNew.container, contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(Dimens.CardSpacing), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)) {
            Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.secondary, CircleShape), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.parking_pin_letter), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondary)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.permit_inside_zone, stringResource(R.string.permit_sample_address), state.zone.code), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface
                )
                Text(stringResource(state.zone.hoursRes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.permit_zone_info_action), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PermitCard(permit: ResidentPermit, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = MaterialTheme.shapes.medium, color = MaterialTheme.extendedColors.surfaceTint,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(Dimens.CardSpacing), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)) {
            Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.permit_card_title, permit.zoneCode), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(permit.vehicleRegistration.ifBlank { stringResource(R.string.profile_not_set) }, style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.permit_expires, formatDate(permit.expiryDate)), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.permit_details_action), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReminderRow(permit: ResidentPermit, enabled: Boolean, onChanged: (Boolean) -> Unit) {
    val stateText = stringResource(if (enabled) R.string.permit_reminder_on else R.string.permit_reminder_off)
    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(value = enabled, role = Role.Switch, onValueChange = onChanged)
                .semantics { stateDescription = stateText },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.permit_remind_me), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(
                checked = enabled, onCheckedChange = null,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
            )
        }
        val scheduled = ReminderTiming.scheduledTime(java.time.LocalDateTime.now(), permit.expiryDate)
        val reminderDate = scheduled?.toLocalDate()?.let(::formatDate)
        Text(
            if (enabled && reminderDate != null) stringResource(R.string.permit_reminder_scheduled, reminderDate)
            else if (enabled) stringResource(R.string.permit_reminder_passed_body)
            else stringResource(R.string.permit_reminder_explainer, ReminderTiming.DAYS_BEFORE_EXPIRY),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermitDialogs(state: PermitUiState, onDismiss: () -> Unit, onOpenSettings: () -> Unit, onOpenZone: () -> Unit) {
    val permit = state.permit
    if (state.liveZones && state.dialog == PermitDialog.ZONE_INFO) {
        state.selectedZone?.let { zone ->
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(zone.name) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
                        Text(stringResource(R.string.permit_live_code_detail, zone.code))
                        Text(stringResource(R.string.permit_live_status_detail, zone.status))
                        if (state.point != null) {
                            Text(stringResource(if (zone.contains(state.point)) R.string.permit_live_point_inside else R.string.permit_live_point_outside))
                        }
                        Text(stringResource(if (state.fromPostcode) R.string.permit_live_approximate else R.string.permit_live_rules_notice))
                        Text(stringResource(R.string.permit_live_source), style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { onDismiss(); onOpenZone() }) { Text(stringResource(R.string.permit_live_official)) }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.permit_live_close)) }
                }
            )
        }
        return
    }
    when (state.dialog) {
        PermitDialog.REMINDER_PASSED -> InfoDialog(
            Icons.Default.EventBusy, stringResource(R.string.permit_reminder_passed_title),
            stringResource(R.string.permit_reminder_passed_body), onDismiss
        )
        PermitDialog.ZONE_INFO -> InfoDialog(
            Icons.Default.Info, stringResource(R.string.permit_zone_label, state.zone.code),
            stringResource(state.zone.rulesRes), onDismiss
        )
        PermitDialog.PERMIT_DETAILS -> if (permit != null) InfoDialog(
            Icons.Default.DirectionsCar, stringResource(R.string.permit_your_permit),
            stringResource(R.string.permit_details_body, permit.zoneCode, permit.vehicleRegistration.ifBlank { stringResource(R.string.profile_not_set) }, formatDate(permit.expiryDate)),
            onDismiss
        )
        PermitDialog.PERMIT_EXPIRED -> InfoDialog(
            Icons.Default.EventBusy, stringResource(R.string.permit_expired_title),
            stringResource(R.string.permit_expired_body), onDismiss
        )
        PermitDialog.NOTIFICATIONS_BLOCKED -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(R.string.permit_notifications_blocked_title)) },
            text = { Text(stringResource(R.string.permit_notifications_blocked_body)) },
            confirmButton = {
                TextButton(onClick = { onDismiss(); onOpenSettings() }) { Text(stringResource(R.string.permit_open_settings)) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.permit_not_now)) } }
        )
        null -> Unit
    }
}

@Composable
private fun InfoDialog(icon: ImageVector, title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.parking_understood)) } }
    )
}


@Composable
private fun LiveZoneResult(state: PermitUiState) {
    val status = when (state.zoneStatus) {
        com.example.mobileapplication.data.repository.FeedStatus.LOADING -> R.string.permit_live_loading
        com.example.mobileapplication.data.repository.FeedStatus.CACHED -> R.string.permit_live_cached
        com.example.mobileapplication.data.repository.FeedStatus.ERROR -> R.string.permit_live_error
        else -> R.string.permit_live_loaded
    }
    Text(stringResource(status), style = MaterialTheme.typography.bodySmall)
    val message = when {
        state.locationLoading -> stringResource(R.string.permit_live_locating)
        state.locationFailed -> stringResource(R.string.permit_live_location_error)
        state.point == null -> stringResource(R.string.permit_live_choose_location)
        state.zoneStatus == com.example.mobileapplication.data.repository.FeedStatus.LOADING -> stringResource(R.string.permit_live_loading)
        state.zones.isEmpty() -> stringResource(R.string.permit_live_error)
        state.matchingZones.isEmpty() -> stringResource(R.string.permit_live_outside)
        else -> stringResource(R.string.permit_live_match, state.matchingZones.joinToString(", ") { "${it.name} (${it.code})" })
    }
    Text(message, style = MaterialTheme.typography.titleMedium)
    Text(stringResource(if (state.fromPostcode) R.string.permit_live_approximate else R.string.permit_live_rules_notice), style = MaterialTheme.typography.bodySmall)
}
