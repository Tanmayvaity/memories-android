package com.example.memories.feature.feature_camera.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.PaperText
import java.util.Locale

// See-through, because the 16:9 preview runs behind the controls
internal val ScrimColor = Ink.copy(alpha = 0.5f)
internal val ControlColor = PaperText.copy(alpha = 0.12f).compositeOver(ScrimColor)

/** Splits the preview into thirds with two vertical and two horizontal lines. */
@Composable
fun GridLines(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val color = Color.White.copy(alpha = 0.4f)
        val stroke = 1.dp.toPx()
        for (i in 1..2) {
            val x = size.width * i / 3
            val y = size.height * i / 3
            drawLine(color, Offset(x, 0f), Offset(x, size.height), stroke)
            drawLine(color, Offset(0f, y), Offset(size.width, y), stroke)
        }
    }
}

/** Zoom steps this camera can reach; hidden when it only has one. */
@Composable
fun ZoomSelector(
    zoomRange: ClosedFloatingPointRange<Float>,
    zoomRatio: Float,
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = zoomSteps(zoomRange)
    if (steps.size < 2) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { step ->
            val isSelected = step == zoomRatio
            val label = zoomLabel(step)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PaperText else ScrimColor)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onZoomChange(step) }
                    )
                    .semantics { contentDescription = "Zoom $label" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isSelected) "${label}x" else label,
                    color = if (isSelected) Ink else PaperText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
        }
    }
}

/** The widest zoom when the camera goes below 1x, then 1x, then 2x. */
internal fun zoomSteps(zoomRange: ClosedFloatingPointRange<Float>): List<Float> = listOfNotNull(
    zoomRange.start.takeIf { it < 1f },
    1f,
    2f.takeIf { it <= zoomRange.endInclusive }
)

/** 0.5 -> ".5", 1.0 -> "1". */
internal fun zoomLabel(ratio: Float): String =
    String.format(Locale.ENGLISH, "%.1f", ratio).removePrefix("0").removeSuffix(".0")

@Composable
fun TimerCountdown(
    secondsLeft: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(132.dp)
                .background(Ink.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = secondsLeft.toString(),
                color = PaperText,
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 64.sp,
                lineHeight = 64.sp
            )
        }
        Text(
            text = "Hold still",
            color = PaperText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .background(Ink.copy(alpha = 0.6f), CircleShape)
                .padding(horizontal = 15.dp, vertical = 7.dp)
        )
    }
}
