package com.example.mobileapplication.ui.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobileapplication.ui.theme.Dimens
import com.example.mobileapplication.ui.theme.MobileApplicationTheme

/**
 * One row of a [MenuScreen].
 *
 * @property icon Decorative icon; the title says what the row is.
 * @property title Exactly the title of the screen the row opens.
 * @property description One short line about it.
 * @property onClick Called when the row is tapped.
 */
data class MenuItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val onClick: () -> Unit
)

/**
 * The first screen of a tab: the title, one short line, and a big row for each
 * service. Every tab should use it, so they all work the same way.
 *
 * For example, in the Parking graph:
 * ```
 * MenuScreen(
 *     title = stringResource(R.string.nav_parking),
 *     intro = stringResource(R.string.parking_menu_intro),
 *     items = listOf(MenuItem(Icons.Filled.DirectionsCar, "Find parking", "Car parks near you") { ... })
 * )
 * ```
 *
 * @param title The tab's name.
 * @param intro One short line under the title.
 * @param items The rows, in order.
 */
@Composable
fun MenuScreen(title: String, intro: String, items: List<MenuItem>, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        // A tab is opened from the bottom bar, so there is nothing to go back to.
        topBar = { TopBar(title = title, onBack = null) }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing),
                modifier = Modifier
                    .widthIn(max = Dimens.MaxContentWidth)
                    .fillMaxWidth()
                    .padding(Dimens.ScreenPadding)
            ) {
                Text(
                    text = intro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                items.forEach { item ->
                    ListRowCard(
                        icon = item.icon,
                        title = item.title,
                        supportingText = item.description,
                        onClick = item.onClick,
                        large = true
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuScreenPreview() {
    MobileApplicationTheme {
        MenuScreen(
            title = "Parking",
            intro = "What would you like to do?",
            items = listOf(
                MenuItem(Icons.Filled.DirectionsCar, "Find parking", "Car parks near you") {},
                MenuItem(Icons.Filled.LocalParking, "Permit zones", "Check a street and see your permit") {}
            )
        )
    }
}
