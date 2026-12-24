package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Midnight Vinyl Lounge Palette
val ObsidianCanvas = Color(0xFF111018)
val VelvetSurface = Color(0xFF181622)
val SleeveCard = Color(0xFF211E2E)
val SleeveCardElevated = Color(0xFF2A263A)
val OutlineSubtle = Color(0xFF39344E)

val VinylGold = Color(0xFFFFB627)
val VinylGoldSoft = Color(0xFF3A2D12)
val CoralNeon = Color(0xFFFF5E6C)
val CoralSoft = Color(0xFF3D1920)
val MintTurntable = Color(0xFF2CE5B5)
val MintSoft = Color(0xFF10342C)
val ElectricViolet = Color(0xFF9C7CFF)
val SkyWave = Color(0xFF4CC9F0)

val WarmCream = Color(0xFFF7F1E3)
val MutedLavender = Color(0xFFA7A0C2)
val DimSlate = Color(0xFF777091)

val PlayerPalette = listOf(
    VinylGold,
    MintTurntable,
    CoralNeon,
    SkyWave,
    ElectricViolet,
    Color(0xFFFF924C)
)

fun decadeAccentColor(decade: Int): Color = when (decade) {
    1960 -> Color(0xFFE09F3E)
    1970 -> Color(0xFFFF8243)
    1980 -> Color(0xFFFF5E6C)
    1990 -> Color(0xFF9C7CFF)
    2000 -> Color(0xFF4CC9F0)
    2010 -> Color(0xFF2CE5B5)
    2020 -> Color(0xFFFFB627)
    else -> VinylGold
}
