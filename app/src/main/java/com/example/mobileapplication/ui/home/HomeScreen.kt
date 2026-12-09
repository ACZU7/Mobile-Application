package com.example.mobileapplication.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.navigation.AdaptiveLayout
import com.example.mobileapplication.data.model.AppointmentPreference
import com.example.mobileapplication.data.model.IssueType
import com.example.mobileapplication.data.model.RepairRequest
import com.example.mobileapplication.data.model.RepairStatus
import com.example.mobileapplication.data.model.Room
import com.example.mobileapplication.data.model.StreetReport
import com.example.mobileapplication.data.model.UpcomingRentPayment
import com.example.mobileapplication.ui.housing.chipType
import com.example.mobileapplication.ui.housing.formatDate
import com.example.mobileapplication.ui.housing.formatPence
import com.example.mobileapplication.ui.shared.DemoNotice
import com.example.mobileapplication.ui.shared.ListRowCard
import com.example.mobileapplication.ui.shared.ServiceTile
import com.example.mobileapplication.ui.shared.SignInCard
import com.example.mobileapplication.ui.shared.StatusChip
import com.example.mobileapplication.ui.shared.StatusChipType
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import com.example.mobileapplication.ui.theme.extendedColors
import java.time.LocalDate
import kotlinx.coroutines.delay

/**
 * The Home dashboard (mockup screen 2): a teal header with the Bristol bridge
 * drawing, a time-of-day greeting and a search field; the "Demo" line; "Your activity" for a
 * signed-in resident; and the service tiles under Parking, Streets and Housing.
 *
 * Stateless: it draws [state] and [query] and reports taps through the callbacks.
 * The whole screen scrolls, so it still works in landscape and with large fonts.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    query: String,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    onDemoNoticeDismissed: () -> Unit,
    onServiceSelected: (HomeService) -> Unit,
    onSignIn: () -> Unit,
    onLatestRepairSelected: (RepairRequest) -> Unit,
    onStreetReportSelected: (StreetReport) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            // A gap that doesn't scroll, so content never touches the clock and battery icons.
            .background(MaterialTheme.extendedColors.homeHeader)
            .padding(top = Dimens.GroupSpacing)
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
    ) {
        HomeHeader(state = state, query = query, onQueryChanged = onQueryChanged, onClearQuery = onClearQuery)
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
            modifier = Modifier
                .widthIn(max = Dimens.MaxContentWidth)
                .fillMaxWidth()
                .padding(Dimens.ScreenPadding)
        ) {
            // Until everything is read there is nothing to show, so the tiles don't jump down when it arrives.
            if (!state.isLoaded) return@Column
            // While searching, only the results are shown, so they aren't hidden behind the keyboard.
            val searching = query.isNotBlank()
            if (!searching) {
                if (state.showDemoNotice) DemoNotice(onDismiss = onDemoNoticeDismissed)
                YourActivity(
                    state = state,
                    onRepairSelected = onLatestRepairSelected,
                    onStreetReportSelected = onStreetReportSelected,
                    onRentSelected = { onServiceSelected(HomeService.RENT_ACCOUNT) }
                )
            }
            if (state.services.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_search_no_results, query.trim()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            HomeGroup.entries.forEach { group ->
                val services = state.services.filter { it.group == group }
                if (services.isNotEmpty()) {
                    SectionHeading(stringResource(group.labelRes))
                    // Two tiles to a row, as in the rest of Home.
                    services.chunked(2).forEach { row -> ServiceRow(row, onServiceSelected) }
                }
            }
            if (state.isGuest && !searching) {
                SignInCard(onSignIn = onSignIn, modifier = Modifier.padding(top = Dimens.GroupSpacing))
            }
        }
    }
}

/**
 * The teal header: greeting, "How can we help you today?", the search field and
 * the bridge drawing. The status bar area above it is teal too (set by the app shell).
 */
@Composable
private fun HomeHeader(
    state: HomeUiState,
    query: String,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit
) {
    val greeting = state.firstName?.let { name ->
        when (state.timeOfDay) {
            TimeOfDay.MORNING -> stringResource(R.string.home_greeting_morning, name)
            TimeOfDay.AFTERNOON -> stringResource(R.string.home_greeting_afternoon, name)
            TimeOfDay.EVENING -> stringResource(R.string.home_greeting_evening, name)
        }
    } ?: stringResource(R.string.home_greeting_welcome)
    // Phones on their side: a smaller greeting and no subtitle, so the services stay in view.
    val short = AdaptiveLayout.isShortHeight(LocalConfiguration.current.screenHeightDp)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.extendedColors.homeHeader)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = Dimens.MaxContentWidth)
                .fillMaxWidth()
                .padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = if (short) Dimens.GroupSpacing else 16.dp)
        ) {
            Text(
                text = greeting,
                style = if (short) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.extendedColors.onHomeHeader,
                // Hidden (but still taking its space) until the profile is read, so "Welcome" doesn't flash.
                modifier = Modifier
                    .alpha(if (state.isLoaded) 1f else 0f)
                    .semantics { heading() }
            )
            if (!short) {
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.extendedColors.onHomeHeader
                )
            }
            Spacer(Modifier.height(if (short) Dimens.GroupSpacing else Dimens.ScreenPadding))
            HomeSearchField(query = query, onQueryChanged = onQueryChanged, onClearQuery = onClearQuery)
            // Decorative drawing of the Clifton Suspension Bridge; screen readers skip it.
            // Left out on short screens (landscape phones) so the tiles stay in view.
            val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
            if (windowHeight >= MinHeightForBridge) Image(
                painter = painterResource(R.drawable.illustration_bristol_bridge),
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.extendedColors.onHomeHeader.copy(alpha = 0.55f)),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BridgeHeight)
                    .padding(top = Dimens.GroupSpacing)
            ) else Spacer(Modifier.height(if (short) Dimens.GroupSpacing else Dimens.ScreenPadding))
        }
    }
}

/** The rounded white search field from the mockup. Typing filters the tiles straight away. */
@Composable
private fun HomeSearchField(query: String, onQueryChanged: (String) -> Unit, onClearQuery: () -> Unit) {
    val focusManager = LocalFocusManager.current
    // When Login closes or the screen is recreated, Android looks for another field to focus. The search must not be it, or the
    // keyboard opens by itself and covers the services. It can be focused once Home has fully opened.
    val lifecycleOwner = LocalLifecycleOwner.current
    var canFocus by remember { mutableStateOf(false) }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.withResumed { }
        delay(FOCUS_DELAY_MILLIS)
        canFocus = true
    }
    TextField(
        value = query,
        onValueChange = onQueryChanged,
        placeholder = { Text(stringResource(R.string.home_search_placeholder)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = onClearQuery) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.home_search_clear))
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedLeadingIconColor = MaterialTheme.colorScheme.onSurface,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .focusProperties { this.canFocus = canFocus }
    )
}

/** A heading above a group of cards or tiles. */
@Composable
private fun SectionHeading(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.titleMedium,
    // Behind Home is the teal header, whose text colour would be inherited.
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier
        .padding(top = Dimens.GroupSpacing)
        .semantics { heading() }
)

/** A group's tiles side by side. They share the height of the tallest one. */
@Composable
private fun ServiceRow(services: List<HomeService>, onServiceSelected: (HomeService) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
        modifier = Modifier.height(IntrinsicSize.Min)
    ) {
        services.forEach { service ->
            ServiceTile(
                label = stringResource(service.labelRes),
                icon = service.icon,
                iconTint = if (service.usesAccent) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                onClick = { onServiceSelected(service) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
        // A tile on its own (when searching) stays the same width.
        if (services.size == 1) Spacer(Modifier.weight(1f))
    }
}

/**
 * "Your activity": the latest repair, the latest street report and the next rent
 * payment. Tapping one opens it. Nothing is shown to guests, who have none of these.
 */
@Composable
private fun YourActivity(
    state: HomeUiState,
    onRepairSelected: (RepairRequest) -> Unit,
    onStreetReportSelected: (StreetReport) -> Unit,
    onRentSelected: () -> Unit
) {
    val repair = state.latestRepair
    val report = state.latestStreetReport
    val rent = state.nextRentPayment
    if (repair == null && report == null && rent == null) return
    SectionHeading(stringResource(R.string.home_activity_heading))
    repair?.let {
        ListRowCard(
            icon = Icons.Filled.Build,
            title = stringResource(R.string.home_latest_repair_label),
            supportingText = stringResource(
                R.string.home_latest_repair_detail,
                it.reference,
                stringResource(it.issueType.labelRes)
            ),
            onClick = { onRepairSelected(it) },
            extra = { ActivityStatus(stringResource(it.status.labelRes), it.status.chipType) }
        )
    }
    report?.let {
        ListRowCard(
            icon = Icons.Filled.Warning,
            title = stringResource(R.string.home_street_report_label),
            supportingText = stringResource(
                R.string.home_street_report_detail,
                stringResource(it.category.labelRes),
                it.locationLabel
            ),
            onClick = { onStreetReportSelected(it) },
            extra = { ActivityStatus(stringResource(it.status.labelRes), StatusChipType.valueOf(it.status.name)) }
        )
    }
    rent?.let {
        ListRowCard(
            icon = Icons.Filled.Home,
            title = stringResource(R.string.home_next_rent_label),
            supportingText = stringResource(
                R.string.home_next_rent_detail,
                formatPence(it.amountPence),
                formatDate(it.dueDate)
            ),
            onClick = onRentSelected
        )
    }
}

/** The status chip under an activity row's text. */
@Composable
private fun ActivityStatus(text: String, type: StatusChipType) =
    StatusChip(text, type, Modifier.padding(top = 4.dp))

/** The tile icons from the mockup. */
private val HomeService.icon: ImageVector
    get() = when (this) {
        HomeService.FIND_PARKING -> Icons.Filled.DirectionsCar
        HomeService.PERMIT_ZONES -> Icons.Filled.LocalParking
        HomeService.REPORT_ISSUE -> Icons.Filled.Warning
        HomeService.CLEAN_AIR_ZONE -> Icons.Filled.Eco
        HomeService.REPORT_REPAIR -> Icons.Filled.Build
        HomeService.RENT_ACCOUNT -> Icons.Filled.Home
    }

/** The mockup draws these two icons in coral (accent); the rest are teal. */
private val HomeService.usesAccent: Boolean
    get() = this == HomeService.REPORT_ISSUE || this == HomeService.RENT_ACCOUNT

/** How long after Home opens before its search field can take focus. */
private const val FOCUS_DELAY_MILLIS = 300L

/** Screens shorter than this (landscape phones) don't show the bridge drawing. */
private val MinHeightForBridge = 480.dp

/** Height of the bridge drawing under the search field. */
private val BridgeHeight = 104.dp

private val previewRepair = RepairRequest(
    reference = "HR-2026-0004",
    room = Room.KITCHEN,
    issueType = IssueType.LEAK,
    description = "Water dripping under the sink.",
    appointmentPreference = AppointmentPreference.MORNING,
    createdDate = LocalDate.of(2026, 11, 20),
    status = RepairStatus.IN_PROGRESS
)

private val previewRent = UpcomingRentPayment(LocalDate.of(2027, 1, 1), 52_000)

@Composable
private fun HomePreview(state: HomeUiState, query: String = "", darkTheme: Boolean = false) {
    MobileApplicationTheme(darkTheme = darkTheme) {
        HomeScreen(state, query, {}, {}, {}, {}, {}, {}, {})
    }
}

/** As in the mockup: a named profile and a repair in progress. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeNamedPreview() =
    HomePreview(HomeUiState(isLoaded = true, firstName = "Sam", latestRepair = previewRepair, nextRentPayment = previewRent))

/** A guest: "Welcome" and the sign-in card, with no personal data. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeWelcomePreview() = HomePreview(HomeUiState(isLoaded = true, timeOfDay = TimeOfDay.EVENING, isGuest = true, showDemoNotice = true))

/** Searching for "rent" leaves one tile. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeSearchPreview() = HomePreview(
    HomeUiState(isLoaded = true, firstName = "Sam", services = listOf(HomeService.RENT_ACCOUNT), latestRepair = previewRepair),
    query = "rent"
)

/** A search with no matching tiles. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeNoResultsPreview() =
    HomePreview(HomeUiState(isLoaded = true, firstName = "Sam", services = emptyList()), query = "library")

/** Dark mode, afternoon. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun HomeDarkPreview() = HomePreview(
    HomeUiState(isLoaded = true, timeOfDay = TimeOfDay.AFTERNOON, firstName = "Sam", latestRepair = previewRepair),
    darkTheme = true
)

/** Large font (200%). */
@Preview(showBackground = true, heightDp = 1400, fontScale = 2f)
@Composable
private fun HomeLargeFontPreview() =
    HomePreview(HomeUiState(isLoaded = true, firstName = "Sam", latestRepair = previewRepair, nextRentPayment = previewRent))

/** Landscape phone. */
@Preview(showBackground = true, device = "spec:width=891dp,height=411dp,orientation=landscape")
@Composable
private fun HomeLandscapePreview() =
    HomePreview(HomeUiState(isLoaded = true, firstName = "Sam", latestRepair = previewRepair, nextRentPayment = previewRent))

/** Tablet. */
@Preview(showBackground = true, device = Devices.PIXEL_TABLET)
@Composable
private fun HomeTabletPreview() =
    HomePreview(HomeUiState(isLoaded = true, firstName = "Sam", latestRepair = previewRepair, nextRentPayment = previewRent))
