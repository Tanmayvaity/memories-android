package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.feature.feature_remote_sync.domain.model.ProviderLinkAction
import com.example.memories.feature.feature_remote_sync.domain.model.SocialProvider
import com.example.memories.ui.theme.MemoriesTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkProviderSheet(
    provider: SocialProvider,
    action: ProviderLinkAction,
    email: String? = null,
    isLoading: Boolean = false,
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val colors = MaterialTheme.colorScheme
    val account = if (email.isNullOrBlank()) "your account" else email
    val actionLabel = "${action.confirmLabel} ${provider.displayName}"

    RemoteSyncSheet(onDismiss = onDismiss, sheetState = sheetState) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .background(colors.secondaryContainer, RoundedCornerShape(15.dp))
        ) {
            Icon(
                painter = painterResource(provider.iconRes),
                contentDescription = null,
                tint = if (provider.tintWithTheme) colors.onSecondaryContainer else Color.Unspecified,
                modifier = Modifier.size(21.dp)
            )
        }
        SheetHeading(
            title = "$actionLabel?",
            description = when (action) {
                ProviderLinkAction.CONNECT ->
                    "You'll be able to sign in to $account with ${provider.displayName} as well. " +
                            "Either way lands on the same memories."

                ProviderLinkAction.DISCONNECT ->
                    "You won't be able to sign in with ${provider.displayName} any more. Your " +
                            "memories stay, and your email and password still work."
            },
            modifier = Modifier.padding(top = 16.dp)
        )
        SheetButtons(
            confirmText = actionLabel,
            onCancel = onDismiss,
            onConfirm = onConfirm,
            isLoading = isLoading,
            cancelEnabled = !isLoading,
            modifier = Modifier.padding(top = 22.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun LinkProviderSheetLinkPreview() {
    MemoriesTheme {
        LinkProviderSheet(
            provider = SocialProvider.GOOGLE,
            action = ProviderLinkAction.CONNECT,
            email = "john.doe@gmail.com"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun LinkProviderSheetUnlinkPreview() {
    MemoriesTheme {
        LinkProviderSheet(
            provider = SocialProvider.GITHUB,
            action = ProviderLinkAction.DISCONNECT,
            email = "john.doe@gmail.com"
        )
    }
}
