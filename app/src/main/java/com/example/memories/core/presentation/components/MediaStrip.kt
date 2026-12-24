package com.example.memories.core.presentation.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.video.videoFramePercent
import com.example.memories.R
import com.example.memories.core.domain.model.UriType
import kotlinx.coroutines.launch

private const val MAX_MEDIA = 5
private val THUMBNAIL_SIZE = 56.dp
private val THUMBNAIL_GAP = 10.dp

/**
 * The media a pager and its [MediaStrip] show. A slot is the key of an item in [media];
 * [slots] has them in page order, including the ones still downloading.
 */
class MediaPages(
    val pagerState: PagerState,
    val slots: List<Int>,
    val media: Map<Int, UriType>,
    val downloadingSlots: Set<Int>,
    /** Removes the item in a slot and slides to its neighbour. */
    val remove: (slot: Int) -> Unit,
) {
    // The pager only notices a removed last page when it is measured.
    val selectedIndex: Int get() = pagerState.currentPage.coerceIn(0, slots.lastIndex.coerceAtLeast(0))
    val selectedSlot: Int? get() = slots.getOrNull(selectedIndex)
}

@Composable
fun rememberMediaPages(
    media: Map<Int, UriType>,
    downloadingSlots: Set<Int>,
    onRemove: (slot: Int) -> Unit,
): MediaPages {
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

    fun removeItem(slot: Int) {
        // A double tap would remove the next item too.
        if (leavingMedia.isNotEmpty()) return
        val item = media[slot] ?: return
        // Removed right away, so saving during the slide doesn't include it.
        onRemove(slot)
        if (allSlots.size == 1) return
        val page = allSlots.indexOf(slot)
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

    return MediaPages(
        pagerState = pagerState,
        slots = allSlots,
        media = shownMedia,
        downloadingSlots = downloadingSlots,
        remove = ::removeItem,
    )
}

/**
 * Thumbnails of [pages] with a ring that follows the pager, and a + at the end.
 * [onAdd] gets the slot for the new item; [thumbnailModifier] changes how an item's image is drawn.
 */
@Composable
fun MediaStrip(
    pages: MediaPages,
    onAdd: (slot: Int) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailModifier: @Composable (slot: Int) -> Modifier = { Modifier },
) {
    val pagerState = pages.pagerState
    val scope = rememberCoroutineScope()
    val stripState = rememberScrollState()
    val placeWidth = with(LocalDensity.current) { (THUMBNAIL_SIZE + THUMBNAIL_GAP).toPx() }

    LaunchedEffect(pagerState.targetPage) {
        // Keeps the item before it in view too, so there is always something to go back to.
        stripState.animateScrollTo(((pagerState.targetPage - 1) * placeWidth).toInt().coerceAtLeast(0))
    }

    Row(
        modifier = modifier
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
        pages.slots.forEachIndexed { index, slot ->
            MediaThumbnail(
                item = pages.media[slot],
                isSelected = index == pages.selectedIndex,
                isLoading = slot in pages.downloadingSlots,
                contentDescription = "Show item ${index + 1}",
                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                imageModifier = thumbnailModifier(slot),
            )
        }
        if (pages.slots.size < MAX_MEDIA) {
            // Always at the end. Slots only give the order, so they can go past MAX_MEDIA.
            AddMediaTile(onClick = { onAdd((pages.slots.lastOrNull() ?: -1) + 1) })
        }
    }
}

/** Dashed box to add the first item; the caller sets its height. */
@Composable
fun AddFirstMediaBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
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

/** Change and ✕, on top of the big item. */
@Composable
fun MediaActions(
    onChange: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    canChange: Boolean = true,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MediaActionButton(onClick = onChange, enabled = canChange) {
            Text(
                text = "Change",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        MediaActionButton(onClick = onRemove) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Remove this media",
                modifier = Modifier.size(18.dp),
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
    imageModifier: Modifier,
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
        MediaImage(item = item, contentDescription = contentDescription, modifier = imageModifier)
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

/** A photo, or a frame from the middle of a video, cropped to fill its space. */
@Composable
fun MediaImage(item: UriType, contentDescription: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(item.uri)
            .videoFramePercent(0.5)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .then(modifier),
    )
}

@Composable
fun LoadingRing(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        color = MaterialTheme.colorScheme.tertiary,
        strokeWidth = 2.dp,
        modifier = modifier.size(20.dp),
    )
}
