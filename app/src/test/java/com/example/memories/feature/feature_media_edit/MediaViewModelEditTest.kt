package com.example.memories.feature.feature_media_edit

import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_media_edit.data.ComposedStep
import com.example.memories.feature.feature_media_edit.data.ShaderComposer
import com.example.memories.feature.feature_media_edit.domain.model.AdjustType
import com.example.memories.feature.feature_media_edit.domain.model.FilterType
import com.example.memories.feature.feature_media_edit.domain.usecase.ComposeShaderUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.MediaUseCases
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaEvents
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaViewModel
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.RotationDirection
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MediaViewModelEditTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val photo = UriType("content://photo", Type.IMAGE_JPG)
    private val otherPhoto = UriType("content://other", Type.IMAGE_JPG)
    private val composeShader = mockk<ComposeShaderUseCase> {
        every { this@mockk(any(), any()) } answers {
            ComposedStep(ShaderComposer.compose(firstArg(), secondArg()))
        }
    }
    private val useCases = mockk<MediaUseCases> {
        every { fetchRemoteImagesUseCase() } returns emptyFlow()
        every { fetchRemoteVideosUseCase() } returns emptyFlow()
        every { composeShaderUseCase } returns composeShader
        coEvery { saveRemoteMediaUseCase(any(), any()) } returns Result.Success(otherPhoto)
    }
    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { MediaViewModel(useCases) }

    @Test
    fun changingAPhotoDropsItsEditsAndKeepsTheOthers() {
        editPhotoAt(0)
        editPhotoAt(1)

        viewModel.onEvent(MediaEvents.AddMediaUri(otherPhoto, position = 0))

        assertEquals(otherPhoto, viewModel.state.value.uriMap[0])
        assertNull(viewModel.state.value.adjustStateMap[0])
        assertEquals(FilterType.SEPIA, viewModel.state.value.adjustStateMap[1]?.filterType)
    }

    @Test
    fun changingToAWebPhotoDropsTheEditsToo() {
        editPhotoAt(0)

        viewModel.onEvent(MediaEvents.SelectWebMedia("https://photo", isVideo = false, position = 0))

        assertEquals(otherPhoto, viewModel.state.value.uriMap[0])
        assertNull(viewModel.state.value.adjustStateMap[0])
    }

    @Test
    fun resetAllClearsTheAdjustmentsButKeepsFilterAndRotation() {
        editPhotoAt(0)

        viewModel.onEvent(MediaEvents.ResetAdjustments(page = 0))

        val edits = viewModel.state.value.adjustStateMap.getValue(0)
        assertEquals(0f, viewModel.state.value.getAdjustmentValue(AdjustType.BRIGHTNESS, 0))
        assertEquals(FilterType.SEPIA, edits.filterType)
        assertEquals(90f, edits.rotationDegrees)
        assertEquals(viewModel.filterShaders[FilterType.SEPIA], edits.shaderStep.shaderCode)
    }

    private fun editPhotoAt(slot: Int) = with(viewModel) {
        onEvent(MediaEvents.AddMediaUri(photo, slot))
        onEvent(MediaEvents.ApplyFilter(slot, FilterType.SEPIA))
        onEvent(MediaEvents.AdjustTypeValueChange(40f, slot))
        onEvent(MediaEvents.ChangeRotation(90f, RotationDirection.RIGHT, slot))
    }
}
