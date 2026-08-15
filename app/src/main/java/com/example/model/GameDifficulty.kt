package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameDifficulty(
    val id: String,
    val label: String,
    val speedMultiplier: Float,
    val scoreMultiplier: Float,
    val hitWindowMultiplier: Float,
    val badgeColor: Color,
    val tagText: String,
    val description: String
) {
    EASY(
        id = "easy",
        label = "Easy",
        speedMultiplier = 0.72f,
        scoreMultiplier = 1.0f,
        hitWindowMultiplier = 1.25f,
        badgeColor = Color(0xFF10B981), // Emerald
        tagText = "1.0x Score • Relaxed Speed",
        description = "Relaxed tempo and generous hit windows. Perfect for beginners and warm-ups."
    ),
    MEDIUM(
        id = "medium",
        label = "Medium",
        speedMultiplier = 1.0f,
        scoreMultiplier = 1.5f,
        hitWindowMultiplier = 1.0f,
        badgeColor = Color(0xFF38BDF8), // Cyan
        tagText = "1.5x Score • Standard Speed",
        description = "Balanced tempo and classic rhythm challenge with 1.5x bonus score multiplier."
    ),
    HARD(
        id = "hard",
        label = "Hard",
        speedMultiplier = 1.42f,
        scoreMultiplier = 2.0f,
        hitWindowMultiplier = 0.80f,
        badgeColor = Color(0xFFF43F5E), // Neon Rose
        tagText = "2.0x Score • High Speed Master",
        description = "Lightning-fast tiles and tight precision timing. Maximum score reward!"
    );

    companion object {
        fun fromId(id: String): GameDifficulty {
            return values().firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEDIUM
        }
    }
}
