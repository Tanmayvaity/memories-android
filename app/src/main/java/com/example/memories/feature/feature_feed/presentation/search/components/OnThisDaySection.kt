package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.domain.model.MemoryWithMediaModel

@Composable
fun OnThisDaySection(
    onThisDayMemories: List<MemoryWithMediaModel>,
    onMemoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "On this day", modifier = Modifier.padding(horizontal = 20.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(onThisDayMemories, key = { it.memory.memoryId }) { item ->
                MemoryTile(
                    memoryItem = item,
                    onClick = { onMemoryClick(item.memory.memoryId) },
                    titleSize = 18.sp,
                    modifier = Modifier.size(width = 222.dp, height = 140.dp),
                )
            }
        }
    }
}
