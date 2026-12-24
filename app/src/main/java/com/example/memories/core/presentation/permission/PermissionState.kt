package com.example.memories.core.presentation.permission

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

sealed class PermissionStatus {
    object NotAsked : PermissionStatus()
    object Granted : PermissionStatus()
    object Denied : PermissionStatus()
    object Blocked : PermissionStatus()
}

class PermissionState(
    val status: PermissionStatus,
    val request: () -> Unit
)

/** Tracks one permission; the status updates after a request and on return from settings. */
@Composable
fun rememberPermissionState(permission: AppPermission): PermissionState {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var status by remember(permission) {
        mutableStateOf(
            if (context.hasPermission(permission)) PermissionStatus.Granted
            else PermissionStatus.NotAsked
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        status = when {
            isGranted -> PermissionStatus.Granted
            // True after the first "Don't allow": Android will still show its dialog
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, permission.manifest
            ) -> PermissionStatus.Denied
            else -> PermissionStatus.Blocked
        }
    }

    LifecycleResumeEffect(permission) {
        if (context.hasPermission(permission)) status = PermissionStatus.Granted
        onPauseOrDispose {}
    }

    return PermissionState(
        status = status,
        request = { launcher.launch(permission.manifest) }
    )
}
