package com.example.model

import androidx.compose.ui.graphics.Color

enum class InstrumentType(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val emoji: String,
    val badgeColor: Color,
    val unlockCostCoins: Int = 0
) {
    GRAND_PIANO(
        id = "grand_piano",
        displayName = "Grand Piano",
        subtitle = "Acoustic concert grand with rich natural harmonics",
        emoji = "🎹",
        badgeColor = Color(0xFF00E5FF),
        unlockCostCoins = 0
    ),
    ELECTRIC_SYNTH(
        id = "electric_synth",
        displayName = "EDM Synth",
        subtitle = "Fat resonant saw-waves with electronic bass power",
        emoji = "⚡",
        badgeColor = Color(0xFFFF2A85),
        unlockCostCoins = 150
    ),
    MUSIC_BOX(
        id = "music_box",
        displayName = "Music Box",
        subtitle = "Dreamy crystalline bells with pure harmonic chime",
        emoji = "✨",
        badgeColor = Color(0xFFFFD700),
        unlockCostCoins = 120
    ),
    CHIPTUNE_8BIT(
        id = "chiptune_8bit",
        displayName = "8-Bit Arcade",
        subtitle = "Vintage retro square-wave chiptune with vibrato",
        emoji = "👾",
        badgeColor = Color(0xFF00E676),
        unlockCostCoins = 200
    ),
    ACOUSTIC_GUITAR(
        id = "acoustic_guitar",
        displayName = "Acoustic Guitar",
        subtitle = "Warm acoustic nylon & steel plucks with woody decay",
        emoji = "🎸",
        badgeColor = Color(0xFFFF9100),
        unlockCostCoins = 250
    );

    companion object {
        fun fromId(id: String): InstrumentType {
            return values().firstOrNull { it.id == id } ?: GRAND_PIANO
        }
    }
}
