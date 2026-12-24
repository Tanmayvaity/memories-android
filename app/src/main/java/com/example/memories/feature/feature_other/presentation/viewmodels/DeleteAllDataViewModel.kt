package com.example.memories.feature.feature_other.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.data.repository.DeleteAllDataServiceImpl
import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DeleteAllDataViewModel @Inject constructor(
    private val deleteAllDataService: DeleteAllDataServiceImpl,
    private val appSettingRepository: AppSettingRepository,
    hiddenLockHelper: HiddenLockHelper
) : ViewModel() {

    val lockActions = hiddenLockHelper.lockActions

    private val reloads = MutableStateFlow(0)

    /** Fetched again for each saved choice; until it is ready, the previous one is marked as reloading. */
    val summary: StateFlow<UiState<DeleteAllDataSummary>> = combine(
        appSettingRepository.deleteAllIncludesHidden.distinctUntilChanged(),
        reloads
    ) { includeHidden, _ -> includeHidden }
        .flatMapLatest { includeHidden -> loadSummary(includeHidden) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val deletion: StateFlow<DeletionStatus>
        field = MutableStateFlow<DeletionStatus>(DeletionStatus.Idle)

    init {
        deleteAllDataService.followRunningDeletion().collectStatus()
    }

    /** Tries again after the summary failed to load. */
    fun reloadSummary() {
        reloads.update { it + 1 }
    }

    fun setIncludeHidden(include: Boolean) {
        if (deletion.value is DeletionStatus.InProgress) return
        viewModelScope.launch { appSettingRepository.setDeleteAllIncludesHidden(include) }
    }

    /** Deletes what [summary] shows, unless it is still being reloaded after a new choice. */
    fun deleteAllData() {
        val shown = (summary.value as? UiState.Success)?.data ?: return
        if (shown.isReloading) return
        if (deletion.value is DeletionStatus.InProgress) return
        deletion.update { DeletionStatus.InProgress() }
        deleteAllDataService.deleteAllData(shown.includesHidden).collectStatus()
    }

    private fun loadSummary(includeHidden: Boolean): Flow<UiState<DeleteAllDataSummary>> = flow {
        val shown = (summary.value as? UiState.Success)?.data
        if (shown == null) {
            emit(UiState.Loading)
        } else if (shown.includesHidden != includeHidden) {
            emit(UiState.Success(shown.copy(includesHidden = includeHidden, isReloading = true)))
        }
        emit(UiState.Success(deleteAllDataService.getSummary(includeHidden)))
    }.catch { e -> emit(UiState.Error("Couldn't check what will be deleted", e)) }

    private fun Flow<DeletionStatus>.collectStatus() {
        onEach { status -> deletion.update { status } }
            .catch { e ->
                Log.e("DeleteAllDataViewModel", "collectStatus: ${e.message}", e)
                deletion.update { DeletionStatus.Error() }
            }
            .launchIn(viewModelScope)
    }
}
