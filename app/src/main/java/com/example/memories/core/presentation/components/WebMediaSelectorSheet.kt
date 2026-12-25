package com.example.memories.core.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.core.domain.model.Photo
import com.example.memories.core.domain.model.Video
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

// Pexels crops every "portrait" photo, the file that gets added, to 800 x 1200.
private const val PHOTO_ASPECT_RATIO = 2f / 3f
private const val VIDEO_LOADING_ASPECT_RATIO = 16f / 9f

/** Picks a photo or a video from Pexels. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebMediaSelectorSheet(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onMediaSelected: (url: String, isVideo: Boolean) -> Unit,
    remoteImages: LazyPagingItems<Photo>,
    remoteVideos: LazyPagingItems<Video>
) {
    val pager = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val imageGridState = rememberLazyStaggeredGridState()
    val videoGridState = rememberLazyStaggeredGridState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(bottom = 16.dp)
        ) {
            AnimatedSegmentedRow(
                selectedIndex = pager.targetPage,
                onSelect = { scope.launch { pager.animateScrollToPage(it) } },
                options = listOf("Images", "Videos"),
                pagerPosition = pager.currentPage + pager.currentPageOffsetFraction,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            HorizontalPager(
                state = pager,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 20.dp,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> {
                        PagedMediaGrid(
                            items = remoteImages,
                            key = { "photo-${it.id}" },
                            gridState = imageGridState,
                            loadingAspectRatio = PHOTO_ASPECT_RATIO
                        ) { image ->
                            MediaGridCell(
                                url = image.src.portrait,
                                aspectRatio = PHOTO_ASPECT_RATIO,
                                onClick = { onMediaSelected(image.src.portrait, false) }
                            )
                        }
                    }

                    1 -> {
                        PagedMediaGrid(
                            items = remoteVideos,
                            key = { "video-${it.id}" },
                            gridState = videoGridState,
                            loadingAspectRatio = VIDEO_LOADING_ASPECT_RATIO
                        ) { video ->
                            MediaGridCell(
                                url = video.image, // video thumbnail
                                aspectRatio = video.aspectRatio(),
                                isVideo = true,
                                onClick = {
                                    // Only the CDN file link is downloadable; `url` is a web page.
                                    video.downloadLink?.let { link -> onMediaSelected(link, true) }
                                }
                            )
                        }
                    }
                }
            }
            Text(
                text = "Photos and videos from the Pexels library",
                style = MaterialTheme.typography.bodySmall,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 22.dp, top = 12.dp, end = 22.dp)
            )
        }
    }
}

/** The video's shape, kept between 9:16 and 16:9 so no cell gets extreme. */
private fun Video.aspectRatio(): Float =
    if (width <= 0 || height <= 0) 1f
    else (width.toFloat() / height).coerceIn(9f / 16f, 16f / 9f)

@Preview
@Composable
private fun WebMediaSelectorSheetPreview() {
    MemoriesTheme {
        WebMediaSelectorSheet(
            onDismiss = {},
            onMediaSelected = { _, _ -> },
            remoteImages = flowOf(PagingData.from(emptyList<Photo>())).collectAsLazyPagingItems(),
            remoteVideos =  flowOf(PagingData.from(emptyList<Video>())).collectAsLazyPagingItems()
        )
    }
}