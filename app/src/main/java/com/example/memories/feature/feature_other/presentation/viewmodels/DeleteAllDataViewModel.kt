package com.example.memories.feature.feature_other.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.data.repository.DeleteAllDataServiceImpl
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeleteAllDataViewModel @Inject constructor(
    private val deleteAllDataService: DeleteAllDataServiceImpl
) : ViewModel() {

    val summary: StateFlow<UiState<DeleteAllDataSummary>>
        field = MutableStateFlow<UiState<DeleteAllDataSummary>>(UiState.Loading)

    val deletion: StateFlow<DeletionStatus>
        field = MutableStateFlow<DeletionStatus>(DeletionStatus.Idle)

    init {
        loadSummary()
    }

    fun loadSummary() {
        viewModelScope.launch {
            summary.update { UiState.Loading }
            val loaded = try {
                UiState.Success(deleteAllDataService.getSummary())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error("Couldn't check what will be deleted", e)
            }
            summary.update { loaded }
        }
    }

    fun deleteAllData() {
        if (deletion.value is DeletionStatus.InProgress) return
        deletion.update { DeletionStatus.InProgress() }
        deleteAllDataService.deleteAllData()
            .onEach { status -> deletion.update { status } }
            .catch { e ->
                Log.e("DeleteAllDataViewModel", "deleteAllData: ${e.message}", e)
                deletion.update { DeletionStatus.Error() }
            }
            .launchIn(viewModelScope)
    }
}
