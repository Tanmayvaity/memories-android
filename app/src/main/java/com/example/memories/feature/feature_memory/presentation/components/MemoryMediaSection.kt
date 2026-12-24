package com.example.memories.feature.feature_memory.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.video.videoFramePercent
import com.example.memories.R
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch

private const val MAX_MEDIA = 5
private val THUMBNAIL_SIZE = 56.dp
private val THUMBNAIL_GAP = 10.dp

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
    val filledSlots = media.keys.sorted()
    // Removed items stay here until the pager has moved away from them.
    var leavingMedia by remember { mutableStateOf(emptyMap<Int, UriType>()) }
    val shownMedia = leavingMedia + media
    val allSlots = (shownMedia.keys + downloadingSlots).sorted()
    val pagerState = rememberPagerState { allSlots.size }
    val scope = rememberCoroutineScope()
    var previousSlots by remember { mutableStateOf(filledSlots) }

    LaunchedEffect(filledSlots) {
        val newSlot = (filledSlots - previousSlots.toSet()).singleOrNull()
        previousSlots = filledSlots
        // Shows the item that was just added. When several arrive at once, the first one stays.
        if (newSlot != null) pagerState.animateScrollToPage(allSlots.indexOf(newSlot))
    }

    if (allSlots.isEmpty()) {
        AddFirstMediaBox(onClick = { onPick(0) }, modifier = modifier)
        return
    }

    // The pager only notices a removed last page when it is measured.
    val selectedIndex = pagerState.currentPage.coerceAtMost(allSlots.lastIndex)
    val selectedSlot = allSlots[selectedIndex]
    val stripState = rememberScrollState()
    val placeWidth = with(LocalDensity.current) { (THUMBNAIL_SIZE + THUMBNAIL_GAP).toPx() }

    LaunchedEffect(pagerState.targetPage) {
        // Keeps the item before it in view too, so there is always something to go back to.
        stripState.animateScrollTo(((pagerState.targetPage - 1) * placeWidth).toInt().coerceAtLeast(0))
    }

    fun removeItem(slot: Int, page: Int) {
        // A double tap would remove the next item too.
        if (leavingMedia.isNotEmpty()) return
        val item = media[slot] ?: return
        // Removed right away, so saving during the slide doesn't include it.
        onRemove(slot)
        if (allSlots.size == 1) return
        leavingMedia = leavingMedia + (slot to item)
        scope.launch {
            try {
                // Slides to the item before it, or to the next one if it was the first.
                pagerState.animateScrollToPage(if (page > 0) page - 1 else 1)
            } finally {
                leavingMedia = leavingMedia - slot
            }
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SelectedMedia(
            pagerState = pagerState,
            slots = allSlots,
            media = shownMedia,
            selectedSlot = selectedSlot,
            canChange = selectedSlot in media && selectedSlot !in downloadingSlots,
            onClick = { slot -> if (slot in media) onPreview(slot) },
            onChange = onPick,
            onRemove = { slot -> removeItem(slot, selectedIndex) },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(stripState)
                // Room for the ring around the selected thumbnail.
                .padding(4.dp)
                .selectionRing(
                    color = MaterialTheme.colorScheme.tertiary,
                    itemSize = THUMBNAIL_SIZE,
                    // Follows the finger while swiping.
                    offsetX = {
                        (pagerState.currentPage + pagerState.currentPageOffsetFraction) * placeWidth
                    },
                ),
            horizontalArrangement = Arrangement.spacedBy(THUMBNAIL_GAP),
        ) {
            allSlots.forEachIndexed { index, slot ->
                MediaThumbnail(
                    item = shownMedia[slot],
                    isSelected = index == selectedIndex,
                    isLoading = slot in downloadingSlots,
                    contentDescription = "Show item ${index + 1}",
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                )
            }
            if (allSlots.size < MAX_MEDIA) {
                // Always at the end. Slots only give the order, so they can go past MAX_MEDIA.
                AddMediaTile(onClick = { onPick(allSlots.last() + 1) })
            }
        }
    }
}

@Composable
private fun AddFirstMediaBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .dashedBorder(colors.outline, cornerRadius = 26.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_image),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = "Add photos or videos",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 9.dp, bottom = 4.dp),
        )
        Text(
            text = "Up to $MAX_MEDIA",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

/** The big item, with a page for each of [slots]. */
@Composable
private fun SelectedMedia(
    pagerState: PagerState,
    slots: List<Int>,
    media: Map<Int, UriType>,
    selectedSlot: Int,
    canChange: Boolean,
    onClick: (slot: Int) -> Unit,
    onChange: (slot: Int) -> Unit,
    onRemove: (slot: Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        HorizontalPager(
            state = pagerState,
            key = { page -> slots[page] },
            // Loads the items next to it, so that a swipe doesn't show an empty page.
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val slot = slots[page]
            // Fades when the item is changed in its place.
            Crossfade(targetState = media[slot], label = "changed_media") { item ->
                MediaPage(item = item, onClick = { onClick(slot) })
            }
        }
        // Nothing to change or remove while a new item is still downloading.
        if (selectedSlot in media) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MediaActionButton(onClick = { onChange(selectedSlot) }, enabled = canChange) {
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                MediaActionButton(onClick = { onRemove(selectedSlot) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Remove this media",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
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
            LoadingRing()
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

/** Dark see-through button that stays readable on any photo. */
@Composable
private fun MediaActionButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = Color.Black.copy(alpha = 0.6f),
        contentColor = Color.White,
    ) {
        Box(
            modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun MediaThumbnail(
    item: UriType?,
    isSelected: Boolean,
    isLoading: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(THUMBNAIL_SIZE)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.secondaryContainer)
            .semantics { selected = isSelected }
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading || item == null) {
            LoadingRing()
            return@Box
        }
        MediaImage(item = item, contentDescription = contentDescription)
        if (item.type?.isVideoFile() == true) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .padding(4.dp),
            )
        }
    }
}

@Composable
private fun AddMediaTile(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(THUMBNAIL_SIZE)
            .clip(RoundedCornerShape(16.dp))
            .dashedBorder(colors.outline, cornerRadius = 16.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add media",
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MediaImage(item: UriType, contentDescription: String) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(item.uri)
            .videoFramePercent(0.5)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun LoadingRing(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        color = MaterialTheme.colorScheme.tertiary,
        strokeWidth = 2.dp,
        modifier = modifier.size(20.dp),
    )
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
