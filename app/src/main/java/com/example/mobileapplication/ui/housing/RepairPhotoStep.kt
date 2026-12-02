package com.example.mobileapplication.ui.housing

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.ui.shared.PhotoPreview
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.shared.SecondaryButton
import com.example.mobileapplication.ui.theme.Dimens

/** Optional photo step, using the same private capture/import flow as street reports. */
@Composable
fun RepairPhotoStep(imageUri: String?, onAdd: () -> Unit, onRemove: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing)) {
        Text(stringResource(R.string.housing_photos_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.housing_photos_subtitle), style = MaterialTheme.typography.bodyMedium)
        if (imageUri != null) {
            PhotoPreview(uri = imageUri, description = stringResource(R.string.housing_photo_description),
                modifier = Modifier.fillMaxWidth().height(Dimens.ButtonHeight * 4))
            SecondaryButton(stringResource(R.string.housing_photo_remove), onRemove)
        } else {
            SecondaryButton(stringResource(R.string.housing_photo_add), onAdd)
        }
        Text(stringResource(R.string.housing_photos_skip_hint), style = MaterialTheme.typography.bodySmall)
    }
}
