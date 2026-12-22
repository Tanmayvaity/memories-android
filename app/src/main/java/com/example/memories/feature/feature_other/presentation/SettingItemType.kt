package com.example.memories.feature.feature_other.presentation

import android.Manifest.permission_group.STORAGE
import androidx.annotation.DrawableRes
import com.example.memories.R

interface SettingItemType {
    val title: String
    val description: String

    @get:DrawableRes
    val icon: Int
    val onClickEvent: SettingClickEvent
}


enum class GeneralSettingType(
    override val title: String,
    override val description: String,
    override val icon: Int,
    override val onClickEvent: SettingClickEvent
) : SettingItemType {
    NOTIFICATION(
        "Notifications", "Manage your notifications", R.drawable.ic_notification,
        SettingClickEvent.NOTIFICATION_ITEM_CLICK
    ),
    CAMERA(
        "Camera", "Capture and composition settings", R.drawable.ic_camera,
        SettingClickEvent.CAMERA_ITEM_CLICK
    ),
    STORAGE(
        "Storage", "View the app's storage information", R.drawable.ic_storage,
        SettingClickEvent.STORAGE_ITEM_CLICK
    ),
    ANALYTICS(
        "Insights", "Charts, streaks and journaling stats", R.drawable.ic_analytics,
        SettingClickEvent.ANALYTICS_ITEM_CLICK
    ),
    HISTORY(
        "View past memories", "Relive your cherished moments", R.drawable.ic_history,
        SettingClickEvent.HISTORY_ITEM_CLICK
    ),
    TAG_INFO(
        "Tags info", "Check and edit your created tags", R.drawable.ic_tag,
        SettingClickEvent.TAG_ITEM_CLICK
    ),
    THEME(
        "Change theme", "Light, dark or system", R.drawable.ic_theme,
        SettingClickEvent.THEME_ITEM_CLICK
    ),
    DATABASE_BACKUP(
        "Database backup", "Take a backup of your database", R.drawable.ic_database_backup,
        SettingClickEvent.DATABASE_BACKUP_ITEM_CLICK
    )
}

enum class PrivacySettingType(
    override val title: String,
    override val description: String,
    override val icon: Int,
    override val onClickEvent: SettingClickEvent
) : SettingItemType {
    HIDDEN_MEMORIES_SETTING(
        "Hidden memories security", "Choose how to protect access", R.drawable.ic_lock,
        SettingClickEvent.HIDDEN_ITEM_CLICK
    ),
    HIDDEN_MEMORIES(
        "Unlock hidden memories", "View your hidden memories", R.drawable.ic_not_hidden,
        SettingClickEvent.HIDDEN_MEMORY_ITEM_CLICK
    ),
    DELETE_ALL_DATA(
        "Delete all data", "Delete everything you have created", R.drawable.ic_delete,
        SettingClickEvent.DELETE_ALL_DATA_ITEM_CLICK
    )
}

enum class AppInfoSettingType(
    override val title: String,
    override val description: String,
    override val icon: Int,
    override val onClickEvent: SettingClickEvent
) : SettingItemType {
    APP_VERSION(
        "App version", "View the app's version", R.drawable.ic_app_version,
        SettingClickEvent.ABOUT_ITEM_CLICK
    ),
    DEVELOPER_INFO(
        "Developer info", "View developer info", R.drawable.ic_developer,
        SettingClickEvent.DEVELOPER_INFO_ITEM_CLICK
    )
}


enum class SettingClickEvent {
    NOTIFICATION_ITEM_CLICK,
    CAMERA_ITEM_CLICK,
    STORAGE_ITEM_CLICK,
    ANALYTICS_ITEM_CLICK,
    DATABASE_BACKUP_ITEM_CLICK,
    THEME_ITEM_CLICK,
    TAG_ITEM_CLICK,
    HISTORY_ITEM_CLICK,
    DELETE_ALL_DATA_ITEM_CLICK,
    HIDDEN_MEMORY_ITEM_CLICK,
    HIDDEN_ITEM_CLICK,
    ABOUT_ITEM_CLICK,
    DEVELOPER_INFO_ITEM_CLICK,
    REMOTE_SYNC_ITEM_CLICK
}





