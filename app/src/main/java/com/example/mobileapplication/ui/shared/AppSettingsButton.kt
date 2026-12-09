package com.example.mobileapplication.ui.shared

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R

@Composable
fun AppSettingsButton(onOpen: () -> Unit = {}) {
    val context = LocalContext.current
    SecondaryButton(stringResource(R.string.app_open_settings), onClick = {
        onOpen()
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
    })
}
