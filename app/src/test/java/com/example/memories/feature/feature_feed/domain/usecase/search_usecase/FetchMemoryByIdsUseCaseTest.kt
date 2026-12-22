package com.example.memories.feature.feature_feed.domain.usecase.search_usecase

import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.repository.MemoryRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FetchMemoryByIdsUseCaseTest {
    private val repository = mockk<MemoryRepository>()
    private val useCase = FetchMemoryByIdsUseCase(repository)

    @Test
    fun `memories come back in the order of the ids`() = runTest {
        val ids = listOf("c", "a", "b")
        every { repository.getMemoriesByIds(ids) } returns flowOf(listOf("a", "b", "c").map(::memory))

        assertEquals(ids, useCase(ids).first().map { it.memory.memoryId })
    }

    private fun memory(id: String) =
        MemoryWithMediaModel(memory = MemoryModel(memoryId = id, title = id, content = ""))
}
