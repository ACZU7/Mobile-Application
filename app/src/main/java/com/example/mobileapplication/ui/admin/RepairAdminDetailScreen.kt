package com.example.mobileapplication.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.RepairRequest
import com.example.mobileapplication.data.model.RepairStatus
import com.example.mobileapplication.data.repository.RepairRepository
import com.example.mobileapplication.ui.dashboard.ChoiceMenu
import com.example.mobileapplication.ui.housing.RepairDetailsCard
import com.example.mobileapplication.ui.housing.chipType
import com.example.mobileapplication.ui.shared.AppCard
import com.example.mobileapplication.ui.shared.PhotoPreview
import com.example.mobileapplication.ui.shared.FullScreenPhoto
import androidx.compose.foundation.clickable
import com.example.mobileapplication.ui.shared.StatusChip
import com.example.mobileapplication.ui.shared.TopBar
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme

/**
 * One repair request, opened from the admin Repairs tab: its photos, its details,
 * and "Change status" with Update.
 *
 * Stateless: it draws the request with [reference] from [state] and reports actions.
 */
@Composable
fun RepairAdminDetailScreen(
    reference: String,
    state: RepairAdminUiState,
    onRetry: () -> Unit,
    onUpdateStatus: (RepairStatus) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val request = state.allRequests.find { it.reference == reference }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(title = stringResource(R.string.admin_repair_title), onBack = onBack) }
    ) { padding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
                modifier = Modifier
                    .widthIn(max = Dimens.MaxContentWidth)
                    .fillMaxWidth()
                    .padding(Dimens.ScreenPadding)
            ) {
                when {
                    request != null -> RepairContent(request, state, onUpdateStatus)
                    state.isLoading || state.loadFailed -> LoadMessages(state, onRetry, Modifier.fillMaxWidth())
                    else -> Text(stringResource(R.string.admin_repair_missing))
                }
            }
        }
    }
}

@Composable
private fun RepairContent(request: RepairRequest, state: RepairAdminUiState, onUpdateStatus: (RepairStatus) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = request.reference,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        StatusChip(stringResource(request.status.labelRes), request.status.chipType)
    }
    if (request.photoUris.isEmpty()) {
        Text(
            text = stringResource(R.string.admin_repair_no_photos),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    // The photo open full screen, by its index; null when none is.
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    request.photoUris.forEachIndexed { index, uri ->
        PhotoPreview(
            uri = uri,
            description = stringResource(R.string.housing_photo_description, index + 1),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = stringResource(R.string.photo_open_full_screen)) { opened = index }
        )
    }
    opened?.let { index ->
        request.photoUris.getOrNull(index)?.let { uri ->
            FullScreenPhoto(uri, stringResource(R.string.housing_photo_description, index + 1)) { opened = null }
        }
    }
    RepairDetailsCard(request, showPhotos = false)
    StatusCard(
        request = request,
        state = state,
        onUpdate = onUpdateStatus
    )
}

/** "Change status": a dropdown, the Update button, and whether the change was saved. */
@Composable
private fun StatusCard(request: RepairRequest, state: RepairAdminUiState, onUpdate: (RepairStatus) -> Unit) {
    var next by rememberSaveable(request.reference, request.status) { mutableStateOf(request.status.name) }
    val enabled = state.savingReference == null
    AppCard {
        Column(Modifier.padding(Dimens.ScreenPadding), verticalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
            Text(
                text = stringResource(R.string.admin_repairs_change_status),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.semantics { heading() }
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing)) {
                Box(Modifier.weight(1f)) {
                    ChoiceMenu(
                        label = stringResource(RepairStatus.valueOf(next).labelRes),
                        choices = RepairStatus.entries.map { it.name to stringResource(it.labelRes) },
                        enabled = enabled
                    ) { next = it!! }
                }
                Button(onClick = { onUpdate(RepairStatus.valueOf(next)) }, enabled = enabled && next != request.status.name) {
                    Text(
                        stringResource(
                            if (state.savingReference == request.reference) R.string.admin_repairs_saving else R.string.admin_repairs_update
                        )
                    )
                }
            }
            Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                if (state.saveFailed) {
                    Text(stringResource(R.string.admin_repairs_save_error), color = MaterialTheme.colorScheme.error)
                } else if (state.saved) {
                    Text(stringResource(R.string.admin_repairs_saved), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun DetailPreview(state: RepairAdminUiState, darkTheme: Boolean = false) {
    MobileApplicationTheme(darkTheme = darkTheme) {
        RepairAdminDetailScreen(RepairRepository.sampleRequests().first().reference, state, {}, {}, {})
    }
}

private val previewState = RepairAdminUiState(isLoading = false, allRequests = RepairRepository.sampleRequests())

/** A request without photos. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RepairAdminDetailPreview() = DetailPreview(previewState)

/** After a status change was saved, in dark mode. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RepairAdminDetailSavedDarkPreview() = DetailPreview(previewState.copy(saved = true), darkTheme = true)

/** A status change could not be saved. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RepairAdminDetailErrorPreview() = DetailPreview(previewState.copy(saveFailed = true))
