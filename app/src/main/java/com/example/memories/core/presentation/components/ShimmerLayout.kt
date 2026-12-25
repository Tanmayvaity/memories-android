package com.example.memories.core.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** Moving gradient drawn behind the content. */
@Composable
fun Modifier.shimmerEffect(): Modifier {
    val base = MaterialTheme.colorScheme.outlineVariant
    val highlight = MaterialTheme.colorScheme.secondaryContainer
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1100, easing = LinearEasing)),
        label = "shimmer_animation"
    )
    return drawBehind {
        // Read progress only in here, or every placeholder recomposes on every frame.
        val startX = progress * size.width
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(base, highlight, base),
                start = Offset(startX, 0f),
                end = Offset(startX + size.width, size.height)
            )
        )
    }
}

/** Covers the content with a shimmer of the same size. */
@Composable
fun Modifier.shimmerWhile(isLoading: Boolean): Modifier =
    if (!isLoading) this
    else clip(RoundedCornerShape(8.dp))
        .shimmerEffect()
        .drawWithContent {} // draws nothing, so the outdated text stays hidden
        .clearAndSetSemantics {}

/** One shimmering block; the caller sets its size. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, radius: Dp = 8.dp) {
    Box(modifier.clip(RoundedCornerShape(radius)).shimmerEffect())
}

/** A line of shimmering chips. */
@Composable
fun ShimmerChips(chipHeight: Dp, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(72.dp, 92.dp, 64.dp).forEach { width ->
            ShimmerBox(Modifier.size(width, chipHeight), radius = chipHeight / 2)
        }
    }
}

@PreviewLightDark
@Composable
private fun ShimmerBoxPreview() {
    MemoriesTheme {
        Column(Modifier.padding(16.dp)) {
            ShimmerBox(Modifier.fillMaxWidth().height(120.dp), radius = 22.dp)
            ShimmerChips(chipHeight = 36.dp, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
