package com.example.mobileapplication.ui.parking.permit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
    onEditPermit: () -> Unit,
    showPermit: Boolean = true,
    onSignIn: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(stringResource(R.string.permit_entry), onBack) }
    ) { padding ->
    BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
        val compact = maxHeight < 480.dp
        val panelWidth = if (compact) 0.5f else 1f
        val sheetHeight = if (compact) maxHeight else maxHeight * 0.55f
        PermitZoneMap(state.zone.code, Modifier.fillMaxWidth(panelWidth).height(if (compact) maxHeight else maxHeight - sheetHeight + 24.dp))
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
                    ZoneResultCard(state, onZoneSelected)
                    Text(
                        stringResource(R.string.permit_sample_notice), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                }
            }
        }
    }
    }
    PermitDialogs(state, onDismissDialog, onOpenNotificationSettings)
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
        val reminderDate = formatDate(ReminderTiming.reminderTime(permit.expiryDate).toLocalDate())
        Text(
            if (enabled) stringResource(R.string.permit_reminder_scheduled, reminderDate)
            else stringResource(R.string.permit_reminder_explainer, ReminderTiming.DAYS_BEFORE_EXPIRY),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermitDialogs(state: PermitUiState, onDismiss: () -> Unit, onOpenSettings: () -> Unit) {
    val permit = state.permit
    when (state.dialog) {
        PermitDialog.ZONE_INFO -> InfoDialog(
            Icons.Default.Info, stringResource(R.string.permit_zone_label, state.zone.code),
            stringResource(state.zone.rulesRes), onDismiss
        )
        PermitDialog.PERMIT_DETAILS -> if (permit != null) InfoDialog(
            Icons.Default.DirectionsCar, stringResource(R.string.permit_your_permit),
            stringResource(R.string.permit_details_body, permit.zoneCode, permit.vehicleRegistration, formatDate(permit.expiryDate)),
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
