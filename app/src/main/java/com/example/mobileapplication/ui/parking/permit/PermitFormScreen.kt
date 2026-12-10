package com.example.mobileapplication.ui.parking.permit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.ResidentPermit
import com.example.mobileapplication.ui.housing.formatDate
import com.example.mobileapplication.ui.shared.FieldError
import com.example.mobileapplication.ui.shared.PrimaryButton
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * "Add my permit": the zone, vehicle registration and expiry date.
 *
 * @param permit The permit being changed, or null when adding the first one.
 * @param onSave Called with the permit once every field is valid.
 */
@Composable
fun PermitFormScreen(permit: ResidentPermit?, onSave: (ResidentPermit) -> Unit, onBack: () -> Unit, today: LocalDate = LocalDate.now(),
    savedVehicle: String = permit?.vehicleRegistration.orEmpty(), saving: Boolean = false, saveFailed: Boolean = false, zones: List<com.example.mobileapplication.data.model.CouncilPermitZone> = emptyList(), requireCouncilZones: Boolean = false) {
    var zone by rememberSaveable { mutableStateOf(permit?.zoneCode.orEmpty()) }
    var vehicle by rememberSaveable { mutableStateOf(savedVehicle) }
    var vehicleEdited by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(savedVehicle) { if (!vehicleEdited) vehicle = savedVehicle }
    var expiryDay by rememberSaveable { mutableStateOf(permit?.expiryDate?.toEpochDay()) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var choosingDate by rememberSaveable { mutableStateOf(false) }
    val form = PermitForm(zone, vehicle, expiryDay?.let(LocalDate::ofEpochDay))
    // Errors appear after the first Save, then go as each field is put right.
    val errors = if (checked) form.errors(today) else PermitFormErrors()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(stringResource(if (permit == null) R.string.permit_add else R.string.permit_change), onBack) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = Dimens.MaxContentWidth).fillMaxWidth().verticalScroll(rememberScrollState()).padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)
            ) {
                if (zones.isEmpty()) {
                    if (requireCouncilZones) Text(stringResource(R.string.permit_zones_unavailable))
                    else PermitField(zone, { zone = it }, R.string.permit_field_zone, errors.zone, ImeAction.Next, R.string.permit_field_zone_hint)
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    Text(stringResource(R.string.permit_field_zone), style = MaterialTheme.typography.labelLarge)
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().then(Modifier.testTag("permit_zone_select"))) {
                            Text(zones.find { it.code.equals(zone, true) }?.let { "${it.name} (${it.code})" } ?: zone.ifBlank { stringResource(R.string.permit_choose_zone) })
                        }
                        DropdownMenu(expanded, { expanded = false }) {
                            zones.filter { it.active }.distinctBy { it.code }.sortedBy { it.name }.forEach { option ->
                                DropdownMenuItem(text = { Text("${option.name} (${option.code})") }, onClick = { zone = option.code; expanded = false })
                            }
                        }
                    }
                    if (checked && zones.none { it.active && it.code.equals(zone, true) }) FieldError(stringResource(R.string.permit_error_choose_zone))
                }
                PermitField(vehicle, { vehicle = it; vehicleEdited = true }, R.string.permit_field_vehicle, errors.vehicle, ImeAction.Done, R.string.permit_vehicle_profile_hint)
                Text(stringResource(R.string.permit_field_expiry), style = MaterialTheme.typography.titleSmall)
                form.expiry?.let { Text(formatDate(it), style = MaterialTheme.typography.bodyLarge) }
                SecondaryButton(stringResource(R.string.permit_choose_date), { choosingDate = true }, icon = Icons.Default.CalendarMonth)
                errors.expiry?.let { FieldError(stringResource(it)) }
                if (saveFailed) FieldError(stringResource(R.string.permit_save_failed))
                PrimaryButton(stringResource(R.string.permit_save), {
                    checked = true
                    if (zones.isEmpty() || zones.any { it.active && it.code.equals(zone, true) }) form.toPermit(today)?.let(onSave)
                }, enabled = !saving && (!requireCouncilZones || zones.isNotEmpty()))
                SecondaryButton(stringResource(R.string.parking_cancel), onBack, enabled = !saving)
            }
        }
    }
    if (choosingDate) ExpiryDatePicker(form.expiry, today, onDismiss = { choosingDate = false }) {
        expiryDay = it.toEpochDay()
        choosingDate = false
    }
}

@Composable
private fun PermitField(value: String, onChange: (String) -> Unit, label: Int, error: Int?, imeAction: ImeAction, hint: Int? = null) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(stringResource(label)) },
        singleLine = true, isError = error != null, shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, imeAction = imeAction),
        supportingText = when {
            error != null -> ({ FieldError(stringResource(error)) })
            hint != null -> ({ Text(stringResource(hint)) })
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/** A calendar where only today and later can be chosen. Dates are UTC midnights, as Material expects. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpiryDatePicker(initial: LocalDate?, today: LocalDate, onDismiss: () -> Unit, onChosen: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        selectableDates = remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = !dateOf(utcTimeMillis).isBefore(today)
                override fun isSelectableYear(year: Int) = year >= today.year
            }
        }
    )
    val chosen = state.selectedDateMillis?.let(::dateOf)?.takeUnless { it.isBefore(today) }
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(enabled = chosen != null, onClick = { chosen?.let(onChosen) }) { Text(stringResource(R.string.permit_date_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.parking_cancel)) } }
    ) { DatePicker(state, modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) }
}

private fun dateOf(utcMillis: Long): LocalDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

@Preview(showBackground = true)
@Composable
private fun PermitFormPreview() = MobileApplicationTheme { PermitFormScreen(permit = null, onSave = {}, onBack = {}) }
