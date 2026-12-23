package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_remote_sync.domain.model.ProviderLinkAction
import com.example.memories.feature.feature_remote_sync.domain.model.SocialProvider
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

/** The ways to sign in: email and password, which every account has, then each provider. */
@Composable
fun LinkedAccountsCard(
    email: String,
    connectedProviders: Set<SocialProvider>,
    onProviderAction: (SocialProvider, ProviderLinkAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    SettingsSection(modifier = modifier) {
        SignInMethodRow(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_mail),
                    contentDescription = null,
                    tint = colors.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            },
            title = "Email and password",
            description = email
        ) {
            LinkedPill()
        }
        SocialProvider.entries.forEach { provider ->
            val isLinked = provider in connectedProviders
            val action = if (isLinked) ProviderLinkAction.DISCONNECT else ProviderLinkAction.CONNECT
            HorizontalDivider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(horizontal = 15.dp)
            )
            SignInMethodRow(
                icon = {
                    Icon(
                        painter = painterResource(provider.iconRes),
                        contentDescription = null,
                        tint = if (provider.tintWithTheme) colors.onSecondaryContainer else Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                },
                title = provider.displayName,
                description = if (isLinked) "Linked" else "Not linked yet"
            ) {
                OutlinedButton(
                    onClick = { onProviderAction(provider, action) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = action.confirmLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SignInMethodRow(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    trailing: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .background(colors.secondaryContainer, RoundedCornerShape(12.dp))
        ) {
            icon()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        trailing()
    }
}

@Composable
private fun LinkedPill() {
    val isDark = LocalTheme.current
    Text(
        text = "Linked",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (isDark) SageDark else SageDeep,
        modifier = Modifier
            .background(if (isDark) SageTintDark else SageTint, CircleShape)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    )
}

@PreviewLightDark
@Composable
private fun LinkedAccountsCardPreview() {
    MemoriesTheme {
        LinkedAccountsCard(
            email = "tanmay@example.com",
            connectedProviders = setOf(SocialProvider.GITHUB),
            onProviderAction = { _, _ -> }
        )
    }
}
