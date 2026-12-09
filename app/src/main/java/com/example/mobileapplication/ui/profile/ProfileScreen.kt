package com.example.mobileapplication.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.Session
import com.example.mobileapplication.data.model.UserProfile
import com.example.mobileapplication.domain.cleanairzone.RegistrationValidator
import com.example.mobileapplication.ui.shared.ListRowCard
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.shared.PrimaryButton
import com.example.mobileapplication.ui.shared.TealButton
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import com.example.mobileapplication.ui.theme.extendedColors

/**
 * The Profile tab (the profile part of mockup screen 12): an avatar with
 * initials, then three sections: Account (who is signed in, and "Sign out"), Your
 * details (with Edit and Clear) and Reminders. Admins use the separate admin
 * section, so they never see this screen.
 *
 * Stateless: it draws [state] and reports taps through the callbacks.
 */
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEdit: () -> Unit,
    onClearRequested: () -> Unit,
    onClearDismissed: () -> Unit,
    onClearConfirmed: () -> Unit,
    onMessageShown: () -> Unit,
    onSignOut: () -> Unit,
    onRentReminder: () -> Unit,
    onPermitReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmSignOut by remember { mutableStateOf(false) }
    if (confirmSignOut) com.example.mobileapplication.ui.shared.SignOutDialog(
        onConfirm = { confirmSignOut = false; onSignOut() }, onDismiss = { confirmSignOut = false })
    val snackbarHostState = remember { SnackbarHostState() }
    DisposableEffect(Unit) {
        onDispose { onMessageShown() }
    }
    val message = state.message?.let { stringResource(it.textRes) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(title = stringResource(R.string.profile_title), onBack = null) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            if (state.session?.role != Role.RESIDENT) {
                Column(Modifier.padding(Dimens.ScreenPadding)) {
                    AccountCard(session = state.session, onSignOut = onSignOut)
                }
                return@Column
            }
            val profile = state.profile ?: return@Column
            // Until another email is saved, show the one the resident signed in with.
            val shown = profile.copy(email = profile.email ?: state.session?.email)
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
                modifier = Modifier
                    .widthIn(max = Dimens.MaxContentWidth)
                    .fillMaxWidth()
                    .padding(Dimens.ScreenPadding)
            ) {
                ProfileHeader(shown)
                SectionHeading(R.string.profile_account_heading)
                AccountCard(session = state.session, onSignOut = { confirmSignOut = true })

                SectionHeading(R.string.profile_details_heading)
                ProfileDetailsCard(shown)
                PrimaryButton(
                    text = stringResource(R.string.profile_edit),
                    onClick = onEdit
                )
                TextButton(
                    onClick = onClearRequested,
                    enabled = !profile.isEmpty,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.ButtonHeight)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Dimens.GroupSpacing))
                    Text(stringResource(R.string.profile_clear), style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    text = stringResource(R.string.profile_clear_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                SectionHeading(R.string.profile_reminders_heading)
                Reminders(state, onRentReminder, onPermitReminder)
            }
        }
    }

    if (state.showClearDialog) {
        ClearDataDialog(onConfirm = onClearConfirmed, onDismiss = onClearDismissed)
    }
}

/** The heading of one of the three sections. */
@Composable
private fun SectionHeading(@StringRes textRes: Int) = Text(
    text = stringResource(textRes),
    style = MaterialTheme.typography.titleMedium,
    modifier = Modifier
        .padding(top = Dimens.ScreenPadding)
        .semantics { heading() }
)

/** Whether each reminder is on. Tapping one opens the screen where it is changed. */
@Composable
private fun Reminders(state: ProfileUiState, onRentReminder: () -> Unit, onPermitReminder: () -> Unit) {
    @Composable
    fun onOrOff(on: Boolean) = stringResource(if (on) R.string.profile_reminder_on else R.string.profile_reminder_off)
    ListRowCard(
        icon = Icons.Filled.Home,
        title = stringResource(R.string.profile_reminder_rent),
        // A guest has no rent account, so they don't see whether a resident's reminder is on.
        supportingText = if (state.session?.role == Role.RESIDENT) {
            stringResource(R.string.profile_reminder_rent_detail, onOrOff(state.rentReminderOn))
        } else {
            stringResource(R.string.guest_rent_subtitle)
        },
        onClick = onRentReminder
    )
    ListRowCard(
        icon = Icons.Filled.LocalParking,
        title = stringResource(R.string.profile_reminder_permit),
        supportingText = stringResource(R.string.profile_reminder_permit_detail, onOrOff(state.permitReminderOn)),
        onClick = onPermitReminder
    )
}

/**
 * Who is using the app: "Signed in as resident@example.com (Resident)" or
 * "Guest", with a "Sign out" button (or "Sign in" for a guest). Both retain saved details while the signed-out and guest views hide them.
 */
@Composable
private fun AccountCard(session: Session?, onSignOut: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing),
            modifier = Modifier.padding(Dimens.ScreenPadding)
        ) {
            Text(text = accountText(session), style = MaterialTheme.typography.bodyLarge)
            if (session?.role == Role.GUEST) {
                // Ending the guest session is what opens Login, so it is the same action.
                TealButton(text = stringResource(R.string.login_sign_in), onClick = onSignOut)
            } else {
                Text(stringResource(R.string.profile_sign_out_retention), style = MaterialTheme.typography.bodySmall)
                SecondaryButton(
                    text = stringResource(R.string.profile_sign_out),
                    onClick = onSignOut,
                    icon = Icons.AutoMirrored.Filled.Logout
                )
            }
        }
    }
}

/** "Signed in as <email> (Resident/Admin)", or "Guest". */
@Composable
private fun accountText(session: Session?): String {
    val email = session?.email
    val roleRes = when (session?.role) {
        Role.RESIDENT -> R.string.profile_role_resident
        Role.ADMIN -> R.string.profile_role_admin
        Role.GUEST, null -> null
    }
    return if (email != null && roleRes != null) {
        stringResource(R.string.profile_signed_in_as, email, stringResource(roleRes))
    } else {
        stringResource(R.string.profile_guest)
    }
}

/** The avatar with the name and email beside it, as at the top of mockup 12. */
@Composable
private fun ProfileHeader(profile: UserProfile) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatar(initials = profile.initials)
        Spacer(Modifier.width(Dimens.ScreenPadding))
        Column(Modifier.weight(1f)) {
            Text(
                text = profile.name ?: stringResource(R.string.profile_no_name),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = profile.email ?: stringResource(R.string.profile_header_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** A round avatar showing the initials, or a person icon when there is no name. */
@Composable
fun ProfileAvatar(initials: String?, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(72.dp)
            .background(MaterialTheme.extendedColors.surfaceTint, CircleShape)
            .clearAndSetSemantics {}
    ) {
        if (initials != null) {
            Text(
                text = initials,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

/** The card listing name, email, postcode and saved vehicle, with "Not set" for empty ones. */
@Composable
private fun ProfileDetailsCard(profile: UserProfile) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        DetailRow(Icons.Filled.Person, stringResource(R.string.profile_field_name), profile.name)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailRow(Icons.Filled.Email, stringResource(R.string.profile_field_email), profile.email)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailRow(Icons.Filled.LocationOn, stringResource(R.string.profile_field_postcode), profile.postcode)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailRow(
            Icons.Filled.DirectionsCar,
            stringResource(R.string.profile_field_vehicle),
            profile.vehicleRegistration?.let(RegistrationValidator::format)
        )
    }
}

/** One row of the details card. Read out as "Email, sam@example.com". */
@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String?) {
    val shown = value ?: stringResource(R.string.profile_not_set)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.GroupSpacing)
            .clearAndSetSemantics { contentDescription = "$label, $shown" }
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(Dimens.CardSpacing))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = shown,
                style = MaterialTheme.typography.bodyLarge,
                color = if (value == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Asks before deleting, because clearing cannot be undone. */
@Composable
private fun ClearDataDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
        title = { Text(stringResource(R.string.profile_clear_dialog_title)) },
        text = { Text(stringResource(R.string.profile_clear_dialog_body)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text(stringResource(R.string.profile_clear_dialog_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.profile_clear_dialog_cancel)) }
        }
    )
}

private val ProfileMessage.textRes: Int
    get() = when (this) {
        ProfileMessage.SAVED -> R.string.profile_message_saved
        ProfileMessage.NOTHING_TO_SAVE -> R.string.profile_message_nothing_to_save
        ProfileMessage.CLEARED -> R.string.profile_message_cleared
        ProfileMessage.SAVE_FAILED -> R.string.profile_message_save_failed
        ProfileMessage.CLEAR_FAILED -> R.string.profile_message_clear_failed
    }

private val previewProfile = UserProfile(
    name = "Sam Wilson",
    email = "sam.wilson@example.com",
    postcode = "BS1 5TR",
    vehicleRegistration = "IB15PTL"
)

@Composable
private fun ProfilePreview(state: ProfileUiState, darkTheme: Boolean = false) {
    MobileApplicationTheme(darkTheme = darkTheme) {
        ProfileScreen(
            state,
            onEdit = {},
            onClearRequested = {},
            onClearDismissed = {},
            onClearConfirmed = {},
            onMessageShown = {},
            onSignOut = {},
            onRentReminder = {},
            onPermitReminder = {}
        )
    }
}

private val residentSession = Session(email = "resident@example.com", role = Role.RESIDENT)
/** A filled-in profile, signed in as the demo resident. */
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProfileFilledPreview() = ProfilePreview(ProfileUiState(profile = previewProfile, session = residentSession))


/** A guest with nothing saved yet: person icon, "Guest", "Not set" rows. */
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProfileEmptyPreview() = ProfilePreview(ProfileUiState(profile = UserProfile(), session = Session.Guest))

/** Only a name saved, in dark mode. */
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProfilePartialDarkPreview() =
    ProfilePreview(ProfileUiState(profile = UserProfile(name = "Sam"), session = residentSession), darkTheme = true)

/** The "Clear my details" confirmation. */
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProfileClearDialogPreview() =
    ProfilePreview(ProfileUiState(profile = previewProfile, session = residentSession, showClearDialog = true))

/** Large font (200%). */
@Preview(showBackground = true, heightDp = 1600, fontScale = 2f)
@Composable
private fun ProfileLargeFontPreview() = ProfilePreview(ProfileUiState(profile = previewProfile, session = residentSession))
