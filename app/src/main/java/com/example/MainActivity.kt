package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.PianoAudioEngine
import com.example.data.GameRepository
import com.example.data.db.AppDatabase
import com.example.data.db.UserStats
import com.example.game.GameViewModel
import com.example.game.GameViewModelFactory
import com.example.model.InstrumentType
import com.example.model.Song
import com.example.model.ThemeSkin
import com.example.model.ThemeSkins
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.example.solana.SeekerWalletDialog
import com.example.ui.components.TopBar
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.CustomSongImportDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeTab
import com.example.ui.screens.InstrumentsScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.ThemesScreen
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TopBar
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCyan
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextMuted
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: PianoAudioEngine
    private lateinit var repository: GameRepository
    private lateinit var activityResultSender: ActivityResultSender

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityResultSender = ActivityResultSender(this)
        enableEdgeToEdge()

        audioEngine = PianoAudioEngine()
        val database = AppDatabase.getDatabase(applicationContext)
        repository = GameRepository(database.gameDao())

        setContent {
            MyApplicationTheme {
                SeekerBeatsApp(
                    audioEngine = audioEngine,
                    repository = repository,
                    activityResultSender = activityResultSender
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioEngine.release()
    }
}

@Composable
fun SeekerBeatsApp(
    audioEngine: PianoAudioEngine,
    repository: GameRepository,
    activityResultSender: ActivityResultSender? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val gameViewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(repository, audioEngine, context)
    )

    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val userStats by repository.userStats.collectAsStateWithLifecycle(initialValue = UserStats())
    val songRecords by repository.songRecords.collectAsStateWithLifecycle(initialValue = emptyList())
    val unlockedSkins by repository.unlockedSkins.collectAsStateWithLifecycle(initialValue = emptyList())
    val unlockedInstruments by repository.unlockedInstruments.collectAsStateWithLifecycle(initialValue = emptyList())
    val achievements by repository.achievements.collectAsStateWithLifecycle(initialValue = emptyList())
    val customSongs by repository.customSongs.collectAsStateWithLifecycle(initialValue = emptyList())

    val currentStats = userStats ?: UserStats()
    val activeTheme = remember(currentStats.selectedThemeId) {
        ThemeSkins.getSkinById(currentStats.selectedThemeId)
    }

    var activeTab by remember { mutableStateOf(HomeTab.SONGS) }
    var previewingSongId by remember { mutableStateOf<String?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showSeekerDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var songToUnlock by remember { mutableStateOf<Song?>(null) }
    var skinToUnlock by remember { mutableStateOf<ThemeSkin?>(null) }

    // Sync volume and selected instrument with audio engine
    LaunchedEffect(currentStats.soundVolume, currentStats.sfxVolume, currentStats.selectedInstrumentId) {
        audioEngine.volume = currentStats.soundVolume
        audioEngine.soundEffectsMuted = (currentStats.sfxVolume <= 0.05f)
        audioEngine.isMuted = (currentStats.soundVolume <= 0.05f)
        audioEngine.activeInstrument = InstrumentType.fromId(currentStats.selectedInstrumentId)
    }

    // Stop song preview when leaving home screen
    DisposableEffect(gameUiState) {
        if (gameUiState != null) {
            audioEngine.stopPreview()
            previewingSongId = null
        }
        onDispose { }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F111E))) {
        val state = gameUiState
        if (state != null) {
            // Live Rhythm Gameplay Screen (Solo or 1v1 Battle)
            BackHandler {
                gameViewModel.togglePause()
            }

            GameScreen(
                gameViewModel = gameViewModel,
                uiState = state,
                themeSkin = activeTheme,
                userCoins = currentStats.coins,
                userDiamonds = currentStats.diamonds,
                isVip = currentStats.isVip,
                isSeekerConnected = currentStats.isSeekerConnected,
                seekerUsername = currentStats.displayName,
                onConnectSeeker = { showSeekerDialog = true },
                onExitGame = {
                    gameViewModel.stopGame()
                }
            )
        } else {
            // Main App Navigation with Persistent TopBar and Bottom Navigation Bar
            Scaffold(
                topBar = {
                    TopBar(
                        userStats = currentStats,
                        onSettingsClick = { showSettingsDialog = true },
                        onProfileClick = { activeTab = HomeTab.STATS },
                        onSeekerClick = { showSeekerDialog = true }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = SleekSurface.copy(alpha = 0.98f),
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = SleekCardBorder,
                                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            )
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    ) {
                        HomeTab.values().forEach { tab ->
                            val isSelected = activeTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Text(
                                        text = tab.iconEmoji,
                                        fontSize = if (isSelected) 22.sp else 18.sp
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SleekCyan,
                                    selectedTextColor = SleekCyan,
                                    unselectedIconColor = SleekTextMuted,
                                    unselectedTextColor = SleekTextMuted,
                                    indicatorColor = SleekCyan.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                },
                containerColor = SleekBackground,
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) { innerPadding ->
                BackHandler(enabled = activeTab != HomeTab.SONGS) {
                    activeTab = HomeTab.SONGS
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_transition"
                    ) { tab ->
                        when (tab) {
                            HomeTab.SONGS -> {
                                HomeScreen(
                                    userStats = currentStats,
                                    songRecords = songRecords,
                                    previewingSongId = previewingSongId,
                                    customSongs = customSongs,
                                    onPlaySong = { song, difficulty ->
                                        audioEngine.stopPreview()
                                        previewingSongId = null
                                        gameViewModel.startSong(song, difficulty)
                                    },
                                    onPreviewSong = { song ->
                                        if (previewingSongId == song.id) {
                                            audioEngine.stopPreview()
                                            previewingSongId = null
                                        } else {
                                            previewingSongId = song.id
                                            audioEngine.playPreview(song.notes.map { it.pitch }, song.bpm)
                                        }
                                    },
                                    onUnlockSong = { song ->
                                        songToUnlock = song
                                    },
                                    onSettingsClick = { showSettingsDialog = true },
                                    onSeekerClick = { showSeekerDialog = true },
                                    onImportCustomSongClick = { showImportDialog = true },
                                    onClaimDailyReward = {
                                        scope.launch {
                                            val reward = repository.claimDailyReward()
                                            if (reward != null) {
                                                audioEngine.playCoinSfx()
                                                Toast.makeText(context, "★ Claimed Daily Reward: +${reward.first} Coins & +${reward.second} Diamonds!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Already claimed today! Check back tomorrow.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onNavigateTab = { activeTab = it },
                                    activeTab = activeTab
                                )
                            }

                            HomeTab.BATTLE -> {
                                BattleScreen(
                                    userStats = currentStats,
                                    onStartBattleMatch = { song, difficulty, opponentName, opponentAvatar, wagerCoins, trophyReward ->
                                        audioEngine.stopPreview()
                                        previewingSongId = null
                                        gameViewModel.startBattleMatch(
                                            song = song,
                                            difficulty = difficulty,
                                            opponentName = opponentName,
                                            opponentAvatar = opponentAvatar,
                                            wagerCoins = wagerCoins,
                                            trophiesAtStake = trophyReward
                                        )
                                    },
                                    onOpenSeekerDialog = { showSeekerDialog = true }
                                )
                            }

                            HomeTab.INSTRUMENTS -> {
                                InstrumentsScreen(
                                    userStats = currentStats,
                                    unlockedInstruments = unlockedInstruments,
                                    onSelectInstrument = { instId ->
                                        scope.launch {
                                            repository.selectInstrument(instId)
                                            audioEngine.activeInstrument = InstrumentType.fromId(instId)
                                            Toast.makeText(context, "Sound Pack Equipped!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onUnlockInstrument = { instId, costCoins ->
                                        scope.launch {
                                            val ok = repository.unlockInstrument(instId, costCoins)
                                            if (ok) {
                                                audioEngine.playCoinSfx()
                                                audioEngine.activeInstrument = InstrumentType.fromId(instId)
                                                Toast.makeText(context, "Sound Pack Unlocked & Equipped!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Not enough coins!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onPreviewInstrument = { instrument ->
                                        audioEngine.playInstrumentPreview(instrument)
                                    }
                                )
                            }

                            HomeTab.THEMES -> {
                                ThemesScreen(
                                    userStats = currentStats,
                                    unlockedSkins = unlockedSkins,
                                    onSelectSkin = { skinId ->
                                        scope.launch { repository.selectSkin(skinId) }
                                    },
                                    onUnlockSkin = { skin ->
                                        skinToUnlock = skin
                                    }
                                )
                            }

                            HomeTab.QUESTS -> {
                                QuestsScreen(
                                    userStats = currentStats,
                                    achievements = achievements,
                                    onClaimAchievement = { achId ->
                                        scope.launch {
                                            val success = repository.claimAchievement(achId)
                                            if (success) {
                                                audioEngine.playCoinSfx()
                                                Toast.makeText(context, "Achievement Reward Claimed!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onSpinWheelReward = { coins, diamonds ->
                                        scope.launch {
                                            audioEngine.playCoinSfx()
                                            val stats = userStats ?: UserStats()
                                            repository.updateSettings(
                                                soundVolume = stats.soundVolume,
                                                sfxVolume = stats.sfxVolume,
                                                hapticsEnabled = stats.hapticsEnabled,
                                                calibrationOffsetMs = stats.calibrationOffsetMs
                                            )
                                        }
                                    },
                                    onToggleVip = { active ->
                                        scope.launch {
                                            repository.toggleVipStatus(active)
                                            if (active) {
                                                audioEngine.playBattleVictoryFanfare()
                                                Toast.makeText(context, "👑 VIP Pass Activated! Unlimited Free Revives & 1.5x Coins", Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(context, "VIP Pass Deactivated", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    activityResultSender = activityResultSender
                                )
                            }

                            HomeTab.STATS -> {
                                StatsScreen(
                                    userStats = currentStats,
                                    songRecords = songRecords,
                                    onOpenSeekerDialog = { showSeekerDialog = true },
                                    activityResultSender = activityResultSender
                                )
                            }
                        }
                    }
                }
            }
        }

        // Settings Dialog
        if (showSettingsDialog) {
            SettingsDialog(
                userStats = currentStats,
                onSaveSettings = { soundVol, sfxVol, haptics, offsetMs ->
                    scope.launch {
                        repository.updateSettings(soundVol, sfxVol, haptics, offsetMs)
                    }
                },
                onOpenSeekerDialog = { showSeekerDialog = true },
                onDismiss = { showSettingsDialog = false }
            )
        }

        // Solana Seeker Wallet Dialog
        if (showSeekerDialog) {
            SeekerWalletDialog(
                userStats = currentStats,
                activityResultSender = activityResultSender,
                onConnect = { address, username, isSeedVault ->
                    scope.launch {
                        repository.connectSeekerWallet(address, username, isSeedVault)
                        audioEngine.playCoinSfx()
                        Toast.makeText(
                            context,
                            "✨ Solana Seeker Connected! Welcome @$username",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                onDisconnect = {
                    scope.launch {
                        repository.disconnectSeekerWallet()
                        Toast.makeText(
                            context,
                            "Seeker Wallet Disconnected",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onUpdateUsername = { newUsername ->
                    scope.launch {
                        repository.updateSeekerUsername(newUsername)
                        Toast.makeText(
                            context,
                            "Updated .skr username to @$newUsername",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onDismiss = { showSeekerDialog = false }
            )
        }

        // Custom Song Importer Dialog
        if (showImportDialog) {
            CustomSongImportDialog(
                seekerUsername = currentStats.seekerUsername,
                onSaveSong = { entity, song ->
                    scope.launch {
                        repository.saveCustomSong(entity)
                    }
                },
                onPlayImmediately = { song ->
                    showImportDialog = false
                    audioEngine.stopPreview()
                    previewingSongId = null
                    gameViewModel.startSong(song, com.example.model.GameDifficulty.MEDIUM)
                },
                onDismiss = { showImportDialog = false }
            )
        }

        // Song Unlock Dialog
        songToUnlock?.let { song ->
            val canAfford = if (song.unlockCostDiamonds > 0) {
                currentStats.diamonds >= song.unlockCostDiamonds
            } else {
                currentStats.coins >= song.unlockCostCoins
            }

            AlertDialog(
                onDismissRequest = { songToUnlock = null },
                containerColor = Color(0xFF191D30),
                title = { Text("Unlock Song", color = Color.White) },
                text = {
                    Text(
                        text = "Unlock \"${song.title}\" by ${song.artist} for " +
                                (if (song.unlockCostDiamonds > 0) "${song.unlockCostDiamonds} Diamonds?" else "${song.unlockCostCoins} Coins?"),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                val ok = repository.unlockSong(song.id, song.unlockCostCoins, song.unlockCostDiamonds)
                                if (ok) {
                                    audioEngine.playCoinSfx()
                                    Toast.makeText(context, "Unlocked ${song.title}!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Not enough currency!", Toast.LENGTH_SHORT).show()
                                }
                                songToUnlock = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                        enabled = canAfford
                    ) {
                        Text(if (canAfford) "UNLOCK" else "NOT ENOUGH")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { songToUnlock = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White.copy(alpha = 0.6f))
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Skin Unlock Dialog
        skinToUnlock?.let { skin ->
            val canAfford = if (skin.costDiamonds > 0) {
                currentStats.diamonds >= skin.costDiamonds
            } else {
                currentStats.coins >= skin.costCoins
            }

            AlertDialog(
                onDismissRequest = { skinToUnlock = null },
                containerColor = Color(0xFF191D30),
                title = { Text("Unlock Theme", color = Color.White) },
                text = {
                    Text(
                        text = "Unlock \"${skin.name}\" theme for " +
                                (if (skin.costDiamonds > 0) "${skin.costDiamonds} Diamonds?" else "${skin.costCoins} Coins?"),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                val ok = repository.unlockSkin(skin.id, skin.costCoins, skin.costDiamonds)
                                if (ok) {
                                    audioEngine.playCoinSfx()
                                    Toast.makeText(context, "Unlocked & Equipped ${skin.name}!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Not enough currency!", Toast.LENGTH_SHORT).show()
                                }
                                skinToUnlock = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF007F), contentColor = Color.White),
                        enabled = canAfford
                    ) {
                        Text(if (canAfford) "UNLOCK" else "NOT ENOUGH")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { skinToUnlock = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White.copy(alpha = 0.6f))
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
