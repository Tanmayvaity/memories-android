package com.example.memories.feature.feature_other

import com.example.memories.core.domain.model.SyncSummary
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.domain.usecase.GetSyncSummaryUseCase
import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.feature.feature_other.presentation.viewmodels.OtherState
import com.example.memories.feature.feature_other.presentation.viewmodels.OtherViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OtherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val lockMethod = MutableStateFlow("CUSTOM_PIN")
    private val syncSummary = MutableStateFlow<SyncSummary?>(null)
    private val appSettingRepository = mockk<AppSettingRepository> {
        every { lockMethod } returns this@OtherViewModelTest.lockMethod
    }
    private val getSyncSummaryUseCase = mockk<GetSyncSummaryUseCase> {
        every { this@mockk.invoke() } returns syncSummary
    }

    @Test
    fun stateHoldsTheLockMethodAndFollowsTheSyncSummary() = runTest {
        val viewModel = OtherViewModel(
            appSettingRepository,
            getSyncSummaryUseCase,
            HiddenLockHelper(appSettingRepository)
        )
        assertEquals(OtherState(), viewModel.state.value)

        assertEquals(
            OtherState(lockMethod = LockMethod.CUSTOM_PIN, syncSummary = null),
            viewModel.state.first { it.lockMethod != null }
        )

        syncSummary.value = SyncSummary(pendingCount = 3)
        assertEquals(
            OtherState(lockMethod = LockMethod.CUSTOM_PIN, syncSummary = SyncSummary(pendingCount = 3)),
            viewModel.state.first { it.syncSummary != null }
        )
    }
}
