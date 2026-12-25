package com.example.memories.feature.feature_remote_sync.presentation

import com.example.memories.core.domain.model.LocalRetention
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.usecase.CheckUsernameAvailableUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.ClaimUsernameUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.GetCurrentUserUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.GetProfileUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.RemoteSyncUseCaseWrapper
import com.example.memories.feature.feature_remote_sync.domain.usecase.SignInWithEmailAndPasswordUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.SupportsUsernamesUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.CreateUserWithEmailAndPasswordUseCase
import com.example.memories.feature.feature_remote_sync.domain.usecase.UpdateDisplayNameUseCase
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteSyncViewModelUsernameTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getCurrentUser = mockk<GetCurrentUserUseCase>()
    private val signIn = mockk<SignInWithEmailAndPasswordUseCase>()
    private val createUser = mockk<CreateUserWithEmailAndPasswordUseCase>()
    private val supportsUsernames = mockk<SupportsUsernamesUseCase>()
    private val getProfile = mockk<GetProfileUseCase>()
    private val checkAvailable = mockk<CheckUsernameAvailableUseCase>()
    private val claimUsername = mockk<ClaimUsernameUseCase>()
    private val updateDisplayName = mockk<UpdateDisplayNameUseCase>()

    private val useCases = RemoteSyncUseCaseWrapper(
        createUserWithEmailAndPasswordUseCase = createUser,
        signInWithEmailAndPasswordUseCase = signIn,
        isUserLoggedInUseCase = mockk(relaxed = true),
        getCurrentUserUseCase = getCurrentUser,
        signOutUseCase = mockk(relaxed = true),
        updateDisplayNameUseCase = updateDisplayName,
        supportsUsernamesUseCase = supportsUsernames,
        getProfileUseCase = getProfile,
        checkUsernameAvailableUseCase = checkAvailable,
        claimUsernameUseCase = claimUsername,
        updateCurrentUserUseCase = mockk(relaxed = true),
        setLocalRetentionUseCase = mockk(relaxed = true),
        setSyncOverCellularUseCase = mockk(relaxed = true),
        setSyncHiddenMemoriesUseCase = mockk(relaxed = true),
    )

    private val appSettings = mockk<AppSettingRepository> {
        every { localRetention } returns flowOf(LocalRetention.Default)
        every { syncOverCellular } returns flowOf(false)
        every { syncHiddenMemories } returns flowOf(false)
    }

    private val remoteUser = RemoteUserData(UID, "tanmay@example.com", displayName = null)

    init {
        every { supportsUsernames() } returns true
        coEvery { updateDisplayName(any()) } returns Result.Success(Unit)
    }

    private fun signedOutViewModel(): RemoteSyncViewModel {
        coEvery { getCurrentUser() } returns null
        return RemoteSyncViewModel(useCases, appSettings)
    }

    private fun signedInViewModel(profile: RemoteUserData?, authName: String? = null): RemoteSyncViewModel {
        coEvery { getCurrentUser() } returns RemoteUserData(UID, "tanmay@example.com", authName)
        coEvery { getProfile(UID) } returns Result.Success(profile)
        return RemoteSyncViewModel(useCases, appSettings)
    }

    @Test
    fun signUp_offersUsernameSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { createUser(any(), any()) } returns AuthResult.Success(remoteUser)
        val viewModel = signedOutViewModel()
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.CreateUserEvent("tanmay@example.com", "secret1"))

        assertTrue(RemoteSyncUiEvent.ShowUsernameSheet in events)
    }

    @Test
    fun signUp_showsTheSetUsernameRow() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { createUser(any(), any()) } returns AuthResult.Success(remoteUser)
        val viewModel = signedOutViewModel()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect {} }

        viewModel.onEvent(RemoteSyncEvents.CreateUserEvent("tanmay@example.com", "secret1"))

        assertTrue(viewModel.state.value.canSetUsername)
    }

    @Test
    fun usernamesUnsupported_neverOffersThem() = runTest(mainDispatcherRule.dispatcher) {
        every { supportsUsernames() } returns false
        coEvery { createUser(any(), any()) } returns AuthResult.Success(remoteUser)
        coEvery { signIn(any(), any()) } returns AuthResult.Success(remoteUser)
        coEvery { getProfile(UID) } returns Result.Success(remoteUser)
        val viewModel = signedOutViewModel()
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.CreateUserEvent("tanmay@example.com", "secret1"))
        viewModel.onEvent(RemoteSyncEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertTrue(viewModel.state.value.isSignedIn)
        assertFalse(RemoteSyncUiEvent.ShowUsernameSheet in events)
        assertFalse(viewModel.state.value.canSetUsername)
    }

    @Test
    fun signInWithoutUsername_offersUsernameSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns AuthResult.Success(remoteUser)
        coEvery { getProfile(UID) } returns Result.Success(null)
        val viewModel = signedOutViewModel()
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertTrue(RemoteSyncUiEvent.ShowUsernameSheet in events)
    }

    @Test
    fun signInWithUsername_doesNotOfferSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns AuthResult.Success(remoteUser)
        coEvery { getProfile(UID) } returns Result.Success(profile(username = "tanmay", displayName = null))
        val viewModel = signedOutViewModel()
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertFalse(RemoteSyncUiEvent.ShowUsernameSheet in events)
        assertEquals("tanmay", (viewModel.state.value.userState as UiState.Success).data.username)
    }

    @Test
    fun signInWhenProfileReadFails_doesNotOfferSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns AuthResult.Success(remoteUser)
        coEvery { getProfile(UID) } returns Result.Error(IllegalStateException("offline"))
        val viewModel = signedOutViewModel()
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertFalse(RemoteSyncUiEvent.ShowUsernameSheet in events)
        assertFalse(viewModel.state.value.isProfileLoaded)
    }

    @Test
    fun restore_isRestoringUntilTheUserIsKnown() = runTest(mainDispatcherRule.dispatcher) {
        val savedUser = CompletableDeferred<RemoteUserData?>()
        coEvery { getCurrentUser() } coAnswers { savedUser.await() }
        coEvery { getProfile(UID) } returns Result.Success(remoteUser)
        val viewModel = RemoteSyncViewModel(useCases, appSettings)
        assertTrue(viewModel.state.value.isRestoringSession)

        savedUser.complete(remoteUser)

        assertFalse(viewModel.state.value.isRestoringSession)
        assertTrue(viewModel.state.value.isSignedIn)
    }

    @Test
    fun restore_reconcilesAuthNameFromProfile() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = signedInViewModel(profile(username = "tanmay", displayName = "Tanmay V"), authName = "Old name")

        coVerify { updateDisplayName("Tanmay V") }
        val user = (viewModel.state.value.userState as UiState.Success).data
        assertEquals("Tanmay V", user.displayName)
    }

    @Test
    fun restore_noProfileName_clearsAuthName() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = signedInViewModel(profile(username = "tanmay", displayName = null), authName = "@tanmay")

        coVerify { updateDisplayName("") }
        val user = (viewModel.state.value.userState as UiState.Success).data
        assertEquals(null, user.displayName)
        assertEquals("tanmay", user.username)
    }

    @Test
    fun restore_matchingNames_skipsAuthUpdate() = runTest(mainDispatcherRule.dispatcher) {
        signedInViewModel(profile(username = "tanmay", displayName = "Tanmay V"), authName = "Tanmay V")

        coVerify(exactly = 0) { updateDisplayName(any()) }
    }

    @Test
    fun usernameChanged_checksAvailabilityAfterDebounce() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { checkAvailable("tanmay", UID) } returns UsernameAvailability.Available
        val viewModel = signedInViewModel(null)

        viewModel.onEvent(RemoteSyncEvents.UsernameChanged("tanmay"))
        assertEquals(UsernameAvailability.Checking, viewModel.state.value.usernameAvailability)

        advanceTimeBy(500)
        assertEquals(UsernameAvailability.Available, viewModel.state.value.usernameAvailability)
    }

    @Test
    fun usernameChanged_invalidHandle_skipsNetwork() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = signedInViewModel(null)

        viewModel.onEvent(RemoteSyncEvents.UsernameChanged("ab"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.usernameAvailability is UsernameAvailability.Invalid)
        coVerify(exactly = 0) { checkAvailable(any(), any()) }
    }

    @Test
    fun submit_taken_marksTakenAndKeepsSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { claimUsername(UID, "tanmay", null) } returns UsernameResult.Taken
        val viewModel = signedInViewModel(null)
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.UsernameSubmitted("tanmay", ""))

        assertEquals(UsernameAvailability.Taken, viewModel.state.value.usernameAvailability)
        assertFalse(RemoteSyncUiEvent.UsernameSaved in events)
    }

    @Test
    fun submit_success_updatesProfileAndClosesSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { claimUsername(UID, "tanmay", "Tanmay V") } returns UsernameResult.Success("Tanmay V")
        val viewModel = signedInViewModel(null)
        val events = mutableListOf<RemoteSyncUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(RemoteSyncEvents.UsernameSubmitted("tanmay", "Tanmay V"))

        assertTrue(RemoteSyncUiEvent.UsernameSaved in events)
        assertEquals("tanmay", (viewModel.state.value.userState as UiState.Success).data.username)
        val user = (viewModel.state.value.userState as UiState.Success).data
        assertEquals("Tanmay V", user.displayName)
    }

    private fun profile(username: String?, displayName: String?) =
        RemoteUserData(uid = UID, email = null, displayName = displayName, username = username)

    private companion object {
        const val UID = "uid-123"
    }
}
