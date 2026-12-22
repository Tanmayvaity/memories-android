package com.example.memories.feature.feature_other

import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.domain.model.GithubUserInfo
import com.example.memories.feature.feature_other.domain.repository.RemoteUserService
import com.example.memories.feature.feature_other.presentation.viewmodels.DeveloperScreenViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.net.UnknownHostException

class DeveloperScreenViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val user = mockk<GithubUserInfo>()
    private val service = mockk<RemoteUserService>()

    @Test
    fun showsLoadingUntilTheProfileArrives() {
        val response = CompletableDeferred<GithubUserInfo>()
        coEvery { service.getUserInfo() } coAnswers { response.await() }

        val viewModel = DeveloperScreenViewModel(service)
        assertEquals(UiState.Loading, viewModel.state.value)

        response.complete(user)
        assertEquals(UiState.Success(user), viewModel.state.value)
    }

    @Test
    fun retryAfterNoInternetLoadsTheProfile() {
        val offline = UnknownHostException()
        coEvery { service.getUserInfo() } throws offline

        val viewModel = DeveloperScreenViewModel(service)
        assertEquals(UiState.Error("No internet connection", offline), viewModel.state.value)

        coEvery { service.getUserInfo() } returns user
        viewModel.fetchUser()
        assertEquals(UiState.Success(user), viewModel.state.value)
    }

    @Test
    fun refreshAsksForAFreshProfile() {
        val refreshed = mockk<GithubUserInfo>()
        coEvery { service.getUserInfo(forceRefresh = false) } returns user
        coEvery { service.getUserInfo(forceRefresh = true) } returns refreshed

        val viewModel = DeveloperScreenViewModel(service)
        viewModel.fetchUser(forceRefresh = true)

        assertEquals(UiState.Success(refreshed), viewModel.state.value)
    }
}
