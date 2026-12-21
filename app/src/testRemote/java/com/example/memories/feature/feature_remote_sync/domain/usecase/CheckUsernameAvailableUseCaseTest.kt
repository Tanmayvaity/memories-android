package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckUsernameAvailableUseCaseTest {

    private val repository = mockk<RemoteSyncRepository>()
    private val useCase = CheckUsernameAvailableUseCase(repository)

    @Test
    fun invalidHandle_returnsInvalidWithoutNetwork() = runTest {
        val result = useCase("ab", "uid")

        assertTrue(result is UsernameAvailability.Invalid)
        coVerify(exactly = 0) { repository.isUsernameAvailable(any(), any()) }
    }

    @Test
    fun freeHandle_returnsAvailable() = runTest {
        coEvery { repository.isUsernameAvailable("tanmay", "uid") } returns true

        assertEquals(UsernameAvailability.Available, useCase("tanmay", "uid"))
    }

    @Test
    fun heldHandle_returnsTaken() = runTest {
        coEvery { repository.isUsernameAvailable("tanmay", "uid") } returns false

        assertEquals(UsernameAvailability.Taken, useCase("tanmay", "uid"))
    }

    @Test
    fun failedCheck_returnsError() = runTest {
        coEvery { repository.isUsernameAvailable(any(), any()) } throws IllegalStateException("offline")

        assertEquals(UsernameAvailability.Error, useCase("tanmay", "uid"))
    }
}
