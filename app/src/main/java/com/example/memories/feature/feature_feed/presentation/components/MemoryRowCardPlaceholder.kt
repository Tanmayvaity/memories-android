package com.example.memories.feature.feature_feed.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.ui.theme.MemoriesTheme

/** Stands in for a [MemoryRowCard] while the list loads. */
@Composable
fun MemoryRowCardPlaceholder(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(Modifier.size(88.dp), radius = 18.dp) // media
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                ShimmerBox(Modifier.fillMaxWidth(0.4f).height(11.dp)) // date
                ShimmerBox(Modifier.fillMaxWidth(0.85f).height(17.dp)) // title
                ShimmerBox(Modifier.fillMaxWidth(0.5f).height(12.dp)) // media count
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryRowCardPlaceholderPreview() {
    MemoriesTheme { MemoryRowCardPlaceholder() }
}
