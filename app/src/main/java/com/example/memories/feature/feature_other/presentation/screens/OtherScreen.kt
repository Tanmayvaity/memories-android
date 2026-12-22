package com.example.memories.feature.feature_other.presentation.screens

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.R
import com.example.memories.core.domain.model.SyncSummary
import com.example.memories.core.presentation.MenuItem
import com.example.memories.core.presentation.ThemeEvents
import com.example.memories.core.presentation.ThemeViewModel
import com.example.memories.core.util.RevealBottomBarWhenNotScrollable
import com.example.memories.feature.feature_remote_sync.navigation.IS_REMOTE_SYNC_ENABLED
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.feature.feature_other.presentation.AppInfoSettingType
import com.example.memories.feature.feature_other.presentation.BiometricPromptManager
import com.example.memories.feature.feature_other.presentation.BiometricResult
import com.example.memories.feature.feature_other.presentation.GeneralSettingType
import com.example.memories.feature.feature_other.presentation.PrivacySettingType
import com.example.memories.feature.feature_other.presentation.SettingClickEvent
import com.example.memories.feature.feature_other.presentation.SettingItemType
import com.example.memories.feature.feature_other.presentation.ThemeTypes
import com.example.memories.feature.feature_other.presentation.screens.components.LockMethodRequiredBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.components.RemoteSyncCard
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsRow
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.ThemeBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.components.PinDismissReason
import com.example.memories.feature.feature_other.presentation.screens.components.PinType
import com.example.memories.feature.feature_other.presentation.screens.components.SetupPinDialog
import com.example.memories.feature.feature_other.presentation.viewmodels.OtherEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.OtherState
import com.example.memories.feature.feature_other.presentation.viewmodels.OtherViewModel
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.delay


const val TAG = "OtherScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherRoot(
    onNavigateToTags: (AppScreen.Tags) -> Unit,
    onNavigateToSettingsScreen: (AppScreen.NotificationSettings) -> Unit,
    onNavigateToAboutScreen: (AppScreen.About) -> Unit,
    onNavigateToDeveloperInfoScreen: (AppScreen.DeveloperInfo) -> Unit,
    onNavigateToDeleteAllDataScreen: (AppScreen.DeleteAllData) -> Unit,
    onNavigateToHistoryScreen: (AppScreen.History) -> Unit,
    onNavigateToBackupScreen: (AppScreen.Backup) -> Unit,
    onNavigateToHiddenMemorySettingScreen: (AppScreen.HiddenMemorySetting) -> Unit,
    onNavigateToHiddenMemory: (AppScreen.HiddenMemory) -> Unit,
    onNavigateToStorage: (AppScreen.Storage) -> Unit,
    onNavigateToCameraSettings: (AppScreen.CameraSettings) -> Unit,
    onNavigateToAnalytics: (AppScreen.Analytics) -> Unit,
    onNavigateToRemoteSync: (AppScreen.RemoteSync) -> Unit,
    onBottomBarVisibilityToggle : (Boolean) -> Unit,
    themeViewModel: ThemeViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(),
    otherViewModel: OtherViewModel = hiltViewModel()
) {
    val themeState by themeViewModel.isDarkModeEnabled.collectAsStateWithLifecycle()
    val checkingPinValidity by otherViewModel.isLoading.collectAsStateWithLifecycle()
    val state by otherViewModel.state.collectAsStateWithLifecycle()
    var showThemeBottomSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as AppCompatActivity
    var showCustomPinDialog by remember { mutableStateOf(false) }
    val biometricManager = remember(activity) {
        BiometricPromptManager(activity)
    }



    var customPinError by remember { mutableStateOf(false) }
    var showLockMethodRequiredSheet by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        biometricManager.biometricResults.collect { result ->
            if(result is BiometricResult.AuthenticationSuccess && state.lockMethod != null){
                onNavigateToHiddenMemory(AppScreen.HiddenMemory)
                return@collect
            }else if(result !is BiometricResult.AuthenticationError){
                showLockMethodRequiredSheet = true
            }
        }
    }

    LaunchedEffect(Unit) {
        otherViewModel.event.collect {  outcome ->
            if(outcome){
                onNavigateToHiddenMemory(AppScreen.HiddenMemory)
                delay(100)
                showCustomPinDialog = false
                customPinError = false
            }
            if(!outcome){
                customPinError = true
                delay(300)
                customPinError = false
            }
        }
    }

    LaunchedEffect(Unit) {
        otherViewModel.settingEvent.collect { event ->
            when (event) {
                SettingClickEvent.NOTIFICATION_ITEM_CLICK -> {
                    onNavigateToSettingsScreen(AppScreen.NotificationSettings)
                }

                SettingClickEvent.CAMERA_ITEM_CLICK -> {
                    onNavigateToCameraSettings(AppScreen.CameraSettings)
                }

                SettingClickEvent.STORAGE_ITEM_CLICK -> {
                    onNavigateToStorage(AppScreen.Storage)
                }

                SettingClickEvent.ANALYTICS_ITEM_CLICK -> {
                    onNavigateToAnalytics(AppScreen.Analytics)
                }

                SettingClickEvent.DATABASE_BACKUP_ITEM_CLICK -> {
                    onNavigateToBackupScreen(AppScreen.Backup)
                }

                SettingClickEvent.THEME_ITEM_CLICK -> {
                    showThemeBottomSheet = true
                }

                SettingClickEvent.TAG_ITEM_CLICK -> {
                    onNavigateToTags(AppScreen.Tags)
                }

                SettingClickEvent.HISTORY_ITEM_CLICK -> {
                    onNavigateToHistoryScreen(AppScreen.History)
                }

                SettingClickEvent.DELETE_ALL_DATA_ITEM_CLICK -> {
                    onNavigateToDeleteAllDataScreen(AppScreen.DeleteAllData)
                }

                SettingClickEvent.ABOUT_ITEM_CLICK -> {
                    onNavigateToAboutScreen(AppScreen.About)
                }

                SettingClickEvent.DEVELOPER_INFO_ITEM_CLICK -> {
                    onNavigateToDeveloperInfoScreen(AppScreen.DeveloperInfo)
                }

                SettingClickEvent.REMOTE_SYNC_ITEM_CLICK -> {
                    onNavigateToRemoteSync(AppScreen.RemoteSync)
                }

                SettingClickEvent.HIDDEN_ITEM_CLICK -> {
                    onNavigateToHiddenMemorySettingScreen(AppScreen.HiddenMemorySetting)
                }

                SettingClickEvent.HIDDEN_MEMORY_ITEM_CLICK -> {
                    when(state.lockMethod){
                        LockMethod.DEVICE_BIOMETRIC , LockMethod.DEVICE_PATTERN -> {
                            biometricManager.showBiometricPrompt(
                                title = "Unlock Hidden Memories",
                                description = "Use your fingerprint, face, PIN, or pattern to unlock hidden memories",
                                lockMethod = state.lockMethod!!
                            )
                        }
                        LockMethod.CUSTOM_PIN -> {
                            showCustomPinDialog = true
                        }
                        LockMethod.NONE -> {
                            onNavigateToHiddenMemory(AppScreen.HiddenMemory)
                        }
                        null -> {}
                    }

                }

            }

        }
    }

    OtherScreen(
        onSettingEvent = otherViewModel::settingClickEvent,
        state = state,
        onBottomBarVisibilityToggle = onBottomBarVisibilityToggle
    )


    if (showThemeBottomSheet) {
        ThemeBottomSheet(
            btnText = "Apply Theme",
            heading = "Change Theme",
            subHeading = "Choose your prefered theme",
            isDarkMode = themeState,
            onApplyTheme = {
                showThemeBottomSheet = false
                themeViewModel.onEvent(
                    ThemeEvents.SetTheme
                )
            },
            themeOptions = listOf(
                MenuItem(
                    title = "Light Mode",
                    icon = R.drawable.ic_light_mode,
                    iconContentDescription = "Light Mode Icon",
                    onClick = {
                        themeViewModel.onEvent(
                            ThemeEvents.ChangeThemeType(
                                ThemeTypes.LIGHT

                            )
                        )
                    }
                ),
                MenuItem(
                    title = "Dark Mode",
                    icon = R.drawable.ic_night_mode,
                    iconContentDescription = "Dark Mode Icon",
                    onClick = {
                        themeViewModel.onEvent(
                            ThemeEvents.ChangeThemeType(
                                ThemeTypes.DARK

                            )
                        )
                    }
                ),
            ),
            onDismiss = {
                showThemeBottomSheet = false
            }
        )

    }


    if(showCustomPinDialog){
        SetupPinDialog(
            onDismiss = { reason ->
                if( reason == PinDismissReason.CANCELLED){
                    showCustomPinDialog = false
                }

            },
            pinType = PinType.UNLOCK,
            onPinChange = { inputPin ->
                otherViewModel.onEvent(
                    OtherEvents.CheckPinValidity(inputPin)
                )
            },
            hasErrorOccured = customPinError,
            showChecking = checkingPinValidity

        )
    }
    if(showLockMethodRequiredSheet){
        LockMethodRequiredBottomSheet(
            onDismiss = {
                showLockMethodRequiredSheet = false
            },
            onGoToSettings = {
                showLockMethodRequiredSheet = false
                otherViewModel.settingClickEvent(SettingClickEvent.HIDDEN_ITEM_CLICK)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherScreen(
    onSettingEvent: (SettingClickEvent) -> Unit = {},
    state: OtherState = OtherState(),
    onBottomBarVisibilityToggle: (Boolean) -> Unit = {},
    showRemoteSync: Boolean = IS_REMOTE_SYNC_ENABLED
) {
    val scrollState = rememberScrollState()

    RevealBottomBarWhenNotScrollable(scrollState) {
        onBottomBarVisibilityToggle(true)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontFamily = Fraunces,
                        fontSize = 32.sp,
                        lineHeight = 36.sp
                    )
                },
                expandedHeight = 76.dp,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(state = scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (showRemoteSync) {
                RemoteSyncCard(
                    status = state.syncStatusText(),
                    onClick = { onSettingEvent(SettingClickEvent.REMOTE_SYNC_ITEM_CLICK) }
                )
            }
            SettingsSection(title = "General") {
                SettingRows(items = GeneralSettingType.entries, state = state, onSettingEvent = onSettingEvent)
            }
            SettingsSection(title = "Privacy and security") {
                SettingRows(items = PrivacySettingType.entries, state = state, onSettingEvent = onSettingEvent)
            }
            SettingsSection(title = "App info") {
                SettingRows(items = AppInfoSettingType.entries, state = state, onSettingEvent = onSettingEvent)
            }
        }
    }
}

@Composable
private fun SettingRows(
    items: List<SettingItemType>,
    state: OtherState,
    onSettingEvent: (SettingClickEvent) -> Unit
) {
    items.forEachIndexed { index, item ->
        val isHiddenMemories = item == PrivacySettingType.HIDDEN_MEMORIES
        SettingsRow(
            icon = item.icon,
            title = item.title,
            description = if (isHiddenMemories) state.unlockText() else item.description,
            onClick = { onSettingEvent(item.onClickEvent) },
            highlighted = isHiddenMemories,
            isLoading = isHiddenMemories && state.lockMethod == null,
            showDivider = index != items.lastIndex
        )
    }
}

private fun OtherState.unlockText(): String = when (lockMethod) {
    null -> ""
    LockMethod.DEVICE_BIOMETRIC -> "Fingerprint or face"
    LockMethod.DEVICE_PATTERN -> "Device PIN, pattern or password"
    LockMethod.CUSTOM_PIN -> "Custom PIN"
    LockMethod.NONE -> "No lock set"
}

private fun OtherState.syncStatusText(): String = when {
    // Settings are still loading, so we can't tell yet whether someone is signed in.
    lockMethod == null -> ""
    syncSummary == null -> "Not signed in"
    syncSummary.isUploading -> "Signed in · syncing ${syncSummary.pendingCount}"
    syncSummary.pendingCount > 0 -> "Signed in · ${syncSummary.pendingCount} waiting to sync"
    else -> "Signed in · all synced"
}

@Preview
@Composable
private fun OtherScreenPreview() {
    MemoriesTheme(darkTheme = false) {
        OtherScreen(
            state = OtherState(
                lockMethod = LockMethod.DEVICE_BIOMETRIC,
                syncSummary = SyncSummary(pendingCount = 0)
            ),
            showRemoteSync = true
        )
    }
}
