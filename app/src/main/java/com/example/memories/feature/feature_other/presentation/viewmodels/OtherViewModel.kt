package com.example.memories.feature.feature_other.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.model.SyncSummary
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.domain.usecase.GetSyncSummaryUseCase
import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.feature.feature_other.presentation.SettingClickEvent
import dagger.hilt.android.lifecycle.HiltViewModel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtherViewModel @Inject constructor(
    appSettingRepository: AppSettingRepository,
    getSyncSummaryUseCase: GetSyncSummaryUseCase,
    hiddenLockHelper: HiddenLockHelper
) : ViewModel() {

    val lockActions = hiddenLockHelper.lockActions

    private val _settingEvents = MutableSharedFlow<SettingClickEvent>()
    val settingEvent = _settingEvents.asSharedFlow()


    val state = combine(
        appSettingRepository.lockMethod,
        getSyncSummaryUseCase()
    ) { lockMethod, syncSummary ->
        OtherState(
            lockMethod = LockMethod.valueOf(lockMethod),
            syncSummary = syncSummary
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = OtherState()
        )


    fun settingClickEvent(event: SettingClickEvent) {
        viewModelScope.launch {
            _settingEvents.emit(event)
        }
    }
}

/** [lockMethod] is null until the settings load; [syncSummary] is null while signed out. */
data class OtherState(
    val lockMethod: LockMethod? = null,
    val syncSummary: SyncSummary? = null,
)


