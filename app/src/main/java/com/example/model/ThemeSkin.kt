package com.example.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class ThemeSkin(
    val id: String,
    val name: String,
    val description: String,
    val costCoins: Int = 0,
    val costDiamonds: Int = 0,
    val isDefaultUnlocked: Boolean = true,
    val trackBgColors: List<Color>,
    val laneDividerColor: Color,
    val singleTileColors: List<Color>,
    val holdTileColors: List<Color>,
    val bonusTileColors: List<Color>,
    val hitEffectGlowColor: Color,
    val judgmentLineColor: Color
) {
    val trackBrush: Brush
        get() = Brush.verticalGradient(trackBgColors)

    val singleTileBrush: Brush
        get() = Brush.verticalGradient(singleTileColors)

    val holdTileBrush: Brush
        get() = Brush.verticalGradient(holdTileColors)

    val bonusTileBrush: Brush
        get() = Brush.verticalGradient(bonusTileColors)
}

object ThemeSkins {
    val CLASSIC = ThemeSkin(
        id = "classic",
        name = "Classic Piano",
        description = "Timeless grand piano black & white keys with sleek cyan glow",
        costCoins = 0,
        isDefaultUnlocked = true,
        trackBgColors = listOf(Color(0xFF0F111A), Color(0xFF141824)),
        laneDividerColor = Color(0x33FFFFFF),
        singleTileColors = listOf(Color(0xFF1E2235), Color(0xFF101320)),
        holdTileColors = listOf(Color(0xFF00E5FF), Color(0xFF0052D4)),
        bonusTileColors = listOf(Color(0xFFFFD700), Color(0xFFFF8C00)),
        hitEffectGlowColor = Color(0xFF00E5FF),
        judgmentLineColor = Color(0xFF00E5FF)
    )

    val CYBERPUNK = ThemeSkin(
        id = "cyberpunk",
        name = "Neon Cyberpunk",
        description = "High-voltage neon pink & electric cyan futuristic synthwave vibe",
        costCoins = 300,
        isDefaultUnlocked = false,
        trackBgColors = listOf(Color(0xFF0D0221), Color(0xFF190033)),
        laneDividerColor = Color(0x4DFF007F),
        singleTileColors = listOf(Color(0xFFFF007F), Color(0xFF7928CA)),
        holdTileColors = listOf(Color(0xFF00F0FF), Color(0xFF0072FF)),
        bonusTileColors = listOf(Color(0xFFFFEE00), Color(0xFFFF007F)),
        hitEffectGlowColor = Color(0xFFFF007F),
        judgmentLineColor = Color(0xFFFF007F)
    )

    val SAKURA = ThemeSkin(
        id = "sakura",
        name = "Sakura Blossom",
        description = "Delicate Japanese cherry blossom petals and rose gold accents",
        costCoins = 350,
        isDefaultUnlocked = false,
        trackBgColors = listOf(Color(0xFF1C0D18), Color(0xFF2E1026)),
        laneDividerColor = Color(0x40FFA7C4),
        singleTileColors = listOf(Color(0xFFFF758C), Color(0xFFFF7EB3)),
        holdTileColors = listOf(Color(0xFFFFB199), Color(0xFFFF0844)),
        bonusTileColors = listOf(Color(0xFFFFE066), Color(0xFFFF758C)),
        hitEffectGlowColor = Color(0xFFFF80BF),
        judgmentLineColor = Color(0xFFFF80BF)
    )

    val GALAXY = ThemeSkin(
        id = "galaxy",
        name = "Cosmic Galaxy",
        description = "Deep interstellar nebula with purple starlight and supernovas",
        costCoins = 400,
        isDefaultUnlocked = false,
        trackBgColors = listOf(Color(0xFF08071A), Color(0xFF1B1440)),
        laneDividerColor = Color(0x409D4EDD),
        singleTileColors = listOf(Color(0xFF7B2CBF), Color(0xFF3C096C)),
        holdTileColors = listOf(Color(0xFFC77DFF), Color(0xFF5A189A)),
        bonusTileColors = listOf(Color(0xFFE0AAFF), Color(0xFFFFC6FF)),
        hitEffectGlowColor = Color(0xFFC77DFF),
        judgmentLineColor = Color(0xFF9D4EDD)
    )

    val ROYAL_GOLD = ThemeSkin(
        id = "royal_gold",
        name = "Royal Gold",
        description = "Opulent 24k polished gold tiles on rich velvet black",
        costDiamonds = 12,
        isDefaultUnlocked = false,
        trackBgColors = listOf(Color(0xFF12100E), Color(0xFF2B2117)),
        laneDividerColor = Color(0x40FFD700),
        singleTileColors = listOf(Color(0xFFFFD700), Color(0xFFB8860B)),
        holdTileColors = listOf(Color(0xFFFFF099), Color(0xFFDAA520)),
        bonusTileColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFD700)),
        hitEffectGlowColor = Color(0xFFFFD700),
        judgmentLineColor = Color(0xFFFFD700)
    )

    val EMERALD = ThemeSkin(
        id = "emerald",
        name = "Emerald Glow",
        description = "Vibrant glowing mint aurora and jade crystal keys",
        costCoins = 250,
        isDefaultUnlocked = false,
        trackBgColors = listOf(Color(0xFF041C15), Color(0xFF0B3328)),
        laneDividerColor = Color(0x4000F5A0),
        singleTileColors = listOf(Color(0xFF00F5A0), Color(0xFF00D9F5)),
        holdTileColors = listOf(Color(0xFF56CCF2), Color(0xFF2F80ED)),
        bonusTileColors = listOf(Color(0xFFF9D423), Color(0xFFFF4E50)),
        hitEffectGlowColor = Color(0xFF00F5A0),
        judgmentLineColor = Color(0xFF00F5A0)
    )

    val SEEKER_GENESIS = ThemeSkin(
        id = "seeker_genesis",
        name = "Seeker Genesis",
        description = "Solana Purple & Emerald Mint neon with Seed Vault holographic glow",
        costDiamonds = 0,
        costCoins = 0,
        isDefaultUnlocked = true, // Free/default for Seeker Genesis owners
        trackBgColors = listOf(Color(0xFF0E0720), Color(0xFF04181E)),
        laneDividerColor = Color(0x4014F195),
        singleTileColors = listOf(Color(0xFF9945FF), Color(0xFF14F195)),
        holdTileColors = listOf(Color(0xFF14F195), Color(0xFF00C2FF)),
        bonusTileColors = listOf(Color(0xFFFFD700), Color(0xFF9945FF)),
        hitEffectGlowColor = Color(0xFF14F195),
        judgmentLineColor = Color(0xFF9945FF)
    )

    val allSkins = listOf(SEEKER_GENESIS, CLASSIC, CYBERPUNK, SAKURA, GALAXY, ROYAL_GOLD, EMERALD)

    fun getSkinById(id: String): ThemeSkin = allSkins.find { it.id == id } ?: SEEKER_GENESIS
}
