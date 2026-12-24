package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.withResumed
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.memories.feature.feature_other.presentation.HiddenLockActions
import com.example.memories.navigation.TOP_LEVEL_DESTINATIONS
import com.example.memories.navigation.TopLevelScreen

/** Covers the open hidden screen until the lock is passed; cancelling goes to Settings. */
@Composable
fun HiddenLockCover(
    isLocked: Boolean,
    lockActions: HiddenLockActions,
    navController: NavController,
    onLeftRestoredScreen: () -> Unit,
    onRemoveCover: () -> Unit
) {
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            val isTopLevel = TOP_LEVEL_DESTINATIONS.any { entry.destination.hasRoute(it.route::class) }
            if (isTopLevel) onLeftRestoredScreen()
        }
    }

    if (isLocked) {
        LockedCover(
            lockActions = lockActions,
            navController = navController,
            onRemoveCover = onRemoveCover
        )
    }
}

@Composable
private fun LockedCover(
    lockActions: HiddenLockActions,
    navController: NavController,
    onRemoveCover: () -> Unit
) {
    var isLeaving by remember { mutableStateOf(false) }

    // A dialog, because the hidden screen can have its own dialogs and sheets open.
    Dialog(
        onDismissRequest = { isLeaving = true },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setWindowAnimations(0) } // a fade in would show the hidden screen
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {}
    }

    if (isLeaving) {
        LaunchedEffect(Unit) {
            navController.popBackStack(TopLevelScreen.Other, inclusive = false)
            // Resumed once the hidden screen has faded out, so the cover doesn't show it.
            navController.currentBackStackEntry?.lifecycle?.withResumed {}
            onRemoveCover()
        }
    } else {
        HiddenLockPrompt(
            lockActions = lockActions,
            message = "Confirm it's you to keep viewing your hidden memories.",
            onUnlocked = onRemoveCover,
            onCancel = { isLeaving = true }
        )
    }
}
