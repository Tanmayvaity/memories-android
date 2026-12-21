package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.core.domain.model.Result
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ClaimUsernameUseCaseTest {

    private val repository = mockk<RemoteSyncRepository>(relaxed = true)
    private val updateDisplayName = mockk<UpdateDisplayNameUseCase>()
    private val useCase = ClaimUsernameUseCase(repository, updateDisplayName)

    @Test
    fun success_mirrorsDisplayNameToAuth() = runTest {
        coEvery { repository.claimUsername("uid", "tanmay", "Tanmay V") } returns UsernameResult.Success("Tanmay V")
        coEvery { updateDisplayName(any()) } returns Result.Success(Unit)

        val result = useCase("uid", "tanmay", " Tanmay V ")

        assertEquals(UsernameResult.Success("Tanmay V"), result)
        coVerify { updateDisplayName("Tanmay V") }
    }

    @Test
    fun successWithoutDisplayName_clearsAuthName() = runTest {
        coEvery { repository.claimUsername("uid", "tanmay", null) } returns UsernameResult.Success(null)
        coEvery { updateDisplayName(any()) } returns Result.Success(Unit)

        useCase("uid", "tanmay", "  ")

        // The handle is never mirrored as a display name; empty removes whatever Auth held.
        coVerify { updateDisplayName("") }
    }

    @Test
    fun successKeepingExistingDisplayName_mirrorsIt() = runTest {
        coEvery { repository.claimUsername("uid", "tanmay.v", null) } returns UsernameResult.Success("Tanmay V")
        coEvery { updateDisplayName(any()) } returns Result.Success(Unit)

        useCase("uid", "tanmay.v", null)

        coVerify { updateDisplayName("Tanmay V") }
    }

    @Test
    fun mirrorFailure_stillSucceeds() = runTest {
        coEvery { repository.claimUsername(any(), any(), any()) } returns UsernameResult.Success(null)
        coEvery { updateDisplayName(any()) } returns Result.Error(IllegalStateException("auth"))

        assertEquals(UsernameResult.Success(null), useCase("uid", "tanmay", null))
    }

    @Test
    fun taken_doesNotTouchAuth() = runTest {
        coEvery { repository.claimUsername(any(), any(), any()) } returns UsernameResult.Taken

        assertEquals(UsernameResult.Taken, useCase("uid", "tanmay", null))
        coVerify(exactly = 0) { updateDisplayName(any()) }
    }
}
