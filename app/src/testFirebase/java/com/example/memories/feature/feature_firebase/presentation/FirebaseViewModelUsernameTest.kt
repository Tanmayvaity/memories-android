package com.example.memories.feature.feature_firebase.presentation

import com.example.memories.core.domain.model.LocalRetention
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.model.SignUpResult
import com.example.memories.feature.feature_firebase.domain.model.UsernameAvailability
import com.example.memories.feature.feature_firebase.domain.model.UsernameResult
import com.example.memories.feature.feature_firebase.domain.usecase.CheckUsernameAvailableUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.ClaimUsernameUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.GetCurrentUserUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.GetProfileUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.RemoteSyncUseCaseWrapper
import com.example.memories.feature.feature_firebase.domain.usecase.SignInWithEmailAndPasswordUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.CreateUserWithEmailAndPasswordUseCase
import com.example.memories.feature.feature_firebase.domain.usecase.UpdateDisplayNameUseCase
import com.example.memories.util.MainDispatcherRule
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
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
class FirebaseViewModelUsernameTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getCurrentUser = mockk<GetCurrentUserUseCase>()
    private val signIn = mockk<SignInWithEmailAndPasswordUseCase>()
    private val createUser = mockk<CreateUserWithEmailAndPasswordUseCase>()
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

    private val firebaseUser = mockk<FirebaseUser> {
        every { uid } returns UID
        every { email } returns "tanmay@example.com"
        every { displayName } returns null
    }

    init {
        coEvery { updateDisplayName(any()) } returns Result.Success(Unit)
    }

    private fun signedOutViewModel(): FirebaseViewModel {
        every { getCurrentUser() } returns null
        return FirebaseViewModel(useCases, appSettings)
    }

    private fun signedInViewModel(profile: FirebaseUserData?, authName: String? = null): FirebaseViewModel {
        every { getCurrentUser() } returns FirebaseUserData(UID, "tanmay@example.com", authName)
        coEvery { getProfile(UID) } returns Result.Success(profile)
        return FirebaseViewModel(useCases, appSettings)
    }

    @Test
    fun signUp_offersUsernameSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { createUser(any(), any()) } returns SignUpResult.Success(firebaseUser)
        val viewModel = signedOutViewModel()
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.CreateUserEvent("tanmay@example.com", "secret1"))

        assertTrue(FirebaseUiEvent.ShowUsernameSheet in events)
    }

    @Test
    fun signInWithoutUsername_offersUsernameSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns SignUpResult.Success(firebaseUser)
        coEvery { getProfile(UID) } returns Result.Success(null)
        val viewModel = signedOutViewModel()
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertTrue(FirebaseUiEvent.ShowUsernameSheet in events)
    }

    @Test
    fun signInWithUsername_doesNotOfferSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns SignUpResult.Success(firebaseUser)
        coEvery { getProfile(UID) } returns Result.Success(profile(username = "tanmay", displayName = null))
        val viewModel = signedOutViewModel()
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertFalse(FirebaseUiEvent.ShowUsernameSheet in events)
        assertEquals("tanmay", (viewModel.state.value.userState as UiState.Success).data.username)
    }

    @Test
    fun signInWhenProfileReadFails_doesNotOfferSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { signIn(any(), any()) } returns SignUpResult.Success(firebaseUser)
        coEvery { getProfile(UID) } returns Result.Error(IllegalStateException("offline"))
        val viewModel = signedOutViewModel()
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.SignInEvent("tanmay@example.com", "secret1"))

        assertFalse(FirebaseUiEvent.ShowUsernameSheet in events)
        assertFalse(viewModel.state.value.isProfileLoaded)
    }

    @Test
    fun restore_reconcilesAuthNameFromFirestore() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = signedInViewModel(profile(username = "tanmay", displayName = "Tanmay V"), authName = "Old name")

        coVerify { updateDisplayName("Tanmay V") }
        val user = (viewModel.state.value.userState as UiState.Success).data
        assertEquals("Tanmay V", user.displayName)
    }

    @Test
    fun restore_noFirestoreName_clearsAuthName() = runTest(mainDispatcherRule.dispatcher) {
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

        viewModel.onEvent(FirebaseEvents.UsernameChanged("tanmay"))
        assertEquals(UsernameAvailability.Checking, viewModel.state.value.usernameAvailability)

        advanceTimeBy(500)
        assertEquals(UsernameAvailability.Available, viewModel.state.value.usernameAvailability)
    }

    @Test
    fun usernameChanged_invalidHandle_skipsNetwork() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = signedInViewModel(null)

        viewModel.onEvent(FirebaseEvents.UsernameChanged("ab"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.usernameAvailability is UsernameAvailability.Invalid)
        coVerify(exactly = 0) { checkAvailable(any(), any()) }
    }

    @Test
    fun submit_taken_marksTakenAndKeepsSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { claimUsername(UID, "tanmay", null) } returns UsernameResult.Taken
        val viewModel = signedInViewModel(null)
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.UsernameSubmitted("tanmay", ""))

        assertEquals(UsernameAvailability.Taken, viewModel.state.value.usernameAvailability)
        assertFalse(FirebaseUiEvent.UsernameSaved in events)
    }

    @Test
    fun submit_success_updatesProfileAndClosesSheet() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { claimUsername(UID, "tanmay", "Tanmay V") } returns UsernameResult.Success("Tanmay V")
        val viewModel = signedInViewModel(null)
        val events = mutableListOf<FirebaseUiEvent>()
        backgroundScope.launch { viewModel.oneTimeUiEvents.collect { events += it } }

        viewModel.onEvent(FirebaseEvents.UsernameSubmitted("tanmay", "Tanmay V"))

        assertTrue(FirebaseUiEvent.UsernameSaved in events)
        assertEquals("tanmay", (viewModel.state.value.userState as UiState.Success).data.username)
        val user = (viewModel.state.value.userState as UiState.Success).data
        assertEquals("Tanmay V", user.displayName)
    }

    private fun profile(username: String?, displayName: String?) =
        FirebaseUserData(uid = UID, email = null, displayName = displayName, username = username)

    private companion object {
        const val UID = "uid-123"
    }
}
