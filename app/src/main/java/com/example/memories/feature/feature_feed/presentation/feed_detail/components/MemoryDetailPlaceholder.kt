package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.ui.theme.MemoriesTheme

/** Stands in for the memory's photo and text while it loads. */
@Composable
fun MemoryDetailPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        ShimmerBox(Modifier.fillMaxWidth().height(310.dp), radius = 0.dp) // photo
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ShimmerBox(Modifier.fillMaxWidth(0.4f).height(12.dp)) // date
            ShimmerBox(Modifier.fillMaxWidth(0.8f).height(30.dp)) // title
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { // tags
                ShimmerBox(Modifier.size(width = 76.dp, height = 30.dp), radius = 15.dp)
                ShimmerBox(Modifier.size(width = 92.dp, height = 30.dp), radius = 15.dp)
            }
            listOf(1f, 0.96f, 1f, 0.64f).forEach { width -> // text
                ShimmerBox(Modifier.fillMaxWidth(width).height(15.dp))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryDetailPlaceholderPreview() {
    MemoriesTheme { MemoryDetailPlaceholder() }
}
