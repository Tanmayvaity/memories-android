package com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components

import android.os.Build
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.video.videoFramePercent
import com.example.memories.R
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.LoadingRing
import com.example.memories.core.presentation.components.MediaActions
import com.example.memories.core.presentation.components.MediaPages
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.AdjustState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** The media being edited, one page per slot: photos with their edits applied, videos playing. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun EditMediaPager(
    pages: MediaPages,
    adjustStates: Map<Int, AdjustState>,
    showCropFrame: Boolean,
    onChange: (slot: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pages.pagerState,
        key = { page -> pages.slots[page] },
        beyondViewportPageCount = 1,
        modifier = modifier,
    ) { page ->
        val slot = pages.slots[page]
        val item = pages.media[slot]
        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingRing()
            }
            return@HorizontalPager
        }
        val actions: @Composable BoxScope.() -> Unit = {
            MediaActions(
                onChange = { onChange(slot) },
                onRemove = { pages.remove(slot) },
                canChange = slot !in pages.downloadingSlots,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }
        // A changed item starts over: its size isn't known until it has loaded.
        key(item.uri) {
            if (item.type?.isVideoFile() == true) {
                EditVideo(
                    item = item,
                    isPlaying = page == pages.pagerState.settledPage,
                    overlay = actions,
                )
            } else {
                EditPhoto(
                    item = item,
                    adjustState = adjustStates[slot],
                    showCropFrame = showCropFrame,
                    overlay = actions,
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun EditPhoto(
    item: UriType,
    adjustState: AdjustState?,
    showCropFrame: Boolean,
    overlay: @Composable BoxScope.() -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = adjustState?.rotationDegrees ?: 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "rotation",
    )
    // Width divided by height, known once the photo has loaded.
    var aspectRatio by remember { mutableStateOf<Float?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val area = DpSize(maxWidth, maxHeight)
        val ratio = aspectRatio
        val upright = if (ratio == null) area else fitSize(area, ratio)
        // The size before rotating that fits once the photo lies on its side.
        val sideways = if (ratio == null) area else fitSize(DpSize(area.height, area.width), ratio)
        // 0 when upright, 1 when on its side, in between while it turns.
        val turn = abs(sin(rotation * PI / 180)).toFloat()
        val photoSize = lerp(upright, sideways, turn)
        val shownSize = lerp(upright, DpSize(sideways.height, sideways.width), turn)
        val shape = RoundedCornerShape(if (showCropFrame) 4.dp else 22.dp)

        AsyncImage(
            model = rememberMediaRequest(item),
            contentDescription = "Photo being edited",
            contentScale = ContentScale.Fit,
            onSuccess = { state ->
                val size = state.painter.intrinsicSize
                if (size.width > 0 && size.height > 0) aspectRatio = size.width / size.height
            },
            modifier = Modifier
                // Larger than the area while it lies on its side.
                .requiredSize(photoSize)
                .rotate(rotation)
                .clip(shape)
                .shader(
                    // Some filters would color the empty space before the photo is there.
                    if (ratio == null) null else adjustState?.shaderStep?.shaderCode
                ),
        )
        if (showCropFrame) {
            Box(Modifier.size(shownSize).drawBehind { drawCropFrame() })
        } else {
            MediaOverlay(shownSize, overlay)
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun EditVideo(
    item: UriType,
    isPlaying: Boolean,
    overlay: @Composable BoxScope.() -> Unit,
) {
    var aspectRatio by remember { mutableStateOf<Float?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val area = DpSize(maxWidth, maxHeight)
        val videoSize = aspectRatio?.let { fitSize(area, it) } ?: area
        Box(modifier = Modifier.size(videoSize).clip(RoundedCornerShape(22.dp))) {
            // Stays below the player, which is see-through until its first frame.
            AsyncImage(
                model = rememberMediaRequest(item),
                contentDescription = "Video",
                contentScale = ContentScale.Fit,
                onSuccess = { state ->
                    val size = state.painter.intrinsicSize
                    if (size.width > 0 && size.height > 0) aspectRatio = size.width / size.height
                },
                modifier = Modifier.fillMaxSize(),
            )
            if (isPlaying) {
                VideoPlayerView(
                    uri = item.uri.orEmpty(),
                    onAspectRatio = { aspectRatio = it },
                )
            }
        }
        MediaOverlay(videoSize, overlay)
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoPlayerView(uri: String, onAspectRatio: (Float) -> Unit) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            playWhenReady = true
            prepare()
        }
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width == 0 || videoSize.height == 0) return
                onAspectRatio(videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height)
            }
        }
        player.addListener(listener)
        onDispose { player.release() }
    }
    LifecycleStartEffect(player) {
        onStopOrDispose { player.pause() }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            // The texture version, because the default one ignores the rounded corners.
            val view = LayoutInflater.from(ctx).inflate(R.layout.player_view_texture, null) as PlayerView
            view.apply {
                setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                setShowPreviousButton(false)
                setShowNextButton(false)
                this.player = player
            }
        },
        onRelease = { it.player = null },
    )
}

/** A box as large as the media, so that [content] sits on it. Never too small for the buttons. */
@Composable
private fun MediaOverlay(mediaSize: DpSize, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier.size(max(mediaSize.width, 180.dp), max(mediaSize.height, 68.dp)),
        content = content,
    )
}

/** One request per item, so that resizing the photo doesn't load it again. */
@Composable
private fun rememberMediaRequest(item: UriType): ImageRequest {
    val context = LocalContext.current
    return remember(item.uri) {
        val metrics = context.resources.displayMetrics
        ImageRequest.Builder(context)
            .data(item.uri)
            .size(maxOf(metrics.widthPixels, metrics.heightPixels))
            .videoFramePercent(0.0)
            .build()
    }
}

/** The largest size with this width / height [ratio] that fits in [area]. */
private fun fitSize(area: DpSize, ratio: Float): DpSize {
    val width: Dp = min(area.width, area.height * ratio)
    return DpSize(width, width / ratio)
}

/** Grid and corners, faded because cropping isn't available yet. */
private fun DrawScope.drawCropFrame() {
    val color = Color.White.copy(alpha = 0.5f)
    val thin = 1.dp.toPx()
    drawRect(color = color, style = Stroke(thin))
    for (i in 1..2) {
        val x = size.width * i / 3
        val y = size.height * i / 3
        drawLine(color, Offset(x, 0f), Offset(x, size.height), thin)
        drawLine(color, Offset(0f, y), Offset(size.width, y), thin)
    }
    val length = 26.dp.toPx()
    val thick = 4.dp.toPx()
    for (right in listOf(false, true)) {
        for (bottom in listOf(false, true)) {
            fun corner(width: Float, height: Float) = drawRect(
                color = color,
                topLeft = Offset(
                    if (right) size.width - width else 0f,
                    if (bottom) size.height - height else 0f
                ),
                size = Size(width, height),
            )
            corner(length, thick)
            corner(thick, length)
        }
    }
}
