package com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase

import android.net.Uri
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.repository.MediaRepository
import com.example.memories.core.domain.repository.MemoryRepository
import io.mockk.coEvery
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class DeleteAllHiddenMemoriesUseCaseTest {

    private val memoryRepository = mockk<MemoryRepository>(relaxed = true)
    private val mediaRepository = mockk<MediaRepository>()
    private val useCase = DeleteAllHiddenMemoriesUseCase(memoryRepository, mediaRepository)

    @Before
    fun setUp() = mockkStatic(Uri::class)

    @After
    fun tearDown() = unmockkStatic(Uri::class)

    @Test
    fun invoke_readsUrisThenDeletesMemoriesThenFiles() = runTest {
        val uri = mockk<Uri>()
        val expected = Result.Success("deleted")
        every { Uri.parse("file:///hidden.jpg") } returns uri
        coEvery { memoryRepository.getHiddenMediaUris() } returns listOf("file:///hidden.jpg")
        coEvery { mediaRepository.deleteMedia(listOf(uri)) } returns expected

        assertSame(expected, useCase())

        coVerifyOrder {
            memoryRepository.getHiddenMediaUris()
            memoryRepository.deleteAllHiddenMemories()
            mediaRepository.deleteMedia(listOf(uri))
        }
    }
}
