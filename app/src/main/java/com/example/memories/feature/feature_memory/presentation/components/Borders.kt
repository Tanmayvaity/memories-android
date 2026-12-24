package com.example.memories.feature.feature_memory.presentation.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Dashed outline for things that can still be added. */
internal fun Modifier.dashedBorder(color: Color, cornerRadius: Dp): Modifier = drawWithContent {
    drawContent()
    val stroke = 1.dp.toPx()
    val dash = 4.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)))
    )
}

/** Ring just outside one 16dp rounded thumbnail in a row; [offsetX] is its distance from the start of the row. */
internal fun Modifier.selectionRing(
    color: Color,
    itemSize: Dp,
    offsetX: () -> Float,
): Modifier = drawBehind {
    val gap = 3.dp.toPx()
    val ringSize = itemSize.toPx() + gap * 2
    // x = 0 is always the left edge, but a right-to-left row starts at the right.
    val left = if (layoutDirection == LayoutDirection.Ltr) offsetX()
    else size.width - offsetX() - itemSize.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(left - gap, -gap),
        size = Size(ringSize, ringSize),
        cornerRadius = CornerRadius(19.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )
}
