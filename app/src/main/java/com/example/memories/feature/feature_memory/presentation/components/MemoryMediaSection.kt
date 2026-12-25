package com.example.memories.feature.feature_memory.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.AddFirstMediaBox
import com.example.memories.core.presentation.components.MediaActions
import com.example.memories.core.presentation.components.MediaImage
import com.example.memories.core.presentation.components.MediaPages
import com.example.memories.core.presentation.components.MediaStrip
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.core.presentation.components.rememberMediaPages
import com.example.memories.ui.theme.MemoriesTheme

/**
 * The media of a memory: one big item with thumbnails below, or a box to add the first one.
 * Every callback gets the slot of the item, which is its key in [media]. [onPick] is called for
 * an empty slot to add an item, and for a filled one to change it.
 */
@Composable
fun MemoryMediaSection(
    media: Map<Int, UriType>,
    downloadingSlots: Set<Int>,
    onPick: (slot: Int) -> Unit,
    onRemove: (slot: Int) -> Unit,
    onPreview: (slot: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = rememberMediaPages(media, downloadingSlots, onRemove)

    if (pages.slots.isEmpty()) {
        AddFirstMediaBox(onClick = { onPick(0) }, modifier = modifier.height(132.dp))
        return
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SelectedMedia(
            pages = pages,
            canChange = { slot -> slot in media && slot !in downloadingSlots },
            onClick = { slot -> if (slot in media) onPreview(slot) },
            onChange = onPick,
        )
        MediaStrip(pages = pages, onAdd = onPick)
    }
}

/** The big item, with a page for each slot. */
@Composable
private fun SelectedMedia(
    pages: MediaPages,
    canChange: (slot: Int) -> Boolean,
    onClick: (slot: Int) -> Unit,
    onChange: (slot: Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        HorizontalPager(
            state = pages.pagerState,
            key = { page -> pages.slots[page] },
            // Loads the items next to it, so that a swipe doesn't show an empty page.
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val slot = pages.slots[page]
            // Fades when the item is changed in its place.
            Crossfade(targetState = pages.media[slot], label = "changed_media") { item ->
                MediaPage(item = item, onClick = { onClick(slot) })
            }
        }
        val selectedSlot = pages.selectedSlot
        // Nothing to change or remove while a new item is still downloading.
        if (selectedSlot != null && selectedSlot in pages.media) {
            MediaActions(
                onChange = { onChange(selectedSlot) },
                onRemove = { pages.remove(selectedSlot) },
                canChange = canChange(selectedSlot),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }
    }
}

@Composable
private fun MediaPage(item: UriType?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = item != null, onClickLabel = "Open full screen", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (item == null) {
            ShimmerBox(Modifier.fillMaxSize(), radius = 0.dp)
            return@Box
        }
        val isVideo = item.type?.isVideoFile() == true
        MediaImage(item = item, contentDescription = if (isVideo) "Video" else "Photo")
        if (isVideo) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier
                    .size(60.dp)
                    .background(Color.White.copy(alpha = 0.92f), CircleShape)
                    .padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryMediaSectionPreview() {
    MemoriesTheme {
        MemoryMediaSection(
            media = mapOf(0 to UriType("", Type.IMAGE_JPG), 1 to UriType("", Type.VIDEO_MP4)),
            downloadingSlots = setOf(2),
            onPick = {},
            onRemove = {},
            onPreview = {},
        )
    }
}
