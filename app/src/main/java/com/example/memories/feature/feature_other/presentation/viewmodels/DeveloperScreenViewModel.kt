package com.example.memories.feature.feature_other.presentation.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.domain.model.GithubUserInfo
import com.example.memories.feature.feature_other.domain.repository.RemoteUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

@HiltViewModel
class DeveloperScreenViewModel @Inject constructor(
    private val githubService: RemoteUserService
) : ViewModel() {
    companion object {
        const val TAG = "DeveloperScreenViewModel"
    }



    val state: StateFlow<UiState<GithubUserInfo>>
        field = MutableStateFlow<UiState<GithubUserInfo>>(UiState.Loading)


    init {
        fetchUser()
    }

    fun fetchUser(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            state.update { UiState.Loading }

            try {
                val user = githubService.getUserInfo(forceRefresh)
                Log.d(TAG, "fetchUser: $user")
                state.update { UiState.Success(user) }

            } catch (e: Exception) {
                when (e) {
                    is CancellationException -> throw e
                    is UnknownHostException -> handleError("No internet connection", e)
                    is SocketTimeoutException -> handleError("Connection timed out", e)
                    else -> handleError("Something went wrong", e)
                }
            }
        }
    }

    private fun handleError(message: String, e: Exception) {
        Log.e(TAG, "$message: $e")
        state.update { UiState.Error(message, e) }
    }

}
