package com.example.mobileapplication.ui.shared

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.mobileapplication.R

/**
 * The outlined "Sign out" button, used on Profile and the staff Account tab. It asks
 * "Are you sure?" first, so nobody signs out by accident.
 *
 * @param onSignOut Called only after the user confirms.
 */
@Composable
fun SignOutButton(onSignOut: () -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    SecondaryButton(
        text = stringResource(R.string.profile_sign_out),
        onClick = { asking = true },
        icon = Icons.AutoMirrored.Filled.Logout
    )
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            title = { Text(stringResource(R.string.sign_out_dialog_title)) },
            text = { Text(stringResource(R.string.sign_out_dialog_body)) },
            confirmButton = {
                TextButton(onClick = {
                    asking = false
                    onSignOut()
                }) { Text(stringResource(R.string.sign_out_dialog_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) { Text(stringResource(R.string.sign_out_dialog_cancel)) }
            }
        )
    }
}
