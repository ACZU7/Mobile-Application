package com.example.mobileapplication

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule

/** The form is visible before the asynchronous council feed has enabled its picker. */
fun waitForPermitZones(ui: ComposeTestRule) {
    ui.waitUntil(45_000) {
        ui.onAllNodes(hasTestTag("permit_zone_select") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
    }
}
