package com.example.mobileapplication.ui.housing

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.mobileapplication.ui.shared.FullScreenPhoto
import com.example.mobileapplication.ui.streetissues.StreetPhoto
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.RepairRequest
import com.example.mobileapplication.data.model.RepairStatus
import com.example.mobileapplication.ui.shared.AppCard
import com.example.mobileapplication.ui.shared.StatusChipType
import com.example.mobileapplication.ui.theme.Dimens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField
import java.util.Locale

/**
 * A card listing the details of a [request] (room, problem, appointment, and so on).
 *
 * It is shared by the confirmation, progress and staff screens so all show the
 * details in the same way: a white card with a very light border, as in the spec.
 *
 * @param showPhotos False where the screen shows the photos itself, larger.
 */
@Composable
fun RepairDetailsCard(
    request: RepairRequest,
    modifier: Modifier = Modifier,
    showPhotos: Boolean = true
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)
        ) {
            DetailRow(R.string.housing_detail_room, stringResource(request.room.labelRes))
            DetailRow(R.string.housing_detail_issue, stringResource(request.issueType.labelRes))
            DetailRow(R.string.housing_detail_description, request.description)
            if (showPhotos && request.photoUris.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.housing_detail_photos),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RepairPhotoThumbnails(request.photoUris)
                }
            }
            DetailRow(
                R.string.housing_detail_appointment,
                stringResource(request.appointmentPreference.labelRes)
            )
            DetailRow(R.string.housing_detail_created, formatDate(request.createdDate))
        }
    }
}

/**
 * The photos attached to a repair, as a row of small thumbnails. Reuses the Streets photo
 * composable, so photos are loaded off the main thread and shown the right way up.
 * Used on the confirmation and progress screens. Tapping one opens it full screen.
 */
@Composable
fun RepairPhotoThumbnails(photos: List<String>, modifier: Modifier = Modifier) {
    // The photo open full screen, by its index; null when none is.
    var opened by rememberSaveable { mutableStateOf<Int?>(null) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.GroupSpacing),
        modifier = modifier.horizontalScroll(rememberScrollState())
    ) {
        photos.forEachIndexed { index, uri ->
            StreetPhoto(
                uri = uri,
                modifier = Modifier
                    .size(width = 96.dp, height = 72.dp)
                    .clickable(onClickLabel = stringResource(R.string.photo_open_full_screen)) { opened = index },
                description = stringResource(R.string.housing_photo_description, index + 1)
            )
        }
    }
    opened?.let { index ->
        photos.getOrNull(index)?.let { uri ->
            FullScreenPhoto(uri, stringResource(R.string.housing_photo_description, index + 1)) { opened = null }
        }
    }
}

/** One label/value pair, for example "Room" above "Kitchen". */
@Composable
private fun DetailRow(@StringRes labelRes: Int, value: String) {
    Column {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Which status-chip colours to use for this repair status. */
val RepairStatus.chipType: StatusChipType
    get() = when (this) {
        RepairStatus.SUBMITTED -> StatusChipType.SUBMITTED
        RepairStatus.APPOINTMENT_BOOKED -> StatusChipType.APPOINTMENT
        RepairStatus.IN_PROGRESS -> StatusChipType.IN_PROGRESS
        RepairStatus.COMPLETED -> StatusChipType.FIXED
    }

/** The month names, always three letters: "Sep", never "Sept" (which newer Java uses for the UK). */
private val shortMonths: Map<Long, String> =
    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        .mapIndexed { index, name -> (index + 1).toLong() to name }
        .toMap()

/** One date pattern for the whole app, for example "14 Sep 2026", whatever the phone's language. */
private val ukDateFormatter: DateTimeFormatter = DateTimeFormatterBuilder()
    .appendValue(ChronoField.DAY_OF_MONTH)
    .appendLiteral(' ')
    .appendText(ChronoField.MONTH_OF_YEAR, shortMonths)
    .appendLiteral(' ')
    .appendValue(ChronoField.YEAR, 4)
    .toFormatter(Locale.UK)

/** Formats a date the UK way, for example "22 Oct 2026". */
fun formatDate(date: LocalDate): String = date.format(ukDateFormatter)
