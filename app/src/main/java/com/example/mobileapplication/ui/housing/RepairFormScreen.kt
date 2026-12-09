package com.example.mobileapplication.ui.housing

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.AppointmentPreference
import com.example.mobileapplication.data.model.IssueType
import com.example.mobileapplication.data.model.Room
import com.example.mobileapplication.ui.shared.PrimaryButton
import com.example.mobileapplication.ui.shared.SelectableTile
import com.example.mobileapplication.ui.shared.Stepper
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.streetissues.StreetPhotoRow
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import com.example.mobileapplication.ui.theme.extendedColors

/**
 * The housing repair form, shown as a 4-step wizard: Room, Problem, Photos, Appointment
 * (mockup screen 9).
 *
 * This composable is "stateless": it draws whatever [state] it is given and
 * reports user actions through the callback parameters. It does not validate,
 * change step or save anything itself; that is the job of [HousingViewModel].
 *
 * @param state The current form values, error messages and wizard step.
 * @param onRoomSelected Called when the user picks a room.
 * @param onIssueTypeSelected Called when the user picks a problem type.
 * @param onDescriptionChanged Called whenever the description text changes.
 * @param onAppointmentSelected Called when the user picks an appointment preference.
 * @param onAddPhoto Called when the user taps "Add photo" on step 3 (opens the camera).
 * @param onRemovePhoto Called with a photo's URI when the user removes it on step 3.
 * @param onNext Called when the user taps "Next" (or "Submit" on the last step).
 * @param onOpenCouncilWebsite Called when the user taps "Council repairs page" in the emergency box.
 * Returns false when no app on the phone can open web links; the address is then shown as text.
 * @param onCallNumber Called with a phone number when the user taps one in the emergency box (opens the dialler).
 * @param onPreviousStep Called when the user goes back from any step after the first.
 * @param onExit Called when the user taps the back arrow on the first step. Pass
 * null when there is nowhere to go back to; the arrow is then hidden on that step.
 */
@Composable
fun RepairFormScreen(
    state: RepairFormState,
    onRoomSelected: (Room) -> Unit,
    onIssueTypeSelected: (IssueType) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onAppointmentSelected: (AppointmentPreference) -> Unit,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onNext: () -> Unit,
    onPreviousStep: () -> Unit,
    onExit: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onOpenCouncilWebsite: () -> Boolean = { false },
    onCallNumber: (String) -> Unit = {}
) {
    val isFirstStep = state.step.ordinal == 0

    // Counts taps on Next, so the first error is scrolled into view even when it was already showing.
    var nextTaps by rememberSaveable { mutableIntStateOf(0) }

    // The system back button steps back through the wizard before leaving it.
    BackHandler(enabled = !isFirstStep, onBack = onPreviousStep)

    // Below this height a fixed Next button hides most of the step, so the whole step scrolls.
    val shortScreen = LocalConfiguration.current.screenHeightDp < ShortScreenHeightDp
    val nextButton = @Composable {
        PrimaryButton(
            text = stringResource(if (state.isLastStep) R.string.housing_form_submit else R.string.housing_form_next),
            onClick = {
                nextTaps++
                onNext()
            },
            modifier = Modifier.widthIn(max = Dimens.MaxContentWidth)
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopBar(
                title = stringResource(R.string.housing_form_title),
                onBack = if (isFirstStep) onExit else onPreviousStep
            )
        },
        bottomBar = {
            // On short screens (small phones, landscape) the button scrolls with the step instead.
            if (!shortScreen) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(Dimens.ScreenPadding)
                ) { nextButton() }
            }
        }
    ) { innerPadding ->
        // A new scroll position for each step, so every step starts at the top.
        key(state.step) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = Dimens.MaxContentWidth)
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenPadding)
                ) {
                    Stepper(
                        labels = RepairStep.entries.map { stringResource(it.labelRes) },
                        currentIndex = state.step.ordinal,
                        modifier = Modifier.padding(vertical = Dimens.GroupSpacing)
                    )
                    Spacer(Modifier.height(24.dp))
                    when (state.step) {
                        RepairStep.ROOM -> RoomStep(state, nextTaps, onRoomSelected)
                        RepairStep.PROBLEM -> ProblemStep(state, nextTaps, onIssueTypeSelected, onDescriptionChanged, onOpenCouncilWebsite, onCallNumber)
                        RepairStep.PHOTOS -> PhotosStep(state, onAddPhoto, onRemovePhoto)
                        RepairStep.APPOINTMENT -> AppointmentStep(state, nextTaps, onAppointmentSelected)
                    }
                    Spacer(Modifier.height(Dimens.ScreenPadding))
                    if (shortScreen) {
                        nextButton()
                        Spacer(Modifier.height(Dimens.ScreenPadding))
                    }
                }
            }
        }
    }
}

/** Step 1: a 2-column grid of room tiles. */
@Composable
private fun RoomStep(state: RepairFormState, nextTaps: Int, onRoomSelected: (Room) -> Unit) {
    StepHeader(R.string.housing_room_title, R.string.housing_room_subtitle)
    TileGrid(
        options = Room.entries,
        selected = state.room,
        labelRes = { it.labelRes },
        icon = { it.icon },
        onSelected = onRoomSelected
    )
    state.roomError?.let { FieldError(it, nextTaps, Modifier.padding(top = Dimens.GroupSpacing)) }
}

/** Step 2: a grid of problem types, then a description of the problem. */
@Composable
private fun ProblemStep(
    state: RepairFormState,
    nextTaps: Int,
    onIssueTypeSelected: (IssueType) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onOpenCouncilWebsite: () -> Boolean,
    onCallNumber: (String) -> Unit
) {
    StepHeader(R.string.housing_problem_title, R.string.housing_problem_subtitle)
    TileGrid(
        options = IssueType.entries,
        selected = state.issueType,
        labelRes = { it.labelRes },
        icon = { it.icon },
        onSelected = onIssueTypeSelected
    )
    state.issueTypeError?.let { FieldError(it, nextTaps, Modifier.padding(top = Dimens.GroupSpacing)) }
    if (state.mayBeEmergency) {
        Spacer(Modifier.height(Dimens.CardSpacing))
        EmergencyNotice(onOpenCouncilWebsite, onCallNumber)
    }

    Spacer(Modifier.height(Dimens.ScreenPadding))
    OutlinedTextField(
        value = state.description,
        onValueChange = onDescriptionChanged,
        label = { Text(stringResource(R.string.housing_form_description_label)) },
        placeholder = { Text(stringResource(R.string.housing_form_description_hint)) },
        isError = state.descriptionError != null,
        supportingText = state.descriptionError?.let {
            // With two errors on this step, only the first one is scrolled to.
            { FieldError(it, nextTaps, scrollTo = state.issueTypeError == null) }
        },
        minLines = 3,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * "Is this an emergency?", for leaks and electrical faults: the council's two emergency
 * repairs numbers (tapping one opens the dialler) and a link to its repairs page.
 * Screen readers announce it when it appears.
 */
@Composable
private fun EmergencyNotice(onOpenCouncilWebsite: () -> Boolean, onCallNumber: (String) -> Unit) {
    var showAddress by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.extendedColors.statusInProgress
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.container, MaterialTheme.shapes.medium)
            .padding(Dimens.CardSpacing)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null, // the text says what this is
            tint = colors.content,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(Dimens.GroupSpacing))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.housing_emergency_title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.content
            )
            Text(
                text = stringResource(R.string.housing_emergency_body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.content
            )
            Text(
                text = stringResource(R.string.housing_emergency_sample),
                style = MaterialTheme.typography.bodySmall,
                color = colors.content
            )
            EmergencyAction(
                icon = Icons.Filled.Call,
                text = stringResource(R.string.housing_emergency_day, RepairContacts.DAY_NUMBER),
                color = colors.content,
                onClick = { onCallNumber(RepairContacts.DAY_NUMBER) }
            )
            EmergencyAction(
                icon = Icons.Filled.Call,
                text = stringResource(R.string.housing_emergency_night, RepairContacts.OUT_OF_HOURS_NUMBER),
                color = colors.content,
                onClick = { onCallNumber(RepairContacts.OUT_OF_HOURS_NUMBER) }
            )
            EmergencyAction(
                icon = Icons.AutoMirrored.Filled.OpenInNew,
                text = stringResource(R.string.housing_emergency_link),
                color = colors.content,
                onClick = { showAddress = !onOpenCouncilWebsite() }
            )
            if (showAddress) {
                SelectionContainer {
                    Text(
                        text = stringResource(R.string.housing_emergency_link_fallback, RepairContacts.REPAIRS_PAGE_URL),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.content
                    )
                }
            }
        }
    }
}

/**
 * Step 3: optional photos. Reuses the Streets photo row: up to three thumbnails, each with a
 * remove button, then an "Add photo" tile. The camera (and its permission) only opens on that tap.
 */
@Composable
private fun PhotosStep(state: RepairFormState, onAddPhoto: () -> Unit, onRemovePhoto: (String) -> Unit) {
    // "Continue without them" makes no sense once a photo has been added.
    StepHeader(R.string.housing_photos_title, R.string.housing_photos_skip_hint.takeIf { state.photos.isEmpty() })
    // The photo row ends with its own hint; the spacing keeps that off the photos.
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)) {
        StreetPhotoRow(state.photos, state.canAddPhoto, onAddPhoto, onRemovePhoto, R.string.housing_photo_description)
    }
}

/** Step 4: one full-width tile per appointment preference, then the demonstration notice. */
@Composable
private fun AppointmentStep(
    state: RepairFormState,
    nextTaps: Int,
    onAppointmentSelected: (AppointmentPreference) -> Unit
) {
    StepHeader(R.string.housing_appointment_title, R.string.housing_appointment_subtitle)
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
        modifier = Modifier.selectableGroup()
    ) {
        AppointmentPreference.entries.forEach { preference ->
            SelectableTile(
                label = stringResource(preference.labelRes),
                icon = preference.icon,
                selected = preference == state.appointmentPreference,
                onClick = { onAppointmentSelected(preference) },
                horizontal = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    state.appointmentError?.let { FieldError(it, nextTaps, Modifier.padding(top = Dimens.GroupSpacing)) }
}

/** The heading and (optional) grey subtitle at the top of each step. */
@Composable
private fun StepHeader(@StringRes titleRes: Int, @StringRes subtitleRes: Int?) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() }
    )
    if (subtitleRes != null) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(subtitleRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer(Modifier.height(Dimens.ScreenPadding))
}

/**
 * A 2-column grid of [SelectableTile]s for choosing one of [options].
 *
 * A plain column of rows is used instead of a lazy grid because the list is
 * short and the whole step already scrolls.
 */
@Composable
private fun <T> TileGrid(
    options: List<T>,
    selected: T?,
    labelRes: (T) -> Int,
    icon: (T) -> ImageVector,
    onSelected: (T) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
        modifier = Modifier.selectableGroup()
    ) {
        options.chunked(2).forEach { row ->
            // IntrinsicSize.Min keeps both tiles in a row the same height.
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                row.forEach { option ->
                    SelectableTile(
                        label = stringResource(labelRes(option)),
                        icon = icon(option),
                        selected = option == selected,
                        onClick = { onSelected(option) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * An error message shown under a form field.
 *
 * It uses a warning icon as well as the error colour, so the error is clear
 * even to users who cannot tell colours apart. It scrolls itself into view each
 * time Next is tapped ([nextTaps] changes), unless [scrollTo] is false.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FieldError(
    @StringRes messageRes: Int,
    nextTaps: Int,
    modifier: Modifier = Modifier,
    scrollTo: Boolean = true
) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(messageRes, nextTaps) {
        if (scrollTo) {
            // Wait for the error to be laid out, so the whole message is scrolled to.
            withFrameNanos { }
            requester.bringIntoView()
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .bringIntoViewRequester(requester)
            .padding(bottom = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = stringResource(R.string.housing_error_icon_description),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(messageRes),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/** Screens shorter than this (in dp) scroll the Next button with the step. */
private const val ShortScreenHeightDp = 700

/** One tappable line in the emergency box: an icon and underlined text. */
@Composable
private fun EmergencyAction(icon: ImageVector, text: String, color: Color, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(Dimens.GroupSpacing))
        Text(text = text, textDecoration = TextDecoration.Underline)
    }
}

/** Preview of step 1 with the kitchen selected, as in the mockup. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RepairFormRoomStepPreview() {
    MobileApplicationTheme {
        RepairFormScreen(
            state = RepairFormState(room = Room.KITCHEN),
            onRoomSelected = {},
            onIssueTypeSelected = {},
            onDescriptionChanged = {},
            onAppointmentSelected = {},
            onAddPhoto = {},
            onRemovePhoto = {},
            onNext = {},
            onPreviousStep = {},
            onExit = {}
        )
    }
}

/** Preview of step 2 after tapping "Next" with a too-short description. */
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RepairFormProblemErrorsPreview() {
    MobileApplicationTheme {
        RepairFormScreen(
            state = RepairFormValidator.validateStep(
                RepairFormState(room = Room.KITCHEN, description = "Leak", step = RepairStep.PROBLEM)
            ),
            onRoomSelected = {},
            onIssueTypeSelected = {},
            onDescriptionChanged = {},
            onAppointmentSelected = {},
            onAddPhoto = {},
            onRemovePhoto = {},
            onNext = {},
            onPreviousStep = {},
            onExit = {}
        )
    }
}
