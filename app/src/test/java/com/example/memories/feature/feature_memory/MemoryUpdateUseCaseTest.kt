package com.example.memories.feature.feature_memory

import android.net.Uri
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.domain.repository.MemoryRepository
import com.example.memories.feature.feature_memory.domain.model.MediaSlot
import com.example.memories.feature.feature_memory.domain.usecase.MemoryUpdateUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MemoryUpdateUseCaseTest {

    private val repository = mockk<MemoryRepository>(relaxed = true)
    private val useCase = MemoryUpdateUseCase(repository)

    private val uris = listOf(
        "content://a", "content://b", "file:///a.jpg", "file:///kept.jpg", "file:///removed.jpg"
    ).associateWith { text -> mockk<Uri> { every { this@mockk.toString() } returns text } }
    private val kept = MediaModel(mediaId = "kept", memoryId = "1", uri = "file:///kept.jpg")
    private val removed = MediaModel(mediaId = "removed", memoryId = "1", uri = "file:///removed.jpg")
    private val memory = MemoryWithMediaModel(
        memory = MemoryModel(memoryId = "1", title = "Trip", content = "Hills"),
        mediaList = listOf(kept, removed),
    )

    @Before
    fun setUp() {
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } answers { uris.getValue(firstArg()) }
        coEvery { repository.getMediaUrisToDelete("1", any()) } returns listOf(removed.uri)
        coEvery { repository.saveToInternalStorage(listOf(uris.getValue("content://a"))) } returns
                Result.Success(listOf(uris.getValue("file:///a.jpg")))
    }

    @After
    fun tearDown() = unmockkStatic(Uri::class)

    private fun new(text: String) = MediaSlot.New(UriType(text, Type.IMAGE_JPG))

    @Test
    fun savesKeptAndNewMediaInOrder() = runTest {
        val result = useCase(memory, listOf(new("content://a"), MediaSlot.Existing(kept)))

        assertTrue(result is Result.Success)
        coVerify {
            repository.updateMemory(memory.memory, match { list ->
                list.map { it.uri to it.position } == listOf("file:///a.jpg" to 0, "file:///kept.jpg" to 1)
            }, emptyList())
        }
        coVerify(exactly = 1) { repository.deleteInternalMedia(any()) }
        coVerify { repository.deleteInternalMedia(listOf(uris.getValue(removed.uri))) }
    }

    @Test
    fun aFailedCopyIsAnErrorAndChangesNothing() = runTest {
        val error = IllegalStateException("Bitmap is null")
        coEvery { repository.saveToInternalStorage(listOf(uris.getValue("content://b"))) } returns Result.Error(error)

        val result = useCase(memory, listOf(MediaSlot.Existing(kept), new("content://a"), new("content://b")))

        assertEquals(Result.Error(error), result)
        coVerify(exactly = 0) { repository.updateMemory(any(), any(), any()) }
        // Only the copy made just before the failed one, never the media of the memory.
        coVerify(exactly = 1) { repository.deleteInternalMedia(any()) }
        coVerify { repository.deleteInternalMedia(match { it == listOf(uris.getValue("file:///a.jpg")) }) }
    }

    @Test
    fun aCopyWithoutAUriIsAnError() = runTest {
        coEvery { repository.saveToInternalStorage(any()) } returns Result.Success(emptyList())

        assertTrue(useCase(memory, listOf(new("content://a"))) is Result.Error)
        coVerify(exactly = 0) { repository.updateMemory(any(), any(), any()) }
    }

    @Test
    fun aFailedDatabaseUpdateDeletesTheNewCopies() = runTest {
        coEvery { repository.updateMemory(any(), any(), any()) } throws IllegalStateException("db")

        assertTrue(useCase(memory, listOf(new("content://a"))) is Result.Error)
        coVerify(exactly = 1) { repository.deleteInternalMedia(any()) }
        coVerify { repository.deleteInternalMedia(match { it == listOf(uris.getValue("file:///a.jpg")) }) }
    }
}
