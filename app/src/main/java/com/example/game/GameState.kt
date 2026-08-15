package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.model.GameDifficulty
import com.example.model.NoteEvent
import com.example.model.Pitch
import com.example.model.Song
import com.example.model.TileType

enum class Judgment(val label: String, val baseScore: Int, val color: Color) {
    PERFECT("PERFECT!", 3, Color(0xFFFFD700)),
    GREAT("GREAT!", 2, Color(0xFF00E5FF)),
    GOOD("GOOD", 1, Color(0xFF00E676)),
    MISS("MISS", 0, Color(0xFFFF1744))
}

enum class GameStatus {
    WAITING_FOR_START,
    PLAYING,
    PAUSED,
    REVIVE_CHANCE,
    GAME_OVER,
    SONG_CLEARED,
    BATTLE_VICTORY,
    BATTLE_DEFEAT
}

data class ActiveTile(
    val noteEvent: NoteEvent,
    var positionY: Float,       // Top Y coordinate in normalized 0.0..1.0 screen space
    val height: Float,          // Height in normalized screen space
    var isHit: Boolean = false,
    var isHolding: Boolean = false,
    var isCompleted: Boolean = false,
    var isMissed: Boolean = false,
    var holdProgress: Float = 0f
) {
    val bottomY: Float
        get() = positionY + height
}

data class HitParticle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val alpha: Float,
    val maxLifeMs: Long = 400L,
    val createdAt: Long = System.currentTimeMillis()
)

data class FloatingJudgment(
    val id: Long,
    val judgment: Judgment,
    val x: Float,
    val y: Float,
    val createdAt: Long = System.currentTimeMillis()
)

data class FloatingTaunt(
    val id: Long,
    val emoji: String,
    val isFromOpponent: Boolean,
    val x: Float,
    val y: Float,
    val createdAt: Long = System.currentTimeMillis()
)

data class GameUiState(
    val song: Song,
    val difficulty: GameDifficulty = GameDifficulty.MEDIUM,
    val status: GameStatus = GameStatus.WAITING_FOR_START,
    val countdownNumber: Int = 3,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val perfectHits: Int = 0,
    val greatHits: Int = 0,
    val goodHits: Int = 0,
    val totalNotesHit: Int = 0,
    val totalNotesInBaseSong: Int = 0,
    val speedMultiplier: Float = 1.0f,
    val stars: Int = 0,             // 0 to 3
    val crowns: Int = 0,            // 0 to 3
    val progress: Float = 0f,       // 0.0 to 1.0 (or >1.0 in endless rush)
    val isEndlessRush: Boolean = false,
    val activeTiles: List<ActiveTile> = emptyList(),
    val hitParticles: List<HitParticle> = emptyList(),
    val floatingJudgments: List<FloatingJudgment> = emptyList(),
    val floatingTaunts: List<FloatingTaunt> = emptyList(),
    val missedLane: Int? = null,
    val hasUsedRevive: Boolean = false,
    val reviveCountdownSeconds: Int = 5,
    val earnedCoins: Int = 0,
    val isNewHighScore: Boolean = false,
    val invulnerabilityShield: Boolean = false,

    // 1v1 Battle Mode States
    val isBattleMode: Boolean = false,
    val opponentName: String = "",
    val opponentScore: Int = 0,
    val opponentCombo: Int = 0,
    val opponentAvatarEmoji: String = "🎵",
    val opponentIsDefeated: Boolean = false,
    val wagerCoins: Int = 0,
    val trophiesAtStake: Int = 0,
    val battleResultTrophies: Int = 0
) {
    val accuracyPercent: Float
        get() {
            val totalJudged = perfectHits + greatHits + goodHits + (if (status == GameStatus.GAME_OVER) 1 else 0)
            if (totalJudged == 0) return 100f
            val weightedScore = (perfectHits * 100f) + (greatHits * 80f) + (goodHits * 50f)
            return (weightedScore / (totalJudged * 100f) * 100f).coerceIn(0f, 100f)
        }

    val comboMultiplier: Float
        get() {
            val streakMultiplier = when {
                combo >= 50 -> 3.0f
                combo >= 25 -> 2.0f
                combo >= 10 -> 1.5f
                else -> 1.0f
            }
            return streakMultiplier * difficulty.scoreMultiplier
        }
}
