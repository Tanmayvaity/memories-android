package com.example.memories.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Light: ink on warm paper. Clay (tertiary) is for actions only.
private val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = PaperQuiet,
    onPrimaryContainer = Ink,

    secondary = InkSoft,
    onSecondary = Paper,
    secondaryContainer = PaperQuiet,
    onSecondaryContainer = InkSoft,

    tertiary = Clay,
    onTertiary = OnClay,
    tertiaryContainer = ClayTint,
    onTertiaryContainer = ClayDeep,

    error = ClayDeep,
    onError = Paper,
    errorContainer = FailedTint,
    onErrorContainer = ClayDeep,

    background = Paper,
    onBackground = Ink,

    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperQuiet,
    onSurfaceVariant = InkSoft,

    outline = InkLine,
    outlineVariant = InkHairline,

    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = PaperText,

    surfaceTint = Ink,
    scrim = Ink,

    surfaceContainerLowest = Paper,
    surfaceContainerLow = PaperCard,
    surfaceContainer = PaperCard,
    surfaceContainerHigh = Paper,
    surfaceContainerHighest = PaperQuiet
)

// Dark: paper text on ink, accents re-stepped for contrast.
private val DarkColorScheme = darkColorScheme(
    primary = PaperText,
    onPrimary = Ink,
    primaryContainer = QuietDark,
    onPrimaryContainer = PaperText,

    secondary = PaperTextSoft,
    onSecondary = Ink,
    secondaryContainer = QuietDark,
    onSecondaryContainer = PaperTextSoft,

    tertiary = ClayDark,
    onTertiary = Ink,
    tertiaryContainer = ClayTintDark,
    onTertiaryContainer = OnClayTintDark,

    error = FailedDark,
    onError = Ink,
    errorContainer = FailedTintDark,
    onErrorContainer = FailedDark,

    background = Ink,
    onBackground = PaperText,

    surface = Ink,
    onSurface = PaperText,
    surfaceVariant = QuietDark,
    onSurfaceVariant = PaperTextSoft,

    outline = PaperLine,
    outlineVariant = PaperHairline,

    inverseSurface = PaperText,
    inverseOnSurface = Ink,
    inversePrimary = Ink,

    surfaceTint = PaperText,
    scrim = ScrimDark,

    surfaceContainerLowest = Ink,
    surfaceContainerLow = CardDark,
    surfaceContainer = CardDark,
    surfaceContainerHigh = SheetDark,
    surfaceContainerHighest = QuietDark
)

@Composable
fun MemoriesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}