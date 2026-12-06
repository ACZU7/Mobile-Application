package com.example.mobileapplication.ui.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileapplication.R
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import com.example.mobileapplication.ui.theme.extendedColors

/**
 * Shown to guests in place of personal data: "Sign in to see your repairs and
 * rent" with a Sign in button.
 *
 * @param message Says what signing in is for, if it isn't repairs and rent.
 */
@Composable
fun SignInCard(
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.guest_sign_in_title)
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.extendedColors.surfaceTint,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
            modifier = Modifier.padding(Dimens.ScreenPadding)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(Dimens.CardSpacing))
                Text(message, style = MaterialTheme.typography.titleMedium)
            }
            TealButton(text = stringResource(R.string.login_sign_in), onClick = onSignIn)
        }
    }
}

/** A whole screen holding only the [SignInCard], for pages guests may not see (such as My repairs and Rent account). */
@Composable
fun SignInRequiredScreen(
    title: String,
    onSignIn: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.guest_sign_in_title)
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { TopBar(title = title, onBack = onBack) }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            SignInCard(
                onSignIn = onSignIn,
                message = message,
                modifier = Modifier
                    .widthIn(max = Dimens.MaxContentWidth)
                    .padding(Dimens.ScreenPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInRequiredPreview() {
    MobileApplicationTheme { SignInRequiredScreen("My repairs", onSignIn = {}, onBack = {}) }
}
