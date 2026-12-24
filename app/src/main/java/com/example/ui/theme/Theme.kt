package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VinylDarkColorScheme = darkColorScheme(
    primary = VinylGold,
    onPrimary = ObsidianCanvas,
    primaryContainer = VinylGoldSoft,
    onPrimaryContainer = VinylGold,
    secondary = MintTurntable,
    onSecondary = ObsidianCanvas,
    secondaryContainer = MintSoft,
    onSecondaryContainer = MintTurntable,
    tertiary = CoralNeon,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = CoralNeon,
    background = ObsidianCanvas,
    onBackground = WarmCream,
    surface = VelvetSurface,
    onSurface = WarmCream,
    surfaceVariant = SleeveCard,
    onSurfaceVariant = MutedLavender,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = SleeveCard,
    surfaceContainerHigh = SleeveCardElevated,
    surfaceContainerHighest = Color(0xFF332E47),
    outline = OutlineSubtle,
    outlineVariant = Color(0xFF282438),
    error = CoralNeon,
    onError = ObsidianCanvas
)

private val VinylShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VinylDarkColorScheme,
        typography = AppTypography,
        shapes = VinylShapes,
        content = content
    )
}
