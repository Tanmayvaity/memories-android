package com.example.memories.feature.feature_remote_sync.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.memories.feature.feature_remote_sync.presentation.RemoteSyncRoot
import com.example.memories.navigation.AppScreen

const val IS_REMOTE_SYNC_ENABLED = true

fun NavGraphBuilder.createRemoteSyncGraph(
    navController: NavHostController,
    onBottomBarVisibilityChange: (Boolean) -> Unit,
) {
    composable<AppScreen.RemoteSync> {
        onBottomBarVisibilityChange(false)
        RemoteSyncRoot(
            onBack = { navController.popBackStack() }
        )
    }
}
