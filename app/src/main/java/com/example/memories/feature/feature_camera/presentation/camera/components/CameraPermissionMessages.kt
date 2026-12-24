package com.example.memories.feature.feature_camera.presentation.camera.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.ui.theme.CardDark
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextSoft

/** Shown behind Android's own permission dialog, near the top because the dialog covers the middle. */
@Composable
fun CameraPermissionHint(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .widthIn(max = 340.dp)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PermissionIcon(icon = R.drawable.ic_camera, size = 64.dp, corner = 22.dp, iconSize = 28.dp)
        Spacer(modifier = Modifier.height(14.dp))
        CameraPermissionReason()
    }
}

/** Fills the camera while its permission is denied; blocked means only settings can change it. */
@Composable
fun CameraPermissionMessage(
    isBlocked: Boolean,
    onAllow: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .widthIn(max = 340.dp)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PermissionIcon(icon = R.drawable.ic_camera, size = 72.dp, corner = 24.dp, iconSize = 30.dp)
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Camera access is off",
            color = PaperText,
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = 31.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        CameraPermissionReason()
        Spacer(modifier = Modifier.height(26.dp))
        PermissionButton(
            text = if (isBlocked) "Open settings" else "Allow camera",
            onClick = if (isBlocked) onOpenSettings else onAllow,
            modifier = Modifier.height(52.dp)
        )
        if (isBlocked) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Turn on Camera under Permissions.",
                color = PaperTextSoft,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Lies over the preview in video mode, because recording needs the microphone. */
@Composable
fun MicrophonePermissionCard(
    isBlocked: Boolean,
    onAllow: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardDark, RoundedCornerShape(20.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PermissionIcon(icon = R.drawable.ic_mic, size = 42.dp, corner = 14.dp, iconSize = 22.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "Microphone access is off",
                color = PaperText,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Videos are recorded with sound.",
                color = PaperTextSoft,
                fontSize = 13.sp,
                lineHeight = 17.sp
            )
        }
        PermissionButton(
            text = if (isBlocked) "Settings" else "Allow",
            onClick = if (isBlocked) onOpenSettings else onAllow,
            contentPadding = PaddingValues(horizontal = 16.dp)
        )
    }
}

@Composable
private fun CameraPermissionReason() {
    Text(
        text = "Memories needs the camera to take photos and videos.",
        color = PaperTextSoft,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun PermissionIcon(
    @DrawableRes icon: Int,
    size: Dp,
    corner: Dp,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(PaperText.copy(alpha = 0.12f), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = PaperText,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun PermissionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 28.dp)
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PaperText, contentColor = Ink),
        contentPadding = contentPadding
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview
@Composable
private fun CameraPermissionMessagePreview() {
    MemoriesTheme {
        CameraPermissionMessage(isBlocked = true, onAllow = {}, onOpenSettings = {})
    }
}

@Preview
@Composable
private fun MicrophonePermissionCardPreview() {
    MemoriesTheme {
        MicrophonePermissionCard(isBlocked = false, onAllow = {}, onOpenSettings = {})
    }
}
