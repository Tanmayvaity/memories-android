package com.example.memories.feature.feature_notifications.presentation

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.core.data.data_source.notification.NotificationService
import com.example.memories.core.util.createSettingsIntent
import com.example.memories.core.util.formatTime
import com.example.memories.feature.feature_notifications.presentation.components.PermissionWarning
import com.example.memories.feature.feature_notifications.presentation.components.ReminderTimePickerDialog
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSwitchRow
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun NotificationSettingsRoot(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewmodel: NotificationsScreenViewModel = hiltViewModel()
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()

    NotificationSettingsScreen(
        onBack = onBack,
        state = state,
        onEvent = viewmodel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    onBack: () -> Unit = {},
    state: NotificationsScreenState = NotificationsScreenState(),
    onEvent: (NotificationsEvents) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var canScheduleExactAlarms by remember { mutableStateOf(false) }
    var isCheckingPermission by remember { mutableStateOf(true) }
    var isDailyReminderChannelAllowed by remember { mutableStateOf(true) }
    var isOnThisDayChannelAllowed by remember { mutableStateOf(true) }
    var isNotificationPermissionAllowed by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canScheduleExactAlarms = canScheduleExactAlarmsCompat(context)
                isDailyReminderChannelAllowed = isChannelAllowed(context, NotificationService.DAILY_REMINDER_CHANNEL)
                isOnThisDayChannelAllowed = isChannelAllowed(context, NotificationService.ON_THIS_DAY_CHANNEL)
                isCheckingPermission = false
                isNotificationPermissionAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                } else true

                if(!isNotificationPermissionAllowed){
                    onEvent(NotificationsEvents.SetAllNotifications(false))
                    return@LifecycleEventObserver
                }

                if(!isDailyReminderChannelAllowed || !canScheduleExactAlarms){
                    onEvent(NotificationsEvents.SetReminderNotification(false))
                }
                if(!isOnThisDayChannelAllowed){
                    onEvent(NotificationsEvents.SetOnThisDayNotification(false))
                }

            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val canUseReminders = !isCheckingPermission && canScheduleExactAlarms &&
            isDailyReminderChannelAllowed && isNotificationPermissionAllowed

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifications",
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSection {
                SettingsSwitchRow(
                    title = "Enable all notifications",
                    description = "Globally pause or resume all alerts",
                    checked = state.allNotificationsEnabled,
                    enabled = isNotificationPermissionAllowed && isOnThisDayChannelAllowed && isDailyReminderChannelAllowed && !isCheckingPermission,
                    onCheckedChange = { onEvent(NotificationsEvents.SetAllNotifications(it)) },
                    showDivider = false
                )
            }

            if (!isCheckingPermission) {
                when {
                    !isNotificationPermissionAllowed -> PermissionWarning(
                        text = "Notifications are turned off for Memories.",
                        onManageClick = { createSettingsIntent(context) }
                    )

                    !canScheduleExactAlarms -> PermissionWarning(
                        text = "Exact alarm permission is required for daily reminders.",
                        onManageClick = { openExactAlarmSettings(context) }
                    )

                    !isDailyReminderChannelAllowed || !isOnThisDayChannelAllowed -> PermissionWarning(
                        text = "Some notifications are turned off for Memories.",
                        onManageClick = { createSettingsIntent(context) }
                    )
                }
            }

            SettingsSection(title = "My memories") {
                SettingsSwitchRow(
                    title = "On this day",
                    description = "See what happened on this date in previous years.",
                    checked = state.onThisDayNotificationEnabled,
                    enabled = isNotificationPermissionAllowed && isOnThisDayChannelAllowed && !isCheckingPermission,
                    onCheckedChange = { onEvent(NotificationsEvents.SetOnThisDayNotification(it)) }
                )
                SettingsSwitchRow(
                    title = "Reminders",
                    description = "Get nudged to record a memory if you haven't in a while.",
                    checked = state.reminderNotificationEnabled,
                    enabled = canUseReminders,
                    onCheckedChange = { onEvent(NotificationsEvents.SetReminderNotification(it)) }
                )
                ReminderTimeRow(
                    time = formatTime(state.reminderHour, state.reminderMinute, format = "h:mm a"),
                    enabled = canUseReminders,
                    onClick = { showTimePicker = true }
                )
            }

            SettingsSection(title = "Updates & offers") {
                SettingsSwitchRow(
                    title = "App updates",
                    description = "Stay informed about new features and improvements.",
                    checked = false,
                    // Not built yet.
                    enabled = false,
                    onCheckedChange = {},
                    showDivider = false
                )
            }
        }

        if (showTimePicker) {
            ReminderTimePickerDialog(
                initialHour = state.reminderHour,
                initialMinute = state.reminderMinute,
                onDismiss = { showTimePicker = false },
                onConfirm = { hour, minute ->
                    onEvent(NotificationsEvents.SetReminderTime(hour, minute))
                    showTimePicker = false
                }
            )
        }
    }
}

@Composable
private fun ReminderTimeRow(
    time: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reminder time",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.weight(1f)
        )
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = colors.secondaryContainer,
            contentColor = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp)
            )
        }
    }
}

private fun canScheduleExactAlarmsCompat(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        context.startActivity(intent)
    }
}

private fun isChannelAllowed(context : Context,channel : String) : Boolean{
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channel = notificationManager.getNotificationChannel(channel)

    return channel?.importance != NotificationManager.IMPORTANCE_NONE
}


@Preview(showBackground = true)
@PreviewDynamicColors
@Composable
fun NotificationSettingsScreenPreview() {
    MemoriesTheme {
        NotificationSettingsScreen()
    }
}