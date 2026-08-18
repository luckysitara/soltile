package com.example.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class SongGenre(val label: String) {
    ALL("All"),
    CLASSICAL("Classical"),
    POP("Pop & Hits"),
    EDM("EDM & Beats"),
    VIRAL("Trending"),
    CHALLENGE("Speed Master"),
    SOLANA_VIP("Seeker VIP"),
    CUSTOM("Uploads & MP3s")
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val genre: SongGenre,
    val difficulty: Int, // 1 to 5
    val bpm: Int,
    val baseSpeed: Float = 1.0f,
    val durationSeconds: Int,
    val unlockCostCoins: Int = 0,
    val unlockCostDiamonds: Int = 0,
    val isDefaultUnlocked: Boolean = true,
    val gradientColors: List<Color>,
    val notes: List<NoteEvent>,
    val audioUrl: String? = null,
    val hasVocalTrack: Boolean = false,
    val backingVolume: Float = 0.8f
) {
    val gradientBrush: Brush
        get() = Brush.linearGradient(gradientColors)
}
