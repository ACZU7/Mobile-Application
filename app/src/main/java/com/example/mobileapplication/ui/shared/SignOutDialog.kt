package com.example.mobileapplication.ui.shared

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R

@Composable
fun SignOutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sign_out_confirm_title)) },
        text = { Text(stringResource(R.string.profile_sign_out_retention)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.sign_out_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.parking_cancel)) } })
}
