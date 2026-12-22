package com.example.memories.feature.feature_other.presentation.screens.about

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.BuildConfig
import com.example.memories.LocalTheme
import com.example.memories.feature.feature_other.presentation.screens.about.components.AboutRows
import com.example.memories.feature.feature_other.presentation.screens.about.components.WhatsNewSheet
import com.example.memories.feature.feature_other.presentation.screens.components.LightStatusBarIcons
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.PROJECT_URL
import com.example.memories.ui.theme.CardDark
import com.example.memories.ui.theme.ClayDark
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextMuted
import com.example.memories.ui.theme.PaperTextSoft

private val builtWith = listOf("Kotlin", "Compose", "Room", "CameraX", "AGSL shaders", "WorkManager")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    // The header stays dark in both themes, so it always uses the dark palette's text colors.
    val headerColor = if (LocalTheme.current) CardDark else Ink
    // Drops the flavor suffix: "1.0-base" shows as "1.0".
    val versionName = BuildConfig.VERSION_NAME.substringBefore("-")
    val version = "Version $versionName · build ${BuildConfig.VERSION_CODE}"
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }

    LightStatusBarIcons()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = headerColor,
                    navigationIconContentColor = PaperText
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box {
                AboutHeader(version = version, modifier = Modifier.background(headerColor))
                LogoTile(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 24.dp)
                        // Half of the tile hangs below the header.
                        .offset(y = 26.dp)
                )
            }
            Column(modifier = Modifier.padding(horizontal = 22.dp)) {
                Spacer(modifier = Modifier.height(40.dp))
                BuiltWith()
                Spacer(modifier = Modifier.height(20.dp))
                AboutRows(
                    version = version,
                    onWhatsNewClick = { showWhatsNew = true },
                    onCreditsClick = {},
                    onSourceClick = { uriHandler.openUri(PROJECT_URL) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboutButton(
                        text = "Feedback",
                        onClick = { uriHandler.openUri("$PROJECT_URL/issues/new") },
                        modifier = Modifier.weight(1f)
                    )
                    AboutButton(
                        text = "Share",
                        onClick = { context.shareProject() },
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "Made in India, mostly at night.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 22.dp)
                )
            }
        }
    }

    if (showWhatsNew) {
        WhatsNewSheet(version = versionName, onDismiss = { showWhatsNew = false })
    }
}

@Composable
private fun AboutHeader(version: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 30.dp)
    ) {
        Text(
            text = version.uppercase(),
            color = PaperTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Memories",
            color = PaperText,
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 54.sp,
            lineHeight = 56.sp,
            letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "A journal that lives on your phone first. Photos, videos and the words " +
                "around them, kept in your hands.",
            color = PaperTextSoft,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            // Leaves room for the logo tile.
            modifier = Modifier.padding(end = 90.dp)
        )
    }
}

@Composable
private fun LogoTile(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (LocalTheme.current) ClayDark else PaperText,
        contentColor = Ink,
        shadowElevation = 8.dp,
        modifier = modifier.size(76.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "M",
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp
            )
        }
    }
}

@Composable
private fun BuiltWith() {
    val colors = MaterialTheme.colorScheme
    Text(
        text = "BUILT WITH",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.8.sp,
        color = colors.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        builtWith.forEach { name ->
            Surface(
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.outline),
        modifier = modifier.height(52.dp)
    ) {
        Text(text = text, color = colors.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

private fun Context.shareProject() {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, PROJECT_URL)
    }
    startActivity(Intent.createChooser(intent, "Share Memories"))
}

@Preview
@Composable
private fun AboutScreenPreview() {
    MemoriesTheme(darkTheme = false) {
        AboutScreen()
    }
}
