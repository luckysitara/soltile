package com.example.data

import com.example.audio.AudioBeatAnalyzer
import com.example.data.db.Achievement
import com.example.data.db.CustomSongEntity
import com.example.data.db.GameDao
import com.example.data.db.SongRecord
import com.example.data.db.UnlockedInstrument
import com.example.data.db.UnlockedSkin
import com.example.data.db.UserStats
import com.example.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class GameRepository(
    private val dao: GameDao,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    val songRecords: Flow<List<SongRecord>> = dao.getAllSongRecords()
    val userStats: Flow<UserStats?> = dao.getUserStats()
    val unlockedSkins: Flow<List<UnlockedSkin>> = dao.getUnlockedSkins()
    val unlockedInstruments: Flow<List<UnlockedInstrument>> = dao.getUnlockedInstruments()
    val achievements: Flow<List<Achievement>> = dao.getAllAchievements()
    val customSongs: Flow<List<Song>> = dao.getAllCustomSongs().map { list ->
        list.map { AudioBeatAnalyzer.toSong(it) }
    }

    init {
        scope.launch {
            initializeDefaultsIfNeeded()
        }
    }

    private suspend fun initializeDefaultsIfNeeded() {
        // Init User Stats if not present
        val currentStats = dao.getUserStatsSync()
        if (currentStats == null) {
            dao.insertOrUpdateUserStats(UserStats())
        }

        // Init default skin and instrument
        dao.insertUnlockedSkin(UnlockedSkin("classic"))
        dao.insertUnlockedInstrument(UnlockedInstrument("grand_piano"))

        // Init Song records for default unlocked songs
        SongLibrary.songs.forEach { song ->
            val existing = dao.getSongRecordSync(song.id)
            if (existing == null) {
                dao.insertOrUpdateSongRecord(
                    SongRecord(
                        songId = song.id,
                        isUnlocked = song.isDefaultUnlocked
                    )
                )
            }
        }

        // Init default achievements
        val defaultAchievements = listOf(
            Achievement("first_play", "First Rhythm", "Complete your first piano song", 50, 1, 0, 1),
            Achievement("perfect_streak", "Perfectionist", "Score 50 Perfect hits in a single match", 100, 2, 0, 50),
            Achievement("combo_50", "Rhythm Master", "Reach a 50x Combo Streak", 150, 3, 0, 50),
            Achievement("three_stars", "Starlight Virtuoso", "Earn 3 Stars on any song", 100, 2, 0, 1),
            Achievement("endless_crown", "Endless Royalty", "Earn a Crown in Endless Rush mode", 200, 5, 0, 1),
            Achievement("unlock_theme", "Fashion Maestro", "Unlock a new custom tile theme", 100, 2, 0, 1),
            Achievement("unlock_instrument", "Sound Explorer", "Unlock a new Instrument Sound Pack", 150, 3, 0, 1),
            Achievement("battle_win_3", "PvP Gladiator", "Win 3 1v1 Multiplayer Battles", 300, 5, 0, 3),
            Achievement("song_collector", "Music Maestro", "Unlock 4 songs in your library", 300, 5, 0, 4)
        )
        dao.insertAchievements(defaultAchievements)
    }

    suspend fun recordGameResult(
        songId: String,
        score: Int,
        maxCombo: Int,
        stars: Int,
        crowns: Int,
        accuracy: Float,
        perfectCount: Int
    ): Pair<Int, Boolean> { // returns (earnedCoins, isNewHighScore)
        val existing = dao.getSongRecordSync(songId) ?: SongRecord(songId = songId, isUnlocked = true)
        val isNewHighScore = score > existing.highScore

        val newRecord = existing.copy(
            highScore = maxOf(existing.highScore, score),
            maxCombo = maxOf(existing.maxCombo, maxCombo),
            starsEarned = maxOf(existing.starsEarned, stars),
            crownsEarned = maxOf(existing.crownsEarned, crowns),
            accuracyPercent = maxOf(existing.accuracyPercent, accuracy),
            playCount = existing.playCount + 1
        )
        dao.insertOrUpdateSongRecord(newRecord)

        val stats = dao.getUserStatsSync() ?: UserStats()

        // VIP gives 1.5x coin boost
        val coinMultiplier = if (stats.isVip) 1.5f else 1.0f
        val baseCoins = (score / 15).coerceIn(10, 250)
        val starBonus = stars * 15
        val crownBonus = crowns * 30
        val earnedCoins = ((baseCoins + starBonus + crownBonus) * coinMultiplier).toInt()
        val earnedExp = (score / 10).coerceIn(15, 300)

        var newCoins = stats.coins + earnedCoins
        var newExp = stats.currentExp + earnedExp
        var newLevel = stats.playerLevel
        val expNeeded = newLevel * 150

        if (newExp >= expNeeded) {
            newExp -= expNeeded
            newLevel += 1
            newCoins += 50
        }

        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = newCoins,
                diamonds = stats.diamonds + (if (newLevel > stats.playerLevel) 2 else 0),
                playerLevel = newLevel,
                currentExp = newExp
            )
        )

        // Update Achievements
        updateAchievementProgress("first_play", 1)
        if (stars >= 3) updateAchievementProgress("three_stars", 1)
        if (crowns >= 1) updateAchievementProgress("endless_crown", 1)
        updateAchievementProgress("perfect_streak", perfectCount)
        updateAchievementProgress("combo_50", maxCombo)

        return Pair(earnedCoins, isNewHighScore)
    }

    suspend fun recordBattleResult(won: Boolean, wagerCoins: Int, trophiesDelta: Int): UserStats {
        val stats = dao.getUserStatsSync() ?: UserStats()
        val coinDelta = if (won) wagerCoins else -wagerCoins
        val newCoins = (stats.coins + coinDelta).coerceAtLeast(0)
        val newTrophies = (stats.trophies + trophiesDelta).coerceAtLeast(0)
        val newWins = if (won) stats.battleWins + 1 else stats.battleWins
        val newLosses = if (!won) stats.battleLosses + 1 else stats.battleLosses

        val updated = stats.copy(
            coins = newCoins,
            trophies = newTrophies,
            battleWins = newWins,
            battleLosses = newLosses
        )
        dao.insertOrUpdateUserStats(updated)

        if (won) {
            updateAchievementProgress("battle_win_3", newWins)
        }
        return updated
    }

    suspend fun useDiamondForRevive(): Boolean {
        val stats = dao.getUserStatsSync() ?: return false
        if (stats.isVip) return true // VIP gets free revives
        if (stats.diamonds < 1) return false
        dao.insertOrUpdateUserStats(stats.copy(diamonds = stats.diamonds - 1))
        return true
    }

    suspend fun unlockSong(songId: String, costCoins: Int, costDiamonds: Int): Boolean {
        val stats = dao.getUserStatsSync() ?: return false
        if (stats.coins < costCoins || stats.diamonds < costDiamonds) return false

        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins - costCoins,
                diamonds = stats.diamonds - costDiamonds
            )
        )

        val existing = dao.getSongRecordSync(songId) ?: SongRecord(songId = songId)
        dao.insertOrUpdateSongRecord(existing.copy(isUnlocked = true))

        val allRecords = dao.getAllSongRecords().firstOrNull() ?: emptyList()
        val unlockedCount = allRecords.count { it.isUnlocked } + 1
        updateAchievementProgress("song_collector", unlockedCount)

        return true
    }

    suspend fun unlockSkin(skinId: String, costCoins: Int, costDiamonds: Int): Boolean {
        val stats = dao.getUserStatsSync() ?: return false
        if (stats.coins < costCoins || stats.diamonds < costDiamonds) return false

        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins - costCoins,
                diamonds = stats.diamonds - costDiamonds,
                selectedThemeId = skinId
            )
        )
        dao.insertUnlockedSkin(UnlockedSkin(skinId))
        updateAchievementProgress("unlock_theme", 1)
        return true
    }

    suspend fun selectSkin(skinId: String) {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(stats.copy(selectedThemeId = skinId))
    }

    suspend fun unlockInstrument(instrumentId: String, costCoins: Int): Boolean {
        val stats = dao.getUserStatsSync() ?: return false
        if (stats.coins < costCoins) return false

        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins - costCoins,
                selectedInstrumentId = instrumentId
            )
        )
        dao.insertUnlockedInstrument(UnlockedInstrument(instrumentId))
        updateAchievementProgress("unlock_instrument", 1)
        return true
    }

    suspend fun selectInstrument(instrumentId: String) {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(stats.copy(selectedInstrumentId = instrumentId))
    }

    suspend fun toggleVipStatus(active: Boolean) {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(stats.copy(isVip = active))
    }

    suspend fun claimDailyReward(): Pair<Int, Int>? {
        val stats = dao.getUserStatsSync() ?: return null
        val now = System.currentTimeMillis()

        if (now - stats.lastDailyRewardTimestamp < 20 * 60 * 60 * 1000L) {
            return null // Already claimed today
        }

        val isConsecutive = (now - stats.lastDailyRewardTimestamp) < (48 * 60 * 60 * 1000L)
        val newStreak = if (isConsecutive) (stats.dailyStreak + 1) else 1

        val rewardCoins = 100 + (newStreak * 25).coerceAtMost(300)
        val rewardDiamonds = if (newStreak % 7 == 0) 5 else 1

        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins + rewardCoins,
                diamonds = stats.diamonds + rewardDiamonds,
                dailyStreak = newStreak,
                lastDailyRewardTimestamp = now
            )
        )
        return Pair(rewardCoins, rewardDiamonds)
    }

    suspend fun claimAchievement(achievementId: String): Boolean {
        val list = dao.getAllAchievements().firstOrNull() ?: return false
        val ach = list.find { it.id == achievementId } ?: return false
        if (!ach.isCompleted || ach.isClaimed) return false

        val stats = dao.getUserStatsSync() ?: return false
        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins + ach.rewardCoins,
                diamonds = stats.diamonds + ach.rewardDiamonds
            )
        )
        dao.updateAchievement(ach.copy(isClaimed = true))
        return true
    }

    private suspend fun updateAchievementProgress(achievementId: String, value: Int) {
        val list = dao.getAllAchievements().firstOrNull() ?: return
        val ach = list.find { it.id == achievementId } ?: return
        if (ach.isCompleted) return

        val newProgress = maxOf(ach.progress, value)
        if (newProgress != ach.progress) {
            dao.updateAchievement(ach.copy(progress = newProgress.coerceAtMost(ach.maxProgress)))
        }
    }

    suspend fun connectSeekerWallet(
        walletAddress: String,
        skrUsername: String,
        isSeedVault: Boolean
    ) {
        val stats = dao.getUserStatsSync() ?: UserStats()
        val isFirstConnect = !stats.seekerBonusClaimed
        val bonusCoins = if (isFirstConnect) 500 else 0
        val bonusDiamonds = if (isFirstConnect) 25 else 0

        dao.insertOrUpdateUserStats(
            stats.copy(
                isSeekerConnected = true,
                seekerWalletAddress = walletAddress,
                seekerUsername = skrUsername,
                isSeedVaultProtected = isSeedVault,
                coins = stats.coins + bonusCoins,
                diamonds = stats.diamonds + bonusDiamonds,
                seekerBonusClaimed = true
            )
        )
    }

    suspend fun disconnectSeekerWallet() {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(
            stats.copy(
                isSeekerConnected = false,
                seekerWalletAddress = null,
                seekerUsername = null,
                isSeedVaultProtected = false
            )
        )
    }

    suspend fun updateSeekerUsername(newUsername: String) {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(
            stats.copy(
                seekerUsername = newUsername
            )
        )
    }

    suspend fun updateSettings(
        soundVolume: Float,
        sfxVolume: Float,
        hapticsEnabled: Boolean,
        calibrationOffsetMs: Int
    ) {
        val stats = dao.getUserStatsSync() ?: return
        dao.insertOrUpdateUserStats(
            stats.copy(
                soundVolume = soundVolume,
                sfxVolume = sfxVolume,
                hapticsEnabled = hapticsEnabled,
                calibrationOffsetMs = calibrationOffsetMs
            )
        )
    }

    suspend fun saveCustomSong(entity: CustomSongEntity) {
        dao.insertCustomSong(entity)
        dao.insertOrUpdateSongRecord(
            SongRecord(
                songId = entity.id,
                isUnlocked = true
            )
        )
    }

    suspend fun deleteCustomSong(id: String) {
        dao.deleteCustomSong(id)
    }

    suspend fun getCustomSongById(id: String): Song? {
        val entity = dao.getCustomSongById(id) ?: return null
        return AudioBeatAnalyzer.toSong(entity)
    }
}
