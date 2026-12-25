package com.example.memories.feature.feature_feed.presentation.feed.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.ui.theme.MemoriesTheme

/** Stands in for a [MemoryItemCard] while the list loads. */
@Composable
fun MemoryItemCardPlaceholder(modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            ShimmerBox(Modifier.fillMaxWidth().height(220.dp), radius = 22.dp) // media
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShimmerBox(Modifier.fillMaxWidth(0.6f).height(22.dp)) // title
                ShimmerBox(Modifier.fillMaxWidth().height(14.dp)) // text
                ShimmerBox(Modifier.fillMaxWidth(0.8f).height(14.dp))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryItemCardPlaceholderPreview() {
    MemoriesTheme { MemoryItemCardPlaceholder() }
}
