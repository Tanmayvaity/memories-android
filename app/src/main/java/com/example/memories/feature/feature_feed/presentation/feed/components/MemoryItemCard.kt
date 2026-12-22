package com.example.memories.feature.feature_feed.presentation.feed.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.exoplayer.ExoPlayer
import com.example.memories.R
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.SyncStatus
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.MenuItem
import com.example.memories.core.presentation.components.ActionSelectorBottomSheet
import com.example.memories.core.presentation.components.MediaPager
import com.example.memories.core.util.formatTime
import com.example.memories.core.util.isSameDayAs
import com.example.memories.feature.feature_remote_sync.navigation.IS_REMOTE_SYNC_ENABLED
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch

private const val MAX_VISIBLE_TAGS = 2

/** @param headerDay the day header this card sits under; the memory's own date is hidden when it matches. */
@Composable
fun MemoryItemCard(
    modifier: Modifier = Modifier,
    memoryItem: MemoryWithMediaModel = MemoryWithMediaModel(),
    onClick: () -> Unit = {},
    onFavouriteButtonClick: () -> Unit = {},
    onHideButtonClick: () -> Unit = {},
    onDeleteButtonClick: () -> Unit = {},
    headerDay: Long? = null,
    isPlayerActive: Boolean = false,
    player: ExoPlayer? = null
) {
    val memory = memoryItem.memory
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            if (memoryItem.mediaList.isNotEmpty()) {
                MemoryMedia(
                    media = memoryItem.mediaList,
                    isPlayerActive = isPlayerActive,
                    player = player,
                )
            }
            Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 12.dp)) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    MetaRow(
                        text = listOfNotNull(
                            memory.memoryForTimeStamp
                                ?.takeUnless { headerDay != null && it.isSameDayAs(headerDay) }
                                ?.formatTime(format = "dd MMM yyyy"),
                            memoryItem.mediaList.countLabel(),
                        ).joinToString(" · "),
                        syncStatus = memory.syncStatus,
                    )
                    Text(
                        text = memory.title,
                        fontFamily = Fraunces,
                        fontSize = 21.sp,
                        lineHeight = 26.sp,
                        letterSpacing = 0.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (memory.content.isNotBlank()) {
                        Text(
                            text = memory.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            lineHeight = 21.sp,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
                MemoryCardFooter(
                    memoryItem = memoryItem,
                    onFavouriteClick = onFavouriteButtonClick,
                    onHideClick = onHideButtonClick,
                    onDeleteClick = onDeleteButtonClick,
                )
            }
        }
    }
}

/** Last line of a memory card: tags on the left, favourite and ⋮ buttons on the right. */
@Composable
fun MemoryCardFooter(
    memoryItem: MemoryWithMediaModel,
    onFavouriteClick: () -> Unit,
    onHideClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val memory = memoryItem.memory
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        TagChips(tags = memoryItem.tagsList, modifier = Modifier.weight(1f))
        MemoryCardActions(
            title = memory.title,
            isFavourite = memory.favourite,
            isHidden = memory.hidden,
            onFavouriteClick = onFavouriteClick,
            onHideClick = onHideClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

@Composable
private fun MemoryMedia(
    media: List<MediaModel>,
    isPlayerActive: Boolean,
    player: ExoPlayer?,
) {
    MediaPager(
        uris = media.map { UriType(it.uri, it.type) },
        modifier = Modifier.clip(RoundedCornerShape(22.dp)),
        pagerHeight = 220.dp,
        imageContentScale = ContentScale.Crop,
        showPlayerController = true,
        autoShowPlayerController = false,
        fillVideo = true,
        player = player,
        isActive = isPlayerActive
    )
}

/** Small line above the title: date and media count, plus a badge when the memory failed to sync. */
@Composable
private fun MetaRow(text: String, syncStatus: SyncStatus) {
    // Pending and synced memories show nothing; the base flavor has no remote sync.
    val syncFailed = IS_REMOTE_SYNC_ENABLED && syncStatus == SyncStatus.SYNC_FAILED
    if (text.isEmpty() && !syncFailed) return

    Row(
        modifier = Modifier.padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (text.isNotEmpty()) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        if (syncFailed) SyncFailedBadge()
    }
}

@Composable
private fun SyncFailedBadge() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = "Sync failed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

/** "3 photos · 1 video", or null when there is no media. */
fun List<MediaModel>.countLabel(): String? {
    if (isEmpty()) return null
    val videos = count { it.type.isVideoFile() }
    val photos = size - videos
    return listOfNotNull(
        if (photos > 0) "$photos ${if (photos == 1) "photo" else "photos"}" else null,
        if (videos > 0) "$videos ${if (videos == 1) "video" else "videos"}" else null,
    ).joinToString(" · ")
}

/** Favourite toggle plus the ⋮ button that opens the Hide/Delete sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemoryCardActions(
    title: String,
    isFavourite: Boolean,
    isHidden: Boolean,
    onFavouriteClick: () -> Unit,
    onHideClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var showOptions by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    // Let the sheet animate away before running the action (delete opens a dialog).
    fun dismissThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            showOptions = false
            action()
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onFavouriteClick) {
            Icon(
                imageVector = if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
                tint = if (isFavourite) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(onClick = { showOptions = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }

    if (showOptions) {
        ActionSelectorBottomSheet(
            sheetState = sheetState,
            sheetTitle = title,
            onDismiss = { showOptions = false },
            items = listOf(
                MenuItem(
                    title = if (isHidden) "Unhide" else "Hide",
                    content = if (isHidden) "Show this memory in your feed again"
                    else "Move this memory to Hidden memories",
                    icon = if (isHidden) R.drawable.ic_not_hidden else R.drawable.ic_hidden,
                    onClick = { dismissThen(onHideClick) },
                ),
                MenuItem(
                    title = "Delete",
                    content = "Permanently remove this memory and its media",
                    icon = R.drawable.ic_delete,
                    isDestructive = true,
                    onClick = { dismissThen(onDeleteClick) },
                ),
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagChips(
    tags: List<TagModel>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tags.take(MAX_VISIBLE_TAGS).forEachIndexed { index, tag ->
            TagChip(text = "#${tag.label}", highlighted = index == 0)
        }
        if (tags.size > MAX_VISIBLE_TAGS) {
            TagChip(text = "+${tags.size - MAX_VISIBLE_TAGS}")
        }
    }
}

@Composable
private fun TagChip(text: String, highlighted: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (highlighted) colors.tertiaryContainer else colors.secondaryContainer,
        contentColor = if (highlighted) colors.onTertiaryContainer else colors.onSecondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

@PreviewLightDark
@Composable
fun MemoryItemCardPreview() {
    MemoriesTheme {
        MemoryItemCard(
            memoryItem = MemoryWithMediaModel(
                memory = MemoryModel(
                    title = "Trip to the Hills",
                    content = "A peaceful day in the mountains 🌄 Fog rolled in by noon and we waited it out with chai.",
                    memoryForTimeStamp = 0L,
                    favourite = true,
                ),
                tagsList = listOf(
                    TagModel(label = "travel"),
                    TagModel(label = "outdoors"),
                    TagModel(label = "family"),
                    TagModel(label = "monsoon"),
                ),
            )
        )
    }
}

@PreviewLightDark
@Composable
fun MemoryItemCardWithMediaPreview() {
    MemoriesTheme {
        MemoryItemCard(
            memoryItem = MemoryWithMediaModel(
                memory = MemoryModel(
                    title = "Trip to the Hills",
                    content = "A peaceful day in the mountains 🌄",
                    memoryForTimeStamp = 0L
                ),
                mediaList = listOf(
                    MediaModel(
                        uri = "android.resource://com.example.memories/drawable/ic_launcher_background",
                        memoryId = "",
                    )
                ),
            )
        )
    }
}
