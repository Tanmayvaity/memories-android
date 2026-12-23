package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme

/** Nobody is signed in yet. While signing in, [loadingText] replaces the button's label. */
@Composable
fun SignedOutCard(
    onSignInClick: () -> Unit,
    loadingText: String? = null,
) {
    AccountCardSurface {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                AvatarTile {
                    Icon(
                        painter = painterResource(R.drawable.ic_cloud),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    CardTitle(text = "Not signed in")
                    CardText(text = "Your memories are only on this device. Sign in to sync them.")
                }
            }
            SignInButton(onClick = onSignInClick, loadingText = loadingText)
        }
    }
}

@Composable
private fun SignInButton(onClick: () -> Unit, loadingText: String?) {
    val contentColor = LocalContentColor.current
    Button(
        onClick = onClick,
        enabled = loadingText == null,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = contentColor,
            contentColor = Ink,
            disabledContainerColor = contentColor.copy(alpha = 0.14f),
            disabledContentColor = contentColor.copy(alpha = 0.85f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (loadingText != null) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(18.dp)
            )
        }
        Text(
            text = loadingText ?: "Sign in or create account",
            fontWeight = FontWeight.SemiBold
        )
    }
}

@PreviewLightDark
@Composable
private fun SignedOutCardPreview() {
    MemoriesTheme {
        SignedOutCard(onSignInClick = {})
    }
}

@PreviewLightDark
@Composable
private fun SignedOutCardLoadingPreview() {
    MemoriesTheme {
        SignedOutCard(onSignInClick = {}, loadingText = "Signing in…")
    }
}
