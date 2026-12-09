package com.example.mobileapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.mobileapplication.data.model.Role
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class StaffParkingRemovalUiTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(SignedInRule(Role.ADMIN)).around(ui)

    @Test fun staffHaveFourTabsAndNoParkingEditor() {
        ui.waitUntil(10_000) { ui.onAllNodes(hasText("Reports") and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
        listOf("Reports", "Repairs", "Analytics", "Account").forEach {
            ui.onNode(hasText(it) and isSelectable()).assertExists()
        }
        ui.onAllNodes(hasText("Parking") and isSelectable()).assertCountEquals(0)
        ui.onAllNodesWithText("Edit sample").assertCountEquals(0)
    }
}
