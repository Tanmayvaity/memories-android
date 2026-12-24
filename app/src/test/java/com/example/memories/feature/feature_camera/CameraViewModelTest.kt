package com.example.memories.feature.feature_camera

import androidx.lifecycle.LifecycleOwner
import com.example.memories.core.domain.model.CameraSetting
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.MediaResult
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.feature.feature_camera.domain.usecase.CameraUseCases
import com.example.memories.feature.feature_camera.presentation.camera.CameraEvent
import com.example.memories.feature.feature_camera.presentation.camera.CameraViewModel
import com.example.memories.feature.feature_camera.presentation.camera.TimerMode
import com.example.memories.feature.feature_camera.presentation.camera.VideoState
import com.example.memories.feature.feature_camera.presentation.camera.components.zoomLabel
import com.example.memories.feature.feature_camera.presentation.camera.components.zoomSteps
import com.example.memories.feature.feature_other.domain.usecase.CameraSettingsUseCase
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val useCases = mockk<CameraUseCases>(relaxed = true)
    private val settingsUseCase = mockk<CameraSettingsUseCase>(relaxed = true)
    private val settings = MutableStateFlow(CameraSettingsState())
    private val zoomRange = MutableStateFlow(1f..1f)
    private val capture = CompletableDeferred<Result<UriType>>()
    private lateinit var viewModel: CameraViewModel

    @Before
    fun setUp() {
        every { useCases.getZoomRangeUseCase() } returns zoomRange
        coEvery { useCases.takeMediaUseCase(any(), any()) } coAnswers { capture.await() }
        every { settingsUseCase.observeState() } returns settings
        viewModel = CameraViewModel(useCases, settingsUseCase)
    }

    @Test
    fun `timer button goes off, 3s, 10s and back to off`() {
        val picked = List(3) {
            viewModel.onEvent(CameraEvent.ChangeTimer)
            viewModel.state.value.captureTimer
        }

        assertEquals(
            listOf(CaptureTimer.THREE_SECONDS, CaptureTimer.TEN_SECONDS, CaptureTimer.OFF),
            picked
        )
    }

    @Test
    fun `timer picked in the settings sheet is used`() {
        viewModel.onEvent(CameraEvent.SetTimer(CaptureTimer.TEN_SECONDS))

        assertEquals(CaptureTimer.TEN_SECONDS, viewModel.state.value.captureTimer)
    }

    @Test
    fun `setting changed on another screen reaches the camera`() {
        settings.value = CameraSettingsState(gridLines = true)

        assertEquals(CameraSettingsState(gridLines = true), viewModel.state.value.cameraSettingsState)
    }

    @Test
    fun `setting changed in the sheet is saved`() {
        viewModel.onEvent(CameraEvent.ToggleSetting(CameraSetting.WATERMARK))

        coVerify(exactly = 1) { settingsUseCase.toggle(CameraSetting.WATERMARK) }
    }

    @Test
    fun `camera starts with the saved mirror selfies setting`() {
        val lifecycleOwner = mockk<LifecycleOwner>()
        settings.value = CameraSettingsState(mirrorImage = true)

        viewModel.onEvent(CameraEvent.Preview(lifecycleOwner))

        coVerify(exactly = 1) {
            useCases.bindToCameraUseCase(lifecycleOwner, any(), any(), mirrorSelfies = true)
        }
    }

    @Test
    fun `photo is taken with the saved shutter sound setting`() {
        settings.value = CameraSettingsState(shutterSound = false)
        viewModel.onEvent(CameraEvent.Take)

        settings.value = CameraSettingsState(shutterSound = true)
        viewModel.onEvent(CameraEvent.Take)

        coVerifyOrder {
            useCases.takeMediaUseCase(any(), playShutterSound = false)
            useCases.takeMediaUseCase(any(), playShutterSound = true)
        }
    }

    @Test
    fun `photo is taken once the picked time is over`() = runTest(mainDispatcherRule.dispatcher) {
        repeat(2) { viewModel.onEvent(CameraEvent.ChangeTimer) }
        viewModel.onEvent(CameraEvent.Timer)

        advanceTimeBy(9_500)
        assertEquals(1, viewModel.state.value.timerSecondsLeft)
        coVerify(exactly = 0) { useCases.takeMediaUseCase(any(), any()) }

        advanceTimeBy(1_000)
        assertEquals(TimerMode.Idle, viewModel.state.value.timerMode)
        coVerify(exactly = 1) { useCases.takeMediaUseCase(any(), any()) }
    }

    @Test
    fun `cancelled timer takes no photo`() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(CameraEvent.ChangeTimer)
        viewModel.onEvent(CameraEvent.Timer)
        advanceTimeBy(1_500)
        viewModel.onEvent(CameraEvent.CancelTimer)
        advanceTimeBy(5_000)

        assertEquals(TimerMode.Idle, viewModel.state.value.timerMode)
        coVerify(exactly = 0) { useCases.takeMediaUseCase(any(), any()) }
    }

    @Test
    fun `recorded time stands still while paused`() = runTest(mainDispatcherRule.dispatcher) {
        viewModel.onEvent(CameraEvent.VideoMode)
        viewModel.onEvent(CameraEvent.Take)
        advanceTimeBy(2_500)
        viewModel.onEvent(CameraEvent.Pause)
        advanceTimeBy(5_000)

        assertEquals(2, viewModel.state.value.timeElapsed)
        assertTrue(viewModel.state.value.isRecording)

        viewModel.onEvent(CameraEvent.Resume)
        advanceTimeBy(1_000)
        assertEquals(3, viewModel.state.value.timeElapsed)
        viewModel.onEvent(CameraEvent.Stop)
    }

    @Test
    fun `cancelled recording is not returned as a video`() =
        runTest(mainDispatcherRule.dispatcher) {
            val results = mutableListOf<MediaResult<String?>>()
            backgroundScope.launch { viewModel.mediaEventFlow.collect { results.add(it) } }
            viewModel.onEvent(CameraEvent.VideoMode)
            viewModel.onEvent(CameraEvent.Take)

            viewModel.onEvent(CameraEvent.Cancel)
            capture.complete(Result.Success(UriType(uri = "file:///video.mp4")))
            runCurrent()

            verify { useCases.cancelRecordingUseCase() }
            assertEquals(emptyList<MediaResult<String?>>(), results)
            assertFalse(viewModel.state.value.isRecording)
            assertFalse(viewModel.state.value.cameraMediaSaving)
        }

    @Test
    fun `failed recording goes back to ready`() = runTest(mainDispatcherRule.dispatcher) {
        backgroundScope.launch { viewModel.mediaEventFlow.collect {} }
        viewModel.onEvent(CameraEvent.VideoMode)
        viewModel.onEvent(CameraEvent.Take)
        capture.complete(Result.Error(Throwable("no space left")))
        runCurrent()

        assertEquals(VideoState.Idle, viewModel.state.value.videoState)
    }

    @Test
    fun `zoom goes back to 1x when the camera is bound again`() {
        viewModel.onEvent(CameraEvent.Zoom(2f))
        assertEquals(2f, viewModel.state.value.zoomRatio)

        viewModel.onEvent(CameraEvent.Preview(mockk(relaxed = true)))
        assertEquals(1f, viewModel.state.value.zoomRatio)
    }

    @Test
    fun `zoom steps follow what the camera can reach`() {
        zoomRange.value = 0.5f..8f
        assertEquals(listOf(0.5f, 1f, 2f), zoomSteps(viewModel.state.value.zoomRange))
        assertEquals(listOf(1f), zoomSteps(1f..1f))
        assertEquals(listOf(".5", "1", "2"), listOf(0.5f, 1f, 2f).map(::zoomLabel))
    }
}
