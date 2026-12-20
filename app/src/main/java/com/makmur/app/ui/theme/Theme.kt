package com.makmur.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MakMurColorScheme = lightColorScheme(
    primary = MakMurGreen,
    onPrimary = MakMurWhite,

    primaryContainer = MakMurGreenLight,
    onPrimaryContainer = MakMurGreenDark,

    secondary = MakMurGreenDark,
    onSecondary = MakMurWhite,
    secondaryContainer = MakMurGreenLight,
    onSecondaryContainer = MakMurGreenDark,

    tertiary = MakMurGreenDark,
    onTertiary = MakMurWhite,
    tertiaryContainer = MakMurGreenLight,
    onTertiaryContainer = MakMurGreenDark,

    background = MakMurBackground,
    onBackground = MakMurTextPrimary,

    surface = MakMurWhite,
    onSurface = MakMurTextPrimary,

    surfaceVariant = MakMurBackground,
    onSurfaceVariant = MakMurTextSecondary,
    surfaceContainerLowest = MakMurWhite,
    surfaceContainerLow = MakMurWhite,
    surfaceContainer = MakMurWhite,
    surfaceContainerHigh = MakMurWhite,
    surfaceContainerHighest = MakMurBackground,

    outline = MakMurOutline,
    outlineVariant = MakMurBorder,

    error = MakMurError,
    onError = MakMurWhite
)

@Composable
fun MakMurTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MakMurColorScheme,
        typography = Typography,
        content = content
    )
}