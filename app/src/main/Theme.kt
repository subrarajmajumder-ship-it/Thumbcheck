package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ThumbCheckDarkColorScheme = darkColorScheme(
    primary = StudioCoral,
    onPrimary = TextPrimary,
    primaryContainer = StudioCoralSoft,
    onPrimaryContainer = StudioCoral,
    secondary = StudioMint,
    onSecondary = StudioObsidian,
    secondaryContainer = StudioMintSoft,
    onSecondaryContainer = StudioMint,
    tertiary = StudioAmber,
    onTertiary = StudioObsidian,
    tertiaryContainer = StudioAmberSoft,
    onTertiaryContainer = StudioAmber,
    background = StudioObsidian,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioSurfaceHigh,
    outline = StudioBorder,
    outlineVariant = StudioBorderSubtle,
)

private val ThumbCheckShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun ThumbCheckTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ThumbCheckDarkColorScheme,
        typography = ThumbCheckTypography,
        shapes = ThumbCheckShapes,
        content = content,
    )
}
