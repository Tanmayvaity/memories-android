package com.example.memories.feature.feature_media_edit

import android.net.Uri
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_media_edit.domain.usecase.MediaUseCases
import com.example.memories.feature.feature_media_edit.domain.usecase.SaveToCacheStorageWithBitmapUseCase
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaEditOneTimeEvents
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaEvents
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MediaViewModelShareTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val video = UriType("content://video", Type.VIDEO_MP4)
    private val photo = UriType("content://photo", Type.IMAGE_JPG)
    private val sharedUri = mockk<Uri>()
    private val saveToCache = mockk<SaveToCacheStorageWithBitmapUseCase>()
    private val useCases = mockk<MediaUseCases> {
        every { fetchRemoteImagesUseCase() } returns emptyFlow()
        every { fetchRemoteVideosUseCase() } returns emptyFlow()
        every { saveToCacheStorageWithBitmapUseCase } returns saveToCache
    }

    @Before
    fun setUp() {
        mockkStatic(Uri::class)
        every { Uri.parse("content://shared") } returns sharedUri
    }

    @After
    fun tearDown() = unmockkStatic(Uri::class)

    @Test
    fun sharingAVideoOpensTheShareChooser() = runTest {
        coEvery { saveToCache(listOf(video), any(), any()) } returns
                Result.Success(listOf(UriType("content://shared", Type.VIDEO_MP4)))
        val viewModel = viewModelWith(video)

        viewModel.onEvent(MediaEvents.ShareMedia(mockk(), page = 0))

        assertEquals(
            MediaEditOneTimeEvents.ShowShareChooser(sharedUri),
            viewModel.downloadEvents.first()
        )
        assertFalse(viewModel.state.value.isSharing)
    }

    @Test
    fun aFailedShareStopsTheSpinnerAndShowsAPlainMessage() = runTest {
        coEvery { saveToCache(any(), any(), any()) } returns
                Result.Error(Throwable("Returned Uri is null"))

        listOf(video to "video", photo to "photo").forEach { (media, name) ->
            val viewModel = viewModelWith(media)
            viewModel.onEvent(MediaEvents.ShareMedia(mockk(), page = 0))

            assertFalse(viewModel.state.value.isSharing)
            assertEquals(
                MediaEditOneTimeEvents.ShowSnackBar("Couldn't share this $name"),
                viewModel.downloadEvents.first()
            )
        }
    }

    @Test
    fun sharingAnEmptyPageStopsTheSpinner() = runTest {
        val viewModel = MediaViewModel(useCases)

        viewModel.onEvent(MediaEvents.ShareMedia(uri = null, page = 0))

        assertFalse(viewModel.state.value.isSharing)
        assertEquals(
            MediaEditOneTimeEvents.ShowSnackBar("No Media Selected"),
            viewModel.downloadEvents.first()
        )
    }

    private fun viewModelWith(media: UriType) = MediaViewModel(useCases).apply {
        onEvent(MediaEvents.AddMediaUri(media, position = 0))
    }
}
