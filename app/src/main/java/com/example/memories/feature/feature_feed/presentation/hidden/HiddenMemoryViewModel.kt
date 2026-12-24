package com.example.memories.feature.feature_feed.presentation.hidden

import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.room.util.query
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_feed.domain.model.SortType
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.GetHiddenFeedUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.HiddenUseCase
import com.example.memories.feature.feature_feed.presentation.common.MemoryAction
import com.example.memories.feature.feature_feed.presentation.common.MemoryActionHandler
import com.example.memories.feature.feature_feed.presentation.common.MemoryListItem
import com.example.memories.feature.feature_feed.presentation.common.groupDay
import com.example.memories.feature.feature_feed.presentation.common.withDateHeaders
import com.example.memories.feature.feature_feed.presentation.feed_detail.MemoryDetailEvents
import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockDuration
import com.example.memories.feature.feature_other.domain.model.LockMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HiddenMemoryViewModel @Inject constructor(
    val hiddenUseCase: HiddenUseCase,
    val memoryActionHandler: MemoryActionHandler,
    appSettingRepository: AppSettingRepository,
    private val hiddenLockHelper: HiddenLockHelper
) : ViewModel() {
    private val _inputText = MutableStateFlow("")
    val inputText = _inputText.asStateFlow()

    val state: StateFlow<HiddenMemoryState?> = combine(
        hiddenUseCase.getHiddenMemoryCountUseCase(),
        appSettingRepository.hiddenMemoryLockMethod,
        appSettingRepository.hiddenMemoryLockDuration,
        appSettingRepository.syncHiddenMemories,
    ) { count, lockMethod, lockDuration, syncHidden ->
        HiddenMemoryState(
            hiddenCount = count,
            isLockSet = LockMethod.valueOf(lockMethod) != LockMethod.NONE,
            lockDuration = LockDuration.valueOf(lockDuration),
            isSyncEnabled = syncHidden,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val memories: Flow<PagingData<MemoryListItem>> = _inputText
        .debounce(300)
        .flatMapLatest { query ->
            hiddenUseCase.getHiddenFeedUseCase(query)
                .map { paged -> paged.withDateHeaders { it.groupDay(SortType.DateAdded) } }
        }
        .cachedIn(viewModelScope)

    init {
        hiddenLockHelper.setHiddenOpen(this, true)
    }

    override fun onCleared() {
        hiddenLockHelper.setHiddenOpen(this, false)
    }

    fun onEvent(event : HiddenMemoryEvents){
        when(event){
            is HiddenMemoryEvents.InputTextChange -> {
                _inputText.update { event.text }
            }

            is HiddenMemoryEvents.Action -> {
                viewModelScope.launch {
                    memoryActionHandler.handle(action = event.action)
                }
            }

        }
    }


}



data class HiddenMemoryState(
    val hiddenCount: Int = 0,
    val isLockSet: Boolean = false,
    val lockDuration: LockDuration = LockDuration.ONE_MINUTE,
    val isSyncEnabled: Boolean = false,
)

sealed class HiddenMemoryEvents{
    data class InputTextChange(val text : String) : HiddenMemoryEvents()
    data class Action(val action: MemoryAction) : HiddenMemoryEvents()
}


