package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_records")
data class SongRecord(
    @PrimaryKey val songId: String,
    val highScore: Int = 0,
    val maxCombo: Int = 0,
    val starsEarned: Int = 0, // 0 to 3 stars
    val crownsEarned: Int = 0, // 0 to 3 crowns (for endless rush)
    val accuracyPercent: Float = 0f,
    val playCount: Int = 0,
    val isUnlocked: Boolean = false
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 200, // generous starter coins
    val diamonds: Int = 10,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val trophies: Int = 350, // 1v1 Battle arena trophies
    val isVip: Boolean = false,
    val playerLevel: Int = 1,
    val currentExp: Int = 0,
    val selectedThemeId: String = "classic",
    val selectedInstrumentId: String = "grand_piano",
    val lastDailyRewardTimestamp: Long = 0L,
    val dailyStreak: Int = 0,
    val soundVolume: Float = 1.0f,
    val sfxVolume: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val calibrationOffsetMs: Int = 0,
    val battleWins: Int = 0,
    val battleLosses: Int = 0,
    // Solana Seeker Device & MWA Wallet Integration
    val isSeekerConnected: Boolean = false,
    val seekerWalletAddress: String? = null,
    val seekerUsername: String? = null, // e.g. "precious.skr"
    val isSeedVaultProtected: Boolean = false,
    val seekerBonusClaimed: Boolean = false
) {
    val displayName: String
        get() = if (!seekerUsername.isNullOrBlank()) {
            if (seekerUsername.endsWith(".skr")) seekerUsername else "$seekerUsername.skr"
        } else if (!seekerWalletAddress.isNullOrBlank()) {
            "${seekerWalletAddress.take(4).lowercase()}_seeker.skr"
        } else {
            "seeker_player.skr"
        }
}

@Entity(tableName = "unlocked_skins")
data class UnlockedSkin(
    @PrimaryKey val skinId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "unlocked_instruments")
data class UnlockedInstrument(
    @PrimaryKey val instrumentId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val rewardDiamonds: Int,
    val progress: Int = 0,
    val maxProgress: Int = 1,
    val isClaimed: Boolean = false
) {
    val isCompleted: Boolean
        get() = progress >= maxProgress
}

@Entity(tableName = "custom_songs")
data class CustomSongEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val bpm: Int,
    val difficulty: Int,
    val audioUriString: String,
    val chartNotesData: String, // serialized compact note representation
    val gradientColorHexes: String = "#9945FF,#14F195",
    val importedAt: Long = System.currentTimeMillis()
)
