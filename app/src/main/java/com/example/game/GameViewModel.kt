package com.example.game

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.BackingTrackPlayer
import com.example.audio.PianoAudioEngine
import com.example.data.GameRepository
import com.example.model.GameDifficulty
import com.example.model.NoteEvent
import com.example.model.Pitch
import com.example.model.Song
import com.example.model.TileType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(
    private val repository: GameRepository,
    private val audioEngine: PianoAudioEngine,
    private val context: Context,
    private val backingPlayer: BackingTrackPlayer = BackingTrackPlayer(context)
) : ViewModel() {

    companion object {
        const val HIT_LINE_Y = 0.80f
        const val BASE_TILE_HEIGHT = 0.16f
        const val HIT_WINDOW_PERFECT = 0.055f
        const val HIT_WINDOW_GREAT = 0.11f
        const val HIT_WINDOW_GOOD = 0.19f
    }

    private val _uiState = MutableStateFlow<GameUiState?>(null)
    val uiState: StateFlow<GameUiState?> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var countdownJob: Job? = null
    private var reviveTimerJob: Job? = null
    private var opponentSimulationJob: Job? = null

    private var noteQueue = mutableListOf<NoteEvent>()
    private var baseSongNoteCount = 0
    private var currentSongCycle = 0
    private var lastFrameNanos = 0L

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun startSong(song: Song, difficulty: GameDifficulty = GameDifficulty.MEDIUM) {
        stopGame()
        baseSongNoteCount = song.notes.size
        currentSongCycle = 1

        backingPlayer.loadSong(song)
        val initialTiles = setupSongTiles(song, startYOffset = HIT_LINE_Y)

        _uiState.value = GameUiState(
            song = song,
            difficulty = difficulty,
            status = GameStatus.WAITING_FOR_START,
            totalNotesInBaseSong = baseSongNoteCount,
            speedMultiplier = song.baseSpeed,
            activeTiles = initialTiles
        )
    }

    fun startBattleMatch(
        song: Song,
        difficulty: GameDifficulty,
        opponentName: String,
        opponentAvatar: String,
        wagerCoins: Int,
        trophiesAtStake: Int
    ) {
        stopGame()
        baseSongNoteCount = song.notes.size
        currentSongCycle = 1

        backingPlayer.loadSong(song)
        val initialTiles = setupSongTiles(song, startYOffset = HIT_LINE_Y)

        _uiState.value = GameUiState(
            song = song,
            difficulty = difficulty,
            status = GameStatus.WAITING_FOR_START,
            totalNotesInBaseSong = baseSongNoteCount,
            speedMultiplier = song.baseSpeed,
            activeTiles = initialTiles,
            isBattleMode = true,
            opponentName = opponentName,
            opponentAvatarEmoji = opponentAvatar,
            wagerCoins = wagerCoins,
            trophiesAtStake = trophiesAtStake
        )
    }

    private fun setupSongTiles(song: Song, startYOffset: Float? = null): List<ActiveTile> {
        val spacing = 0.24f
        var currentY = startYOffset ?: HIT_LINE_Y
        val tiles = mutableListOf<ActiveTile>()

        song.notes.forEach { note ->
            val height = if (note.tileType == TileType.HOLD) {
                BASE_TILE_HEIGHT + (note.durationBeats * 0.20f)
            } else {
                BASE_TILE_HEIGHT
            }

            tiles.add(
                ActiveTile(
                    noteEvent = note,
                    positionY = currentY - height,
                    height = height
                )
            )
            currentY -= (note.durationBeats * spacing).coerceAtLeast(0.18f)
        }
        return tiles
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        opponentSimulationJob?.cancel()
        lastFrameNanos = System.nanoTime()

        gameLoopJob = viewModelScope.launch {
            while (true) {
                val currentNanos = System.nanoTime()
                val deltaSeconds = ((currentNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastFrameNanos = currentNanos

                updatePhysics(deltaSeconds)
                delay(16) // ~60 FPS
            }
        }

        // In 1v1 Battle Mode, start live opponent simulation
        val state = _uiState.value
        if (state?.isBattleMode == true) {
            startOpponentSimulation()
        }
    }

    private fun startOpponentSimulation() {
        opponentSimulationJob = viewModelScope.launch {
            var oppScore = 0
            var oppCombo = 0
            val beatIntervalMs = (60_000f / (_uiState.value?.song?.bpm ?: 120)).toLong()

            while (true) {
                val state = _uiState.value ?: break
                if (state.status != GameStatus.PLAYING) break

                delay(beatIntervalMs)

                // Human-like opponent performance with occasional 92% perfect/great accuracy
                val willHit = Random.nextFloat() > 0.04f
                if (willHit) {
                    oppCombo++
                    val isPerfect = Random.nextFloat() > 0.25f
                    val pts = if (isPerfect) 30 else 20
                    val multiplier = when {
                        oppCombo >= 50 -> 3.0f
                        oppCombo >= 25 -> 2.0f
                        oppCombo >= 10 -> 1.5f
                        else -> 1.0f
                    }
                    oppScore += (pts * multiplier).toInt()
                } else {
                    oppCombo = 0
                }

                // Occasional opponent taunts
                if (Random.nextFloat() < 0.08f) {
                    val emojis = listOf("🔥", "⚡", "😎", "🎉", "😱")
                    val randomEmoji = emojis.random()
                    spawnOpponentTaunt(randomEmoji)
                }

                _uiState.update {
                    it?.copy(
                        opponentScore = oppScore,
                        opponentCombo = oppCombo
                    )
                }
            }
        }
    }

    private fun updatePhysics(deltaSeconds: Float) {
        val state = _uiState.value ?: return
        if (state.status != GameStatus.PLAYING) return

        val speed = 0.36f * state.difficulty.speedMultiplier * state.speedMultiplier
        val movement = speed * deltaSeconds

        val updatedTiles = mutableListOf<ActiveTile>()
        var triggerMiss = false
        var missedLaneNumber: Int? = null

        val currentParticles = state.hitParticles.filter {
            System.currentTimeMillis() - it.createdAt < it.maxLifeMs
        }.map {
            it.copy(
                x = it.x + it.vx * deltaSeconds,
                y = it.y + it.vy * deltaSeconds,
                alpha = (1.0f - (System.currentTimeMillis() - it.createdAt).toFloat() / it.maxLifeMs).coerceIn(0f, 1f)
            )
        }

        val currentJudgments = state.floatingJudgments.filter {
            System.currentTimeMillis() - it.createdAt < 700L
        }.map {
            it.copy(y = it.y - 0.08f * deltaSeconds)
        }

        val currentTaunts = state.floatingTaunts.filter {
            System.currentTimeMillis() - it.createdAt < 1400L
        }.map {
            it.copy(y = it.y - 0.06f * deltaSeconds)
        }

        var newScore = state.score
        var newCombo = state.combo
        var newMaxCombo = state.maxCombo
        var newTotalNotesHit = state.totalNotesHit

        for (tile in state.activeTiles) {
            tile.positionY += movement

            // Handle active holding tile
            if (tile.isHolding && !tile.isCompleted) {
                tile.holdProgress = ((HIT_LINE_Y - tile.positionY) / tile.height).coerceIn(0f, 1f)
                newScore += (4 * state.comboMultiplier).toInt()

                val laneCenterX = (tile.noteEvent.lane + 0.5f) / 4f
                addHoldParticles(laneCenterX, HIT_LINE_Y)

                if (tile.positionY >= HIT_LINE_Y || tile.holdProgress >= 0.98f) {
                    tile.isCompleted = true
                    tile.isHolding = false
                    audioEngine.playPerfectChime()
                }
            }

            // Check if unhit tile slid off
            if (!tile.isHit && !tile.isCompleted && tile.positionY > 1.02f) {
                if (!state.invulnerabilityShield) {
                    tile.isMissed = true
                    triggerMiss = true
                    missedLaneNumber = tile.noteEvent.lane
                }
            }

            if (tile.positionY < 1.3f) {
                updatedTiles.add(tile)
            }
        }

        if (triggerMiss && !state.invulnerabilityShield) {
            handleGameOver(missedLaneNumber ?: 0)
            return
        }

        val progress = (newTotalNotesHit.toFloat() / state.totalNotesInBaseSong).coerceAtLeast(0f)
        val stars = when {
            progress >= 1.0f -> 3
            progress >= 0.66f -> 2
            progress >= 0.33f -> 1
            else -> 0
        }

        val crowns = if (progress > 1.0f) {
            ((progress - 1.0f) / 0.5f).toInt().coerceIn(1, 3)
        } else 0

        val isEndless = progress >= 1.0f
        val newSpeed = state.song.baseSpeed * (1.0f + (stars * 0.08f) + (crowns * 0.12f))
        if (isEndless) {
            backingPlayer.setPlaybackSpeed(newSpeed)
        }

        val highestTileY = updatedTiles.minOfOrNull { it.positionY } ?: 0f
        if (isEndless && highestTileY > -0.5f) {
            currentSongCycle++
            val nextBatch = setupSongTiles(state.song, startYOffset = highestTileY - 0.15f)
            updatedTiles.addAll(nextBatch)
        }

        _uiState.update {
            it?.copy(
                score = newScore,
                combo = newCombo,
                maxCombo = newMaxCombo,
                totalNotesHit = newTotalNotesHit,
                speedMultiplier = newSpeed,
                stars = stars,
                crowns = crowns,
                progress = progress,
                isEndlessRush = isEndless,
                activeTiles = updatedTiles,
                hitParticles = currentParticles,
                floatingJudgments = currentJudgments,
                floatingTaunts = currentTaunts
            )
        }
    }

    fun onLaneTouchDown(lane: Int) {
        val state = _uiState.value ?: return

        if (state.status == GameStatus.WAITING_FOR_START) {
            val firstTile = state.activeTiles.firstOrNull { !it.isHit }
            if (firstTile != null && firstTile.noteEvent.lane == lane) {
                executeHit(firstTile, lane, Judgment.PERFECT)
                _uiState.update { it?.copy(status = GameStatus.PLAYING) }
                backingPlayer.play()
                startGameLoop()
            }
            return
        }

        if (state.status != GameStatus.PLAYING) return

        val candidate = state.activeTiles
            .filter { it.noteEvent.lane == lane && !it.isHit && !it.isCompleted }
            .minByOrNull { abs((it.positionY + it.height) - HIT_LINE_Y) }

        if (candidate != null) {
            val bottomY = candidate.positionY + candidate.height
            val distance = abs(bottomY - HIT_LINE_Y)

            val hitWindowMultiplier = state.difficulty.hitWindowMultiplier
            val hitZoneApproaching = 0.42f * hitWindowMultiplier
            val isWithinHitZone = (bottomY >= (HIT_LINE_Y - hitZoneApproaching) && candidate.positionY <= 1.0f)

            if (isWithinHitZone) {
                val perfectThreshold = 0.10f * hitWindowMultiplier
                val greatThreshold = 0.22f * hitWindowMultiplier
                val judgment = when {
                    distance <= perfectThreshold -> Judgment.PERFECT
                    distance <= greatThreshold -> Judgment.GREAT
                    else -> Judgment.GOOD
                }
                executeHit(candidate, lane, judgment)
                return
            }
        }

        val hasTileInLane = state.activeTiles.any { it.noteEvent.lane == lane && !it.isHit && it.positionY >= 0.15f && it.positionY <= 1.0f }
        if (!hasTileInLane && !state.invulnerabilityShield) {
            handleGameOver(lane)
        }
    }

    private fun executeHit(tile: ActiveTile, lane: Int, judgment: Judgment) {
        val state = _uiState.value ?: return

        tile.isHit = true
        if (tile.noteEvent.tileType == TileType.HOLD) {
            tile.isHolding = true
        } else {
            tile.isCompleted = true
        }

        audioEngine.playNote(tile.noteEvent.pitch)
        if (tile.noteEvent.chordPitch != null) {
            audioEngine.playNote(tile.noteEvent.chordPitch)
        }

        triggerHaptic(isLight = true)

        val newCombo = state.combo + 1
        val newMaxCombo = maxOf(state.maxCombo, newCombo)
        val basePts = judgment.baseScore * 10
        val bonusPts = if (tile.noteEvent.tileType == TileType.BONUS) 60 else 0
        val pts = ((basePts + bonusPts) * state.comboMultiplier).toInt()

        val newScore = state.score + pts
        val newPerfects = state.perfectHits + (if (judgment == Judgment.PERFECT) 1 else 0)
        val newGreats = state.greatHits + (if (judgment == Judgment.GREAT) 1 else 0)
        val newGoods = state.goodHits + (if (judgment == Judgment.GOOD) 1 else 0)
        val newNotesHit = state.totalNotesHit + 1

        if (judgment == Judgment.PERFECT && newCombo % 10 == 0) {
            audioEngine.playPerfectChime()
        }
        if (tile.noteEvent.tileType == TileType.BONUS) {
            audioEngine.playCoinSfx()
        }

        val laneCenterX = (lane + 0.5f) / 4f
        spawnHitEffects(laneCenterX, HIT_LINE_Y, judgment)

        _uiState.update {
            it?.copy(
                score = newScore,
                combo = newCombo,
                maxCombo = newMaxCombo,
                perfectHits = newPerfects,
                greatHits = newGreats,
                goodHits = newGoods,
                totalNotesHit = newNotesHit
            )
        }
    }

    fun onLaneTouchUp(lane: Int) {
        val state = _uiState.value ?: return
        state.activeTiles.filter { it.noteEvent.lane == lane && it.isHolding }.forEach {
            it.isHolding = false
            it.isCompleted = true
        }
    }

    fun sendPlayerTaunt(emoji: String) {
        audioEngine.playTauntSfx()
        val now = System.currentTimeMillis()
        val taunt = FloatingTaunt(
            id = now,
            emoji = emoji,
            isFromOpponent = false,
            x = 0.25f,
            y = 0.65f
        )
        _uiState.update { it?.copy(floatingTaunts = (it.floatingTaunts + taunt).takeLast(4)) }
    }

    private fun spawnOpponentTaunt(emoji: String) {
        audioEngine.playTauntSfx()
        val now = System.currentTimeMillis()
        val taunt = FloatingTaunt(
            id = now,
            emoji = emoji,
            isFromOpponent = true,
            x = 0.75f,
            y = 0.25f
        )
        _uiState.update { it?.copy(floatingTaunts = (it.floatingTaunts + taunt).takeLast(4)) }
    }

    private fun handleGameOver(missedLane: Int) {
        gameLoopJob?.cancel()
        opponentSimulationJob?.cancel()
        backingPlayer.pause()
        audioEngine.playMissSfx()
        triggerHaptic(isLight = false)

        val state = _uiState.value ?: return

        // In 1v1 Battle Mode: no revives in competitive multiplayer!
        if (state.isBattleMode) {
            finalizeBattleOver(won = false)
            return
        }

        if (!state.hasUsedRevive) {
            _uiState.update {
                it?.copy(
                    status = GameStatus.REVIVE_CHANCE,
                    missedLane = missedLane,
                    reviveCountdownSeconds = 5
                )
            }
            startReviveTimer()
        } else {
            finalizeGameOver()
        }
    }

    private fun startReviveTimer() {
        reviveTimerJob?.cancel()
        reviveTimerJob = viewModelScope.launch {
            for (s in 5 downTo 1) {
                audioEngine.playHeartbeatSfx()
                _uiState.update { it?.copy(reviveCountdownSeconds = s) }
                delay(1000)
            }
            finalizeGameOver()
        }
    }

    fun useRevive() {
        reviveTimerJob?.cancel()
        val state = _uiState.value ?: return

        viewModelScope.launch {
            val success = repository.useDiamondForRevive()
            if (!success) {
                finalizeGameOver()
                return@launch
            }

            audioEngine.playReviveFanfare()

            val cleanedTiles = state.activeTiles.filter { !it.isMissed }.map {
                if (it.positionY > HIT_LINE_Y - 0.25f && !it.isHit) {
                    it.copy(positionY = it.positionY - 0.35f)
                } else it
            }

            _uiState.update {
                it?.copy(
                    status = GameStatus.PLAYING,
                    hasUsedRevive = true,
                    missedLane = null,
                    activeTiles = cleanedTiles,
                    invulnerabilityShield = true
                )
            }

            backingPlayer.resume()
            startGameLoop()

            // 2-second invulnerability shield
            delay(2000)
            _uiState.update { it?.copy(invulnerabilityShield = false) }
        }
    }

    fun skipReviveAndEnd() {
        reviveTimerJob?.cancel()
        finalizeGameOver()
    }

    private fun finalizeGameOver() {
        val state = _uiState.value ?: return

        viewModelScope.launch {
            val (coins, isNewHigh) = repository.recordGameResult(
                songId = state.song.id,
                score = state.score,
                maxCombo = state.maxCombo,
                stars = state.stars,
                crowns = state.crowns,
                accuracy = state.accuracyPercent,
                perfectCount = state.perfectHits
            )

            if (state.stars >= 3) {
                audioEngine.playVictoryFanfare()
            }
            backingPlayer.stop()

            _uiState.update {
                it?.copy(
                    status = if (state.stars >= 3) GameStatus.SONG_CLEARED else GameStatus.GAME_OVER,
                    earnedCoins = coins,
                    isNewHighScore = isNewHigh
                )
            }
        }
    }

    private fun finalizeBattleOver(won: Boolean) {
        val state = _uiState.value ?: return
        val wonMatch = won || (state.score > state.opponentScore)
        val trophiesDelta = if (wonMatch) state.trophiesAtStake else -(state.trophiesAtStake / 2)

        if (wonMatch) {
            audioEngine.playBattleVictoryFanfare()
        } else {
            audioEngine.playMissSfx()
        }
        backingPlayer.stop()

        viewModelScope.launch {
            repository.recordBattleResult(
                won = wonMatch,
                wagerCoins = state.wagerCoins,
                trophiesDelta = trophiesDelta
            )

            _uiState.update {
                it?.copy(
                    status = if (wonMatch) GameStatus.BATTLE_VICTORY else GameStatus.BATTLE_DEFEAT,
                    battleResultTrophies = trophiesDelta,
                    earnedCoins = if (wonMatch) state.wagerCoins * 2 else 0
                )
            }
        }
    }

    fun togglePause() {
        val state = _uiState.value ?: return
        if (state.status == GameStatus.PLAYING) {
            gameLoopJob?.cancel()
            opponentSimulationJob?.cancel()
            backingPlayer.pause()
            _uiState.update { it?.copy(status = GameStatus.PAUSED) }
        } else if (state.status == GameStatus.PAUSED) {
            _uiState.update { it?.copy(status = GameStatus.PLAYING) }
            backingPlayer.resume()
            startGameLoop()
        }
    }

    private fun spawnHitEffects(x: Float, y: Float, judgment: Judgment) {
        val newParticles = mutableListOf<HitParticle>()
        val count = if (judgment == Judgment.PERFECT) 16 else 8
        val now = System.currentTimeMillis()

        for (i in 0 until count) {
            val angle = Random.nextFloat() * 2 * Math.PI.toFloat()
            val speed = Random.nextFloat() * 0.4f + 0.15f
            newParticles.add(
                HitParticle(
                    id = now + i,
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    color = judgment.color,
                    size = Random.nextFloat() * 10f + 4f,
                    alpha = 1.0f
                )
            )
        }

        val newJudgment = FloatingJudgment(
            id = now,
            judgment = judgment,
            x = x,
            y = y - 0.05f
        )

        _uiState.update { state ->
            state?.copy(
                hitParticles = (state.hitParticles + newParticles).takeLast(40),
                floatingJudgments = (state.floatingJudgments + newJudgment).takeLast(4)
            )
        }
    }

    private fun addHoldParticles(x: Float, y: Float) {
        val now = System.currentTimeMillis()
        val p = HitParticle(
            id = now,
            x = x + (Random.nextFloat() - 0.5f) * 0.08f,
            y = y,
            vx = (Random.nextFloat() - 0.5f) * 0.2f,
            vy = -(Random.nextFloat() * 0.3f + 0.1f),
            color = androidx.compose.ui.graphics.Color(0xFF00E5FF),
            size = Random.nextFloat() * 8f + 4f,
            alpha = 1.0f,
            maxLifeMs = 250L
        )
        _uiState.update { state ->
            state?.copy(hitParticles = (state.hitParticles + p).takeLast(40))
        }
    }

    private fun triggerHaptic(isLight: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (isLight) {
                    VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE)
                } else {
                    VibrationEffect.createWaveform(longArrayOf(0, 80, 50, 100), -1)
                }
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (isLight) 12 else 120)
            }
        } catch (_: Exception) {}
    }

    fun stopGame() {
        gameLoopJob?.cancel()
        countdownJob?.cancel()
        reviveTimerJob?.cancel()
        opponentSimulationJob?.cancel()
        backingPlayer.stop()
        _uiState.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopGame()
        backingPlayer.release()
    }
}

class GameViewModelFactory(
    private val repository: GameRepository,
    private val audioEngine: PianoAudioEngine,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GameViewModel(repository, audioEngine, context) as T
    }
}
