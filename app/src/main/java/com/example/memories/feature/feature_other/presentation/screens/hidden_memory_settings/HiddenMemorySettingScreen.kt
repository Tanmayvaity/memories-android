package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.R
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.feature.feature_other.presentation.BiometricPromptManager
import com.example.memories.feature.feature_other.presentation.BiometricResult
import com.example.memories.feature.feature_other.presentation.screens.components.PinDismissReason
import com.example.memories.feature.feature_other.presentation.screens.components.PinType
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsRow
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.SetupPinDialog
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.BiometricResultBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.BiometricSheetAction
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.HiddenDataActionSheet
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.LockDurationSheet
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.LockMethodSheet
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.LockedAction
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.PinSuccessBottomSheet
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenMemorySettingEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenMemorySettingScreenState
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenMemorySettingViewModel
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenScreenOneTimeEvent
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.serialization.json.Json


@Composable
fun HiddenMemorySettingRoot(
    onBack: () -> Unit,
    viewModel: HiddenMemorySettingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HiddenMemorySettingScreen(
        onBack = onBack,
        state = state,
        events = viewModel.events,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenMemorySettingScreen(
    onBack: () -> Unit = {},
    state: UiState<HiddenMemorySettingScreenState> = UiState.Loading,
    events: Flow<HiddenScreenOneTimeEvent> = emptyFlow(),
    onEvent: (HiddenMemorySettingEvents) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hidden memories",
                        fontFamily = Fraunces,
                        fontSize = 23.sp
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
        }
    ) { innerPadding ->
        when (state) {
            // Shows no rows before the current lock is known, or a tap would skip it.
            is UiState.Loading, is UiState.Error -> Unit

            is UiState.Success -> HiddenMemorySettingContent(
                state = state.data,
                events = events,
                onEvent = onEvent,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun HiddenMemorySettingContent(
    state: HiddenMemorySettingScreenState,
    events: Flow<HiddenScreenOneTimeEvent>,
    onEvent: (HiddenMemorySettingEvents) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showLockMethodSheet by rememberSaveable { mutableStateOf(false) }
    var showLockDurationSheet by rememberSaveable { mutableStateOf(false) }
    var showPinSetupDialog by rememberSaveable { mutableStateOf(false) }
    var showPinSuccessSheet by rememberSaveable { mutableStateOf(false) }
    var isPinWrong by remember { mutableStateOf(false) }
    var biometricResult by rememberSaveable(
        stateSaver = Saver<BiometricResult?, String>(
            save = { if (it != null) Json.encodeToString(it) else "" },
            restore = { if (it.isNotEmpty()) Json.decodeFromString(it) else null }
        )
    ) {
        mutableStateOf(null)
    }
    // The lock method that is saved once the device confirms it.
    var pendingLockMethod by rememberSaveable { mutableStateOf<LockMethod?>(null) }
    var actionToConfirm by rememberSaveable { mutableStateOf<LockedAction?>(null) }
    // Runs once the current lock is passed.
    var lockedAction by rememberSaveable { mutableStateOf<LockedAction?>(null) }
    val biometricManager = remember(context) {
        (context as? AppCompatActivity)?.let { BiometricPromptManager(it) }
    }

    fun runAction(action: LockedAction) {
        lockedAction = null
        when (action) {
            LockedAction.CHANGE_LOCK_METHOD -> showLockMethodSheet = true
            LockedAction.CHANGE_LOCK_DURATION -> showLockDurationSheet = true
            LockedAction.CHANGE_PIN -> showPinSetupDialog = true
            LockedAction.UNHIDE_ALL -> onEvent(HiddenMemorySettingEvents.UnHideAllHiddenMemories)
            LockedAction.DELETE_ALL -> onEvent(HiddenMemorySettingEvents.DeleteAllHiddenMemories)
        }
    }

    fun showDevicePrompt() {
        val action = lockedAction
        val method = if (action != null) state.currentLockMethod else pendingLockMethod ?: return
        biometricManager?.showBiometricPrompt(
            title = action?.title ?: "Lock hidden memories",
            description = action?.lockMessage ?: method.setupMessage(),
            lockMethod = method
        )
    }

    // Runs the action right away if there is no lock.
    fun askForLock(action: LockedAction) {
        if (state.currentLockMethod == LockMethod.NONE) {
            runAction(action)
        } else {
            lockedAction = action
            // A custom PIN is asked for by the dialog below.
            if (state.currentLockMethod != LockMethod.CUSTOM_PIN) showDevicePrompt()
        }
    }

    LaunchedEffect(Unit) {
        biometricManager?.biometricResults?.collect { result ->
            val action = lockedAction
            if (action != null && result is BiometricResult.AuthenticationSuccess) {
                biometricResult = null
                runAction(action)
                return@collect
            }
            biometricResult = result
            if (result is BiometricResult.AuthenticationSuccess) {
                pendingLockMethod?.let { onEvent(HiddenMemorySettingEvents.SetLockMethod(it)) }
                pendingLockMethod = null
            }
        }
    }
    LaunchedEffect(Unit) {
        events.collect { event ->
            when (event) {
                is HiddenScreenOneTimeEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()

                is HiddenScreenOneTimeEvent.PinChecked -> {
                    if (event.isCorrect) {
                        lockedAction?.let { runAction(it) }
                    } else {
                        isPinWrong = true
                        delay(300)
                        isPinWrong = false
                    }
                }
            }
        }
    }
    val lockSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {}

    HiddenMemorySettingRows(
        state = state,
        modifier = modifier,
        onLockMethodClick = { askForLock(LockedAction.CHANGE_LOCK_METHOD) },
        onLockDurationClick = { askForLock(LockedAction.CHANGE_LOCK_DURATION) },
        onPinClick = { askForLock(LockedAction.CHANGE_PIN) },
        onDataActionClick = { actionToConfirm = it }
    )

    if (showLockMethodSheet) {
        LockMethodSheet(
            current = state.currentLockMethod,
            onDismiss = { showLockMethodSheet = false },
            onSelect = { method ->
                when (method) {
                    LockMethod.NONE -> onEvent(HiddenMemorySettingEvents.SetLockMethod(method))
                    LockMethod.CUSTOM_PIN -> showPinSetupDialog = true
                    LockMethod.DEVICE_BIOMETRIC, LockMethod.DEVICE_PATTERN -> {
                        pendingLockMethod = method
                        showDevicePrompt()
                    }
                }
            }
        )
    }

    if (showLockDurationSheet) {
        LockDurationSheet(
            current = state.currentLockDuration,
            onDismiss = { showLockDurationSheet = false },
            onSelect = { onEvent(HiddenMemorySettingEvents.SetLockDuration(it)) }
        )
    }

    actionToConfirm?.let { action ->
        HiddenDataActionSheet(
            action = action,
            mustTypeDelete = state.currentLockMethod == LockMethod.NONE,
            onDismiss = { actionToConfirm = null },
            onConfirm = { askForLock(action) }
        )
    }

    lockedAction?.let { action ->
        if (state.currentLockMethod == LockMethod.CUSTOM_PIN) {
            SetupPinDialog(
                pinType = PinType.UNLOCK,
                unlockMessage = action.lockMessage,
                hasErrorOccured = isPinWrong,
                onPinChange = { onEvent(HiddenMemorySettingEvents.CheckPin(it)) },
                onDismiss = { reason ->
                    if (reason == PinDismissReason.CANCELLED) lockedAction = null
                }
            )
        }
    }

    if (showPinSetupDialog) {
        SetupPinDialog(
            onPinChange = { onEvent(HiddenMemorySettingEvents.SetCustomPin(it)) },
            onDismiss = { reason ->
                showPinSetupDialog = false
                if (reason == PinDismissReason.SUCCESS) {
                    onEvent(HiddenMemorySettingEvents.SetLockMethod(LockMethod.CUSTOM_PIN))
                    showPinSuccessSheet = true
                }
            }
        )
    }

    if (showPinSuccessSheet) {
        PinSuccessBottomSheet(onDismiss = { showPinSuccessSheet = false })
    }

    biometricResult?.let { result ->
        BiometricResultBottomSheet(
            result = result,
            // Setting a new PIN here would skip the lock that protects the action.
            canUseCustomPin = lockedAction == null
        ) { sheetAction ->
            biometricResult = null
            when (sheetAction) {
                BiometricSheetAction.OPEN_SETTINGS -> {
                    val method = if (lockedAction != null) state.currentLockMethod else pendingLockMethod
                    lockSettingsLauncher.launch(lockSettingsIntent(method))
                    lockedAction = null
                }

                BiometricSheetAction.USE_CUSTOM_PIN -> showPinSetupDialog = true
                BiometricSheetAction.RETRY -> showDevicePrompt()
                BiometricSheetAction.CANCEL, BiometricSheetAction.DISMISS -> lockedAction = null
            }
        }
    }
}

@Composable
private fun HiddenMemorySettingRows(
    state: HiddenMemorySettingScreenState,
    onLockMethodClick: () -> Unit,
    onLockDurationClick: () -> Unit,
    onPinClick: () -> Unit,
    onDataActionClick: (LockedAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        LockStatusCard(lockMethod = state.currentLockMethod)

        SettingsSection {
            ValueRow(
                title = "Lock method",
                value = state.currentLockMethod.title,
                onClick = onLockMethodClick
            )
            ValueRow(
                title = "Lock duration",
                value = state.currentLockDuration.title,
                onClick = onLockDurationClick
            )
            ValueRow(
                title = "Set up or change PIN",
                onClick = onPinClick,
                showDivider = false
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsSection(title = "Data management") {
                SettingsRow(
                    icon = R.drawable.ic_not_hidden,
                    title = LockedAction.UNHIDE_ALL.title,
                    onClick = { onDataActionClick(LockedAction.UNHIDE_ALL) }
                )
                SettingsRow(
                    icon = R.drawable.ic_delete,
                    title = LockedAction.DELETE_ALL.title,
                    onClick = { onDataActionClick(LockedAction.DELETE_ALL) },
                    isDestructive = true,
                    showDivider = false
                )
            }
            Text(
                text = "Note: deleting hidden memories is permanent.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/** The hidden eye on a dark tile, next to how hidden memories are locked right now. */
@Composable
private fun LockStatusCard(lockMethod: LockMethod) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.primary,
                contentColor = colors.onPrimary,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_hidden_thin),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (lockMethod == LockMethod.NONE) "Hidden, but not locked" else "Hidden and locked",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = lockMethod.statusText(),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    letterSpacing = 0.sp,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

/** A row without an icon that shows its current [value] before the arrow. */
@Composable
private fun ValueRow(
    title: String,
    onClick: () -> Unit,
    value: String? = null,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        value?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                letterSpacing = 0.sp,
                color = colors.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_right),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
    }
    if (showDivider) {
        HorizontalDivider(
            color = colors.outlineVariant,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
    }
}

private fun LockMethod.statusText(): String = when (this) {
    LockMethod.DEVICE_BIOMETRIC -> "Use your fingerprint or face to open your hidden memories."
    LockMethod.DEVICE_PATTERN -> "Use your device PIN, pattern or password to open your hidden memories."
    LockMethod.CUSTOM_PIN -> "Use your custom PIN to open your hidden memories."
    LockMethod.NONE -> "Anyone using this phone can open them. Choose a lock method below."
}

private fun LockMethod.setupMessage(): String = when (this) {
    LockMethod.DEVICE_BIOMETRIC -> "Use your fingerprint or face to confirm this lock."
    else -> "Use your device PIN, pattern or password to confirm this lock."
}

private fun lockSettingsIntent(method: LockMethod?): Intent {
    // Android 10 and older can't open the enroll screen, so they get the security settings.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return Intent(Settings.ACTION_SECURITY_SETTINGS)
    val authenticators =
        if (method == LockMethod.DEVICE_PATTERN) DEVICE_CREDENTIAL else BIOMETRIC_STRONG or BIOMETRIC_WEAK
    return Intent(Settings.ACTION_BIOMETRIC_ENROLL)
        .putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, authenticators)
}

@PreviewLightDark
@Composable
private fun HiddenMemorySettingScreenPreview() {
    MemoriesTheme {
        HiddenMemorySettingScreen(
            state = UiState.Success(
                HiddenMemorySettingScreenState(currentLockMethod = LockMethod.DEVICE_BIOMETRIC)
            )
        )
    }
}

