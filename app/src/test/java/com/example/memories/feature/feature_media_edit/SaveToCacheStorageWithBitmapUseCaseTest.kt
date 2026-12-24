package com.example.memories.feature.feature_media_edit

import android.net.Uri
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.domain.repository.MediaRepository
import com.example.memories.feature.feature_media_edit.domain.usecase.SaveToCacheStorageWithBitmapUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class SaveToCacheStorageWithBitmapUseCaseTest {

    private val repository = mockk<MediaRepository>()
    private val saveToCache = SaveToCacheStorageWithBitmapUseCase(repository)
    private val original = IllegalArgumentException("Unknown type")

    @Before
    fun setUp() {
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } returns mockk()
    }

    @After
    fun tearDown() = unmockkStatic(Uri::class)

    @Test
    fun aFailedPhotoCopyKeepsTheOriginalError() = runTest {
        coEvery { repository.uriToBitmap(any(), any()) } returns Result.Success(mockk())
        coEvery { repository.saveToCacheStorage(any(), any()) } returns Result.Error(original)

        val result = saveToCache(listOf(UriType("content://photo", Type.IMAGE_JPG)))

        assertSame(original, (result as Result.Error).error.cause)
    }

    @Test
    fun aFailedVideoCopyKeepsTheOriginalError() = runTest {
        coEvery { repository.saveToCacheStorageWithUri(any()) } returns Result.Error(original)

        val result = saveToCache(listOf(UriType("content://video", Type.VIDEO_MP4)))

        assertSame(original, (result as Result.Error).error.cause)
    }
}
