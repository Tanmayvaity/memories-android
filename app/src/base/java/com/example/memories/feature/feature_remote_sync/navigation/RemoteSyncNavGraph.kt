package com.example.memories.feature.feature_remote_sync.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController

const val IS_REMOTE_SYNC_ENABLED = false

fun NavGraphBuilder.createRemoteSyncGraph(
    navController: NavHostController,
    onBottomBarVisibilityChange: (Boolean) -> Unit,
) = Unit
