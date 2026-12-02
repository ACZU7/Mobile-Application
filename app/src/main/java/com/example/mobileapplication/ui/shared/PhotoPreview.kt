package com.example.mobileapplication.ui.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil.compose.SubcomposeAsyncImage
import com.example.mobileapplication.R

/** A bounded attachment preview with visible loading and unreadable-file states. */
@Composable
fun PhotoPreview(uri: String, description: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    var loaded by remember(uri) { mutableStateOf(false) }
    SubcomposeAsyncImage(
        model = uri, contentDescription = null, contentScale = contentScale,
        modifier = modifier.testTag(if (loaded) "photo-ready" else "photo-loading")
            .semantics(mergeDescendants = true) { contentDescription = description },
        onSuccess = { loaded = true },
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        },
        error = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.photo_unavailable), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
