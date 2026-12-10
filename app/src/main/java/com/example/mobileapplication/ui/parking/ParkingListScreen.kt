package com.example.mobileapplication.ui.parking

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.CarPark
import com.example.mobileapplication.data.model.ParkingArea
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.extendedColors

/** Screen 3: local illustration, fixed sample pins and an overlaid results sheet. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ParkingListScreen(
    state: ParkingUiState,
    onBack: () -> Unit,
    onAreaSelected: (ParkingArea?) -> Unit,
    onClearFilters: () -> Unit,
    onFinderFilterSelected: (ParkingFinderFilter) -> Unit,
    onMapPinSelected: (String) -> Unit,
    onFiltersVisibleChanged: (Boolean) -> Unit,
    onFindLocation: () -> Unit,
    onDismissLocationMessage: () -> Unit,
    onOpenPermitZones: () -> Unit,
    onCarParkSelected: (String) -> Unit,
    onSearchChanged: (String) -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    val locatingDescription = stringResource(R.string.parking_location_finding)
    val focusManager = LocalFocusManager.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(stringResource(R.string.parking_title), onBack) }
    ) { padding ->
    BoxWithConstraints(Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface)) {
        val availableWidth = maxWidth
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
        val sheetHeight = if (compact || scrollPage) viewportHeight else contentHeight * 0.40f
        ParkingMap(
            carParks = state.filteredCarParks,
            highlightedId = state.highlightedCarParkId,
            userLocation = state.userLocation,
            onPinSelected = onMapPinSelected,
            attributionBottomPadding = if (compact) 0.dp else 24.dp,
            modifier = Modifier.fillMaxWidth(panelWidth).height(if (compact) contentHeight else contentHeight - sheetHeight + 24.dp)
        )
        Column(
            Modifier.align(if (compact) Alignment.TopStart else Alignment.TopCenter)
                .fillMaxWidth(panelWidth).widthIn(max = Dimens.MaxContentWidth).padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.GroupSpacing)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.searchQuery, onValueChange = onSearchChanged,
                    // On narrow screens (720×1280 and smaller) "Search car parks" doesn't fit beside the filter button.
                    label = { Text(stringResource(if (availableWidth < 320.dp) R.string.parking_search_hint_short else R.string.parking_search_hint),
                        maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(); if (scrollPage) scope.launch { pageScroll.animateScrollTo(with(density) { (contentHeight - sheetHeight).roundToPx() }) } }),
                    trailingIcon = { if (state.searchQuery.isNotEmpty()) IconButton(onClick = { onSearchChanged("") }) {
                        Icon(Icons.Default.Close, stringResource(R.string.parking_clear_search))
                    } },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    IconButton(onClick = { onFiltersVisibleChanged(true) }) {
                        Icon(Icons.Default.Tune, contentDescription = stringResource(R.string.parking_filter_settings), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ParkingFinderFilter.entries.forEach { filter ->
                    ParkingFilterChip(state.finderFilter == filter, stringResource(filter.labelRes), enabled = filter in state.availableFilters) { onFinderFilterSelected(filter) }
                }
            }
            if (scrollPage) {
                SecondaryButton(stringResource(R.string.parking_show_results), onClick = {
                    focusManager.clearFocus()
                    scope.launch { pageScroll.animateScrollTo(with(density) { (contentHeight - sheetHeight).roundToPx() }) }
                })
            }
            state.area?.let { area ->
                ParkingFilterChip(true, stringResource(area.labelRes)) { onAreaSelected(null) }
            }


        }
        val locating = state.locationStatus == LocationStatus.LOCATING
        FloatingActionButton(
            onClick = { if (!locating) onFindLocation() }, shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = Dimens.ScreenPadding + (if (compact) availableWidth / 2 else 0.dp),
                bottom = (if (compact) 0.dp else sheetHeight) + Dimens.CardSpacing).size(48.dp)
        ) {
            if (locating) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp, modifier = Modifier.size(20.dp)
                        .semantics { contentDescription = locatingDescription }
                )
            } else {
                Icon(Icons.Default.Navigation, contentDescription = stringResource(R.string.parking_location_action))
            }
        }
        ParkingResultsSheet(state, onClearFilters, onCarParkSelected, onOpenPermitZones, onRefresh, Modifier.align(if (compact) Alignment.BottomEnd else Alignment.BottomCenter).fillMaxWidth(panelWidth).height(sheetHeight))
    }
    }
    }
    }
    if (state.filtersVisible) {
        AlertDialog(
            onDismissRequest = { onFiltersVisibleChanged(false) },
            title = { Text(stringResource(R.string.parking_filter_settings)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.parking_filter_type), style = MaterialTheme.typography.titleSmall)
                    if (state.availableFilters.size < ParkingFinderFilter.entries.size) {
                        Text(stringResource(R.string.parking_live_coverage), style = MaterialTheme.typography.bodySmall)
                    }
                    com.example.mobileapplication.ui.shared.WrappingRow(Modifier.fillMaxWidth(), spacing = 6.dp) { ParkingFinderFilter.entries.forEach { filter ->
                        ParkingFilterChip(state.finderFilter == filter, stringResource(filter.labelRes), enabled = filter in state.availableFilters) { onFinderFilterSelected(filter) }
                    }
                    }
                    Text(stringResource(R.string.parking_filter_area), style = MaterialTheme.typography.titleSmall)
                    com.example.mobileapplication.ui.shared.WrappingRow(Modifier.fillMaxWidth(), spacing = 6.dp) {
                    ParkingFilterChip(state.area == null, stringResource(R.string.parking_all_areas)) { onAreaSelected(null) }
                    ParkingArea.entries.forEach { area -> ParkingFilterChip(state.area == area, stringResource(area.labelRes)) { onAreaSelected(area) } }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { onFiltersVisibleChanged(false) }) { Text(stringResource(R.string.parking_apply_filters)) } },
            dismissButton = { TextButton(onClick = onClearFilters) { Text(stringResource(R.string.parking_clear_filters)) } }
        )
    }
    state.locationMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onDismissLocationMessage,
            icon = { Icon(Icons.Default.LocationOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = {
                Text(stringResource(
                    if (message == LocationMessage.DENIED) R.string.parking_location_denied_title else R.string.parking_location_unavailable_title
                ))
            },
            text = {
                Text(stringResource(
                    if (message == LocationMessage.DENIED) R.string.parking_location_denied else R.string.parking_location_unavailable
                ))
            },
            dismissButton = { if (message == LocationMessage.DENIED) com.example.mobileapplication.ui.shared.AppSettingsButton(onOpen = onDismissLocationMessage) },
            confirmButton = { TextButton(onClick = onDismissLocationMessage) { Text(stringResource(R.string.parking_understood)) } }
        )
    }
}

@Composable
private fun ParkingFilterChip(selected: Boolean, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick, enabled = enabled, label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        shape = CircleShape, border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.extendedColors.chipNeutral, labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
private fun ParkingResultsSheet(
    state: ParkingUiState, onClearFilters: () -> Unit, onCarParkSelected: (String) -> Unit,
    onOpenPermitZones: () -> Unit, onRefresh: () -> Unit, modifier: Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(6.dp))
            Box(Modifier.size(width = 32.dp, height = 3.dp).background(MaterialTheme.colorScheme.outlineVariant, CircleShape))
            Column(Modifier.widthIn(max = Dimens.MaxContentWidth).fillMaxWidth().padding(horizontal = Dimens.ScreenPadding)) {
                val largeText = LocalDensity.current.fontScale > 1.3f
                if (largeText) ParkingHeading(state, Modifier.fillMaxWidth().padding(top = 4.dp, bottom = Dimens.GroupSpacing))
                else Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ParkingHeading(state, Modifier.weight(1f))
                    PermitZonesLink(onOpenPermitZones)
                }
                val sheetNotice = if (state.locationStatus == LocationStatus.SORTED_BY_DISTANCE) {
                    R.string.parking_sheet_sorted_notice
                } else {
                    R.string.parking_sheet_sample_notice
                }
                // Keyed rows keep the old first row in view when the order changes, which would hide the
                // nearest results above it. Scroll to the top once per new sort, not on every return to this screen.
                val listState = rememberLazyListState()
                var appliedSortVersion by rememberSaveable { mutableIntStateOf(state.distanceSortVersion) }
                LaunchedEffect(state.distanceSortVersion) {
                    if (state.distanceSortVersion != appliedSortVersion) {
                        listState.scrollToItem(0)
                        appliedSortVersion = state.distanceSortVersion
                    }
                }
                LazyColumn(modifier = Modifier.testTag("parking_results_list"), state = listState, contentPadding = PaddingValues(bottom = Dimens.GroupSpacing)) {
                    if (largeText) item { PermitZonesLink(onOpenPermitZones, Modifier.fillMaxWidth()) }
                    if (state.isEmpty) {
                        item {
                            Text(stringResource(R.string.parking_empty_title), style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.parking_empty_message), style = MaterialTheme.typography.bodySmall)
                            if (state.feedStatus != com.example.mobileapplication.data.repository.FeedStatus.SAMPLE &&
                                (state.finderFilter == ParkingFinderFilter.PARK_AND_RIDE || state.finderFilter == ParkingFinderFilter.EV_CHARGING)) {
                                Text(stringResource(R.string.parking_live_coverage), style = MaterialTheme.typography.bodySmall)
                            }
                            SecondaryButton(stringResource(R.string.parking_clear_filters), onClearFilters)
                        }
                    }
                    items(state.filteredCarParks, key = { it.id }) { carPark ->
                        ParkingResultRow(carPark, state.distanceMiles(carPark), state.userLocation != null) { onCarParkSelected(carPark.id) }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    item {
                if (state.feedStatus != com.example.mobileapplication.data.repository.FeedStatus.SAMPLE) {
                    TextButton(onClick = onRefresh, enabled = state.feedStatus != com.example.mobileapplication.data.repository.FeedStatus.LOADING) { Text(stringResource(R.string.parking_live_refresh)) }
                }
                Text(stringResource(if (state.feedStatus == com.example.mobileapplication.data.repository.FeedStatus.SAMPLE) sheetNotice else feedNotice(state.feedStatus)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))
                val postcodeNotice = when {
                    state.usingPostcode -> stringResource(R.string.parking_near_postcode, state.savedPostcode.orEmpty())
                    state.postcodeStatus == PostcodeStatus.LOADING -> stringResource(R.string.parking_postcode_loading)
                    state.postcodeStatus == PostcodeStatus.UNAVAILABLE -> stringResource(R.string.parking_postcode_unavailable)
                    state.userLocation != null -> stringResource(R.string.parking_near_device)
                    else -> stringResource(R.string.parking_add_postcode)
                }
                Text(postcodeNotice, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }
                }
            }
        }
    }
}

@Composable
private fun ParkingHeading(state: ParkingUiState, modifier: Modifier) {
    Text(stringResource(if (state.userLocation == null) R.string.parking_heading else R.string.parking_nearest),
        style = MaterialTheme.typography.titleSmall,
        modifier = modifier.testTag("parking_results_heading").semantics { heading() })
}

@Composable
private fun PermitZonesLink(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onOpen, modifier = modifier, contentPadding = PaddingValues(horizontal = Dimens.GroupSpacing)) {
        Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.permit_entry), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ParkingResultRow(carPark: CarPark, distanceMiles: Double, hasLocation: Boolean, onClick: () -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    val stacked = largeText || androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360
    val tariff = if (carPark.isReal) stringResource(R.string.parking_live_tariff_short) else stringResource(R.string.parking_row_price, carPark.sampleHourlyPrice)
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(vertical = Dimens.GroupSpacing), horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing), verticalAlignment = Alignment.CenterVertically) {
            if (!largeText) Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.extendedColors.chipNeutral, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.LocalParking, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            }
            Column(Modifier.weight(1f)) {
                Text(carPark.realName ?: stringResource(carPark.nameRes), style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(if (carPark.isReal && !hasLocation) stringResource(R.string.parking_live_distance_unknown) else if (carPark.isReal) if (distanceMiles < 0.1) stringResource(R.string.parking_distance_close) else stringResource(R.string.parking_live_row, distanceMiles) else stringResource(R.string.parking_row_summary, distanceMiles, carPark.sampleSpaces), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (stacked) Text(tariff, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!stacked) Text(tariff, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun ParkingSampleNotice() {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.extendedColors.surfaceTint) {
        Text(stringResource(R.string.parking_sample_notice), modifier = Modifier.padding(Dimens.CardSpacing), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun feedNotice(status: com.example.mobileapplication.data.repository.FeedStatus): Int = when (status) {
    com.example.mobileapplication.data.repository.FeedStatus.SAMPLE -> R.string.parking_static_map_notice
    com.example.mobileapplication.data.repository.FeedStatus.LOADING -> R.string.parking_live_loading
    com.example.mobileapplication.data.repository.FeedStatus.ONLINE -> R.string.parking_live_notice
    com.example.mobileapplication.data.repository.FeedStatus.CACHED -> R.string.parking_live_cached
    com.example.mobileapplication.data.repository.FeedStatus.ERROR -> R.string.parking_live_error
}
