package com.example.memories.core.domain.usecase

import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.domain.repository.TagRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateTagUseCaseTest {

    private val repository = mockk<TagRepository>(relaxed = true)
    private val useCase = UpdateTagUseCase(repository)

    @Test
    fun invoke_changesOnlyTheColorWhenTheNameIsTheSame() = runTest {
        coEvery { repository.getTagByLabel("work") } returns TagModel(tagId = "t1", label = "work")

        val result = useCase("t1", "work", "#3F6B4A")

        assertTrue(result is Result.Success)
        coVerify { repository.updateTag("t1", "work", "#3F6B4A") }
    }

    @Test
    fun invoke_rejectsANameUsedByAnotherTag() = runTest {
        coEvery { repository.getTagByLabel("work") } returns TagModel(tagId = "t2", label = "work")

        val result = useCase("t1", "work", "#3F6B4A")

        assertTrue(result is Result.Error)
        coVerify(exactly = 0) { repository.updateTag(any(), any(), any()) }
    }
}
