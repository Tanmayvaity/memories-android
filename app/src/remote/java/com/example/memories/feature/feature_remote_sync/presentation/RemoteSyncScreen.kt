package com.example.memories.feature.feature_remote_sync.presentation

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSwitchRow
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsValueRow
import com.example.memories.feature.feature_remote_sync.domain.model.ProviderLinkAction
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.SocialProvider
import com.example.memories.feature.feature_remote_sync.presentation.components.AccountCard
import com.example.memories.feature.feature_remote_sync.presentation.components.AuthSheet
import com.example.memories.feature.feature_remote_sync.presentation.components.LinkProviderSheet
import com.example.memories.feature.feature_remote_sync.presentation.components.LinkedAccountsCard
import com.example.memories.feature.feature_remote_sync.presentation.components.LocalRetentionSheet
import com.example.memories.feature.feature_remote_sync.presentation.components.LogoutSheet
import com.example.memories.feature.feature_remote_sync.presentation.components.SignedOutCard
import com.example.memories.feature.feature_remote_sync.presentation.components.UsernameSheet
import com.example.memories.feature.feature_remote_sync.presentation.components.displayTitle
import com.example.memories.feature.feature_remote_sync.presentation.components.label
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun RemoteSyncRoot(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewModel: RemoteSyncViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var isCredentialsError by remember { mutableStateOf(false) }
    var showUsernameSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.oneTimeUiEvents.collect { event ->
            when (event) {
                is RemoteSyncUiEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                RemoteSyncUiEvent.InvalidCredentials -> isCredentialsError = true
                RemoteSyncUiEvent.ShowUsernameSheet -> showUsernameSheet = true
                RemoteSyncUiEvent.UsernameSaved -> showUsernameSheet = false
            }
        }
    }

    RemoteSyncScreen(
        modifier = modifier,
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        isCredentialsError = isCredentialsError,
        onCredentialsErrorCleared = { isCredentialsError = false },
        showUsernameSheet = showUsernameSheet,
        onShowUsernameSheetChange = { showUsernameSheet = it },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteSyncScreen(
    modifier: Modifier = Modifier,
    state: RemoteSyncState = RemoteSyncState(),
    onEvent: (RemoteSyncEvents) -> Unit = {},
    onBack: () -> Unit = {},
    isCredentialsError: Boolean = false,
    onCredentialsErrorCleared: () -> Unit = {},
    showUsernameSheet: Boolean = false,
    onShowUsernameSheetChange: (Boolean) -> Unit = {},
) {
    var showLogoutSheet by rememberSaveable { mutableStateOf(false) }
    var showAuthSheet by rememberSaveable { mutableStateOf(false) }
    var showRetentionSheet by rememberSaveable { mutableStateOf(false) }
    var connectedProviders by rememberSaveable(stateSaver = ConnectedProvidersSaver) {
        mutableStateOf(emptySet())
    }
    var pendingLink by rememberSaveable(stateSaver = PendingLinkSaver) {
        mutableStateOf<PendingLink?>(null)
    }

    val signedInUser = (state.userState as? UiState.Success)?.data

    LaunchedEffect(state.isSignedIn) {
        if (state.isSignedIn) {
            showAuthSheet = false
            showLogoutSheet = false
        } else {
            onShowUsernameSheetChange(false)
        }
    }

    if (showLogoutSheet) {
        LogoutSheet(
            email = signedInUser?.email.orEmpty(),
            onConfirmLogout = {
                onEvent(RemoteSyncEvents.LogoutEvent)
                showLogoutSheet = false
            },
            onDismiss = { showLogoutSheet = false }
        )
    }

    if (showAuthSheet) {
        AuthSheet(
            authMode = state.authMode,
            onAuthModeChange = { mode ->
                onCredentialsErrorCleared()
                onEvent(RemoteSyncEvents.AuthModeChanged(mode))
            },
            isLoading = state.isAuthLoading,
            isCredentialsError = isCredentialsError,
            onCredentialsErrorCleared = onCredentialsErrorCleared,
            onSubmit = { mode, email, password ->
                when (mode) {
                    AuthMode.LOGIN -> onEvent(RemoteSyncEvents.SignInEvent(email, password))
                    AuthMode.REGISTER -> onEvent(RemoteSyncEvents.CreateUserEvent(email, password))
                }
            },
            onSocialSignIn = { showAuthSheet = false },
            onForgotPassword = { /* TODO */ },
            onDismiss = {
                onCredentialsErrorCleared()
                showAuthSheet = false
            }
        )
    }

    if (showUsernameSheet && signedInUser != null) {
        UsernameSheet(
            defaultName = signedInUser.displayTitle(),
            currentUsername = signedInUser.username,
            currentDisplayName = signedInUser.displayName,
            availability = state.usernameAvailability,
            isSaving = state.isSavingUsername,
            onUsernameChange = { onEvent(RemoteSyncEvents.UsernameChanged(it)) },
            onSave = { username, displayName ->
                onEvent(RemoteSyncEvents.UsernameSubmitted(username, displayName))
            },
            onDismiss = {
                onEvent(RemoteSyncEvents.UsernameChanged(""))
                onShowUsernameSheetChange(false)
            },
        )
    }

    if (showRetentionSheet) {
        LocalRetentionSheet(
            current = state.localRetention,
            onSave = { retention ->
                onEvent(RemoteSyncEvents.LocalRetentionChanged(retention))
                showRetentionSheet = false
            },
            onDismiss = { showRetentionSheet = false }
        )
    }

    pendingLink?.let { pending ->
        LinkProviderSheet(
            provider = pending.provider,
            action = pending.action,
            email = signedInUser?.email.orEmpty(),
            onConfirm = {
                // TODO: link/unlink the credential.
                connectedProviders = when (pending.action) {
                    ProviderLinkAction.CONNECT -> connectedProviders + pending.provider
                    ProviderLinkAction.DISCONNECT -> connectedProviders - pending.provider
                }
                pendingLink = null
            },
            onDismiss = { pendingLink = null }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Remote sync",
                        fontFamily = Fraunces,
                        fontSize = 25.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (state.isSignedIn) {
                SignOutButton(onClick = { showLogoutSheet = true })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 20.dp)
        ) {
            AnimatedContent(
                targetState = state.userState,
                // Only signing in or out swaps the card; loading and username edits update it in place.
                contentKey = { it is UiState.Success },
                label = "accountCard"
            ) { userState ->
                when (userState) {
                    is UiState.Success -> AccountCard(
                        user = userState.data,
                        canSetUsername = state.isProfileLoaded && userState.data.username == null,
                        onUsernameClick = { onShowUsernameSheetChange(true) }
                    )

                    is UiState.Loading, is UiState.Error, null -> SignedOutCard(
                        onSignInClick = { showAuthSheet = true },
                        loadingText = when {
                            !state.isAuthLoading -> null
                            state.authMode == AuthMode.REGISTER -> "Creating account…"
                            else -> "Signing in…"
                        }
                    )
                }
            }

            AnimatedVisibility(visible = state.isSignedIn) {
                Column {
                    SectionLabel(text = "Sign-in methods")
                    LinkedAccountsCard(
                        email = signedInUser?.email.orEmpty(),
                        connectedProviders = connectedProviders,
                        onProviderAction = { provider, action ->
                            pendingLink = PendingLink(provider = provider, action = action)
                        }
                    )
                    Text(
                        text = "You can unlink any method you like. You'll always need at least one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp)
                    )
                }
            }

            SectionLabel(text = "Sync")
            SettingsSection {
                SettingsSwitchRow(
                    title = "Sync over cellular",
                    description = "Sync when Wi-Fi is unavailable",
                    checked = state.syncOverCellular,
                    onCheckedChange = { onEvent(RemoteSyncEvents.SyncOverCellularChanged(it)) }
                )
                SettingsSwitchRow(
                    title = "Sync hidden memories",
                    description = "Hidden items stay on this device by default",
                    checked = state.syncHiddenMemories,
                    onCheckedChange = { onEvent(RemoteSyncEvents.SyncHiddenMemoriesChanged(it)) }
                )
                SettingsValueRow(
                    title = "Keep memories on this device",
                    value = state.localRetention.label(),
                    onClick = { showRetentionSheet = true },
                    showDivider = false
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(start = 2.dp, top = 22.dp, bottom = 10.dp)
            .semantics { heading() }
    )
}

@Composable
private fun SignOutButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, colors.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "Sign out", fontWeight = FontWeight.SemiBold)
        }
    }
}

private data class PendingLink(
    val provider: SocialProvider,
    val action: ProviderLinkAction,
)

private val ConnectedProvidersSaver = listSaver<Set<SocialProvider>, String>(
    save = { providers -> providers.map { it.name } },
    restore = { names -> names.map { SocialProvider.valueOf(it) }.toSet() }
)

private val PendingLinkSaver = listSaver<PendingLink?, String>(
    save = { pending -> pending?.let { listOf(it.provider.name, it.action.name) }.orEmpty() },
    restore = { saved ->
        if (saved.isEmpty()) null
        else PendingLink(
            provider = SocialProvider.valueOf(saved[0]),
            action = ProviderLinkAction.valueOf(saved[1])
        )
    }
)

@PreviewLightDark
@Preview(showBackground = true, name = "Signed in")
@Composable
private fun RemoteSyncScreenPreview() {
    MemoriesTheme {
        RemoteSyncScreen(
            state = RemoteSyncState(
                authMode = AuthMode.LOGIN,
                userState = UiState.Success(
                    RemoteUserData(
                        uid = "preview-user-123",
                        email = "tanmay@example.com",
                        displayName = "Tanmay",
                    )
                ),
            ),
        )
    }
}

@Preview(showBackground = true, name = "Authenticating")
@Composable
private fun RemoteSyncScreenAuthenticatingPreview() {
    MemoriesTheme {
        RemoteSyncScreen(
            state = RemoteSyncState(
                authMode = AuthMode.LOGIN,
                userState = UiState.Loading,
            ),
        )
    }
}

@Preview(showBackground = true, name = "Signed out")
@Composable
private fun RemoteSyncScreenSignedOutPreview() {
    MemoriesTheme {
        RemoteSyncScreen(state = RemoteSyncState())
    }
}
