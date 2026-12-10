package com.example.mobileapplication.ui.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


/** Small groups wrap without hiding attachments or requiring sideways scrolling. */
@Composable
fun WrappingRow(modifier: Modifier = Modifier, spacing: Dp = 12.dp, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val children = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        var x = 0; var y = 0; var rowHeight = 0
        val positions = children.map { child ->
            if (x > 0 && x + child.width > constraints.maxWidth) { x = 0; y += rowHeight + gap; rowHeight = 0 }
            val position = x to y
            x += child.width + gap
            rowHeight = maxOf(rowHeight, child.height)
            position
        }
        layout(constraints.maxWidth, (y + rowHeight).coerceIn(constraints.minHeight, constraints.maxHeight)) {
            children.zip(positions).forEach { (child, position) -> child.placeRelative(position.first, position.second) }
        }
    }
}
