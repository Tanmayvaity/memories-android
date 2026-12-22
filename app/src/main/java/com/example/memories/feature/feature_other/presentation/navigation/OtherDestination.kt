package com.example.memories.feature.feature_other.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.memories.feature.feature_other.presentation.screens.about.AboutScreen
import com.example.memories.feature.feature_other.presentation.screens.camera_settings.CameraSettingsRoot
import com.example.memories.feature.feature_other.presentation.screens.delete_all_data.DeleteAllDataRoot
import com.example.memories.feature.feature_other.presentation.screens.developer_info.DeveloperInfoRoot
import com.example.memories.feature.feature_other.presentation.screens.OtherRoot
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.HiddenMemorySettingRoot
import com.example.memories.feature.feature_other.presentation.screens.manage_media.ManageMediaRoot
import com.example.memories.feature.feature_other.presentation.screens.analytics.AnalyticsRoot
import com.example.memories.feature.feature_other.presentation.screens.storage.StorageRoot
import com.example.memories.navigation.AppScreen
import com.example.memories.navigation.TopLevelScreen

fun NavGraphBuilder.createOtherGraph(
    navController: NavHostController,
    onBottomBarVisibilityChange: (Boolean) -> Unit,
) {
    composable<TopLevelScreen.Other> {
        onBottomBarVisibilityChange(true)
        OtherRoot(
            onNavigateToTags = { route ->
                navController.navigate(route)
            },
            onNavigateToSettingsScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToAboutScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToDeveloperInfoScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToDeleteAllDataScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToHistoryScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToBackupScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToHiddenMemorySettingScreen = { route ->
                navController.navigate(route)
            },
            onNavigateToHiddenMemory = { route ->
                navController.navigate(route)
            },
            onNavigateToStorage = { route ->
                navController.navigate(route)
            },
            onNavigateToCameraSettings = { route ->
                navController.navigate(route)
            },
            onNavigateToAnalytics = { route ->
                navController.navigate(route)
            },
            onNavigateToRemoteSync = { route ->
                navController.navigate(route)
            },
            onBottomBarVisibilityToggle = { visibility ->
                onBottomBarVisibilityChange(visibility)
            }
        )
    }

    composable<AppScreen.CameraSettings> {
        onBottomBarVisibilityChange(false)
        CameraSettingsRoot(
            onBack = {
                navController.popBackStack()
            }
        )
    }

    composable<AppScreen.About> {
        onBottomBarVisibilityChange(false)
        AboutScreen(
            onBack = {
                navController.popBackStack()
            },
        )
    }

    composable<AppScreen.DeveloperInfo> {
        onBottomBarVisibilityChange(false)
        DeveloperInfoRoot(
            onBack = {
                navController.popBackStack()
            }
        )
    }

    composable<AppScreen.DeleteAllData> {
        onBottomBarVisibilityChange(false)
        DeleteAllDataRoot(
            onBack = {
                navController.popBackStack()
            }
        )
    }

    composable<AppScreen.HiddenMemorySetting> {
        onBottomBarVisibilityChange(false)
        HiddenMemorySettingRoot(
            onBack = {
                navController.popBackStack()
            }
        )
    }

    composable<AppScreen.Analytics> {
        onBottomBarVisibilityChange(false)
        AnalyticsRoot(
            onBack = { navController.popBackStack() },
            onNavigateToTagWithMemory = { route -> navController.navigate(route) }
        )
    }

    composable<AppScreen.Storage> {
        onBottomBarVisibilityChange(false)
        StorageRoot(
            onBack = {
                navController.popBackStack()
            },
            onNavigateToMemoryDetail = { memoryId ->
                navController.navigate(AppScreen.MemoryDetail(memoryId))
            },
            onNavigateToManageMedia = {
                navController.navigate(AppScreen.ManageMedia)
            }
        )
    }

    composable<AppScreen.ManageMedia> {
        onBottomBarVisibilityChange(false)
        ManageMediaRoot(
            onBack = {
                navController.popBackStack()
            },
            onNavigateToMediaEdit = { uri ->
                navController.navigate(AppScreen.MediaEdit)
                navController.getBackStackEntry(AppScreen.MediaEdit)
                    .savedStateHandle["preload_media_uri"] = uri
            },
            onNavigateToMemoryDetail = { memoryId ->
                navController.navigate(AppScreen.MemoryDetail(memoryId))
            }
        )
    }


}