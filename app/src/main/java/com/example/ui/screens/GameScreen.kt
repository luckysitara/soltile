package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.solana.SolanaBlinksManager
import com.example.solana.SolanaGreen
import com.example.solana.SolanaPurple
import com.example.game.FloatingTaunt
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.model.GameDifficulty
import com.example.model.ThemeSkin
import com.example.ui.components.JudgmentIndicator
import com.example.ui.components.ParticleCanvas
import com.example.ui.components.PianoTrackView
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekCard
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCyan
import com.example.ui.theme.SleekGold
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekPink
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryVariant
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun GameScreen(
    gameViewModel: GameViewModel,
    uiState: GameUiState,
    themeSkin: ThemeSkin,
    userCoins: Int,
    userDiamonds: Int = 10,
    isVip: Boolean = false,
    isSeekerConnected: Boolean = false,
    seekerUsername: String? = null,
    onConnectSeeker: () -> Unit = {},
    onExitGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 1. Piano 4-Lane Scrolling Tracks
        PianoTrackView(
            themeSkin = themeSkin,
            activeTiles = uiState.activeTiles,
            missedLane = uiState.missedLane,
            onLaneDown = { lane -> gameViewModel.onLaneTouchDown(lane) },
            onLaneUp = { lane -> gameViewModel.onLaneTouchUp(lane) },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Hit Explosion Particles
        ParticleCanvas(
            particles = uiState.hitParticles,
            modifier = Modifier.fillMaxSize()
        )

        // 3. Floating Judgments & Combo Streaks
        JudgmentIndicator(
            judgments = uiState.floatingJudgments,
            combo = uiState.combo,
            isEndlessRush = uiState.isEndlessRush,
            modifier = Modifier.fillMaxSize()
        )

        // 4. Floating Emoji Taunts
        FloatingTauntsOverlay(
            taunts = uiState.floatingTaunts,
            modifier = Modifier.fillMaxSize()
        )

        // 5. Invulnerability Shield Glow
        if (uiState.invulnerabilityShield) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(4.dp, SleekCyan.copy(alpha = 0.8f))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SleekCyan.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekCyan),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 100.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = SleekCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("INVULNERABLE SHIELD", color = SleekCyan, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }
        }

        // 6. Top Game HUD (Standard vs 1v1 Battle)
        if (uiState.isBattleMode) {
            BattleTopHud(
                playerScore = uiState.score,
                playerCombo = uiState.combo,
                opponentName = uiState.opponentName,
                opponentScore = uiState.opponentScore,
                opponentCombo = uiState.opponentCombo,
                opponentAvatar = uiState.opponentAvatarEmoji,
                difficulty = uiState.difficulty,
                onPauseClick = { gameViewModel.togglePause() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 14.dp, end = 14.dp)
            )

            // Emoji Taunt Bar (Bottom Left)
            EmojiTauntBar(
                onSendTaunt = { emoji -> gameViewModel.sendPlayerTaunt(emoji) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 24.dp)
            )
        } else {
            GameTopHud(
                score = uiState.score,
                comboMultiplier = uiState.comboMultiplier,
                difficulty = uiState.difficulty,
                progress = uiState.progress,
                stars = uiState.stars,
                crowns = uiState.crowns,
                songTitle = uiState.song.title,
                onPauseClick = { gameViewModel.togglePause() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            )
        }

        // 7. Waiting to Start Guide Overlay
        if (uiState.status == GameStatus.WAITING_FOR_START) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 115.dp)
                    .background(SleekSurface.copy(alpha = 0.92f), RoundedCornerShape(20.dp))
                    .border(1.5.dp, SleekCyan.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = SleekCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TAP THE FIRST TILE TO START",
                            color = SleekCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = if (uiState.isBattleMode) "1v1 BATTLE vs ${uiState.opponentName.uppercase()}" else "Mode: ${uiState.difficulty.label.uppercase()} • Tap falling tiles to play",
                        color = SleekTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // 8. Pause Dialog
        if (uiState.status == GameStatus.PAUSED) {
            PauseOverlay(
                currentDifficulty = uiState.difficulty,
                onResume = { gameViewModel.togglePause() },
                onRestart = { selectedDiff -> gameViewModel.startSong(uiState.song, selectedDiff) },
                onQuit = onExitGame
            )
        }

        // 9. Revive Window (5-Second Chance)
        if (uiState.status == GameStatus.REVIVE_CHANCE) {
            ReviveOverlay(
                countdown = uiState.reviveCountdownSeconds,
                userDiamonds = userDiamonds,
                isVip = isVip,
                onRevive = { gameViewModel.useRevive() },
                onSkip = { gameViewModel.skipReviveAndEnd() }
            )
        }

        // 10. Solo Game Result Overlay
        if (uiState.status == GameStatus.GAME_OVER || uiState.status == GameStatus.SONG_CLEARED) {
            GameResultOverlay(
                uiState = uiState,
                isSeekerConnected = isSeekerConnected,
                seekerUsername = seekerUsername,
                onConnectSeeker = onConnectSeeker,
                onPlayAgain = { selectedDiff -> gameViewModel.startSong(uiState.song, selectedDiff) },
                onExit = onExitGame
            )
        }

        // 11. 1v1 Battle Result Overlay
        if (uiState.status == GameStatus.BATTLE_VICTORY || uiState.status == GameStatus.BATTLE_DEFEAT) {
            BattleResultOverlay(
                uiState = uiState,
                isSeekerConnected = isSeekerConnected,
                seekerUsername = seekerUsername,
                onConnectSeeker = onConnectSeeker,
                onExit = onExitGame
            )
        }
    }
}

@Composable
private fun FloatingTauntsOverlay(
    taunts: List<FloatingTaunt>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        taunts.forEach { taunt ->
            Box(
                modifier = Modifier
                    .align(if (taunt.isFromOpponent) Alignment.TopEnd else Alignment.BottomStart)
                    .padding(
                        start = if (!taunt.isFromOpponent) 32.dp else 0.dp,
                        end = if (taunt.isFromOpponent) 32.dp else 0.dp,
                        top = if (taunt.isFromOpponent) 120.dp else 0.dp,
                        bottom = if (!taunt.isFromOpponent) 160.dp else 0.dp
                    )
                    .background(
                        color = (if (taunt.isFromOpponent) SleekPink else SleekCyan).copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (taunt.isFromOpponent) SleekPink else SleekCyan,
                        shape = CircleShape
                    )
                    .padding(8.dp)
            ) {
                Text(text = taunt.emoji, fontSize = 28.sp)
            }
        }
    }
}

@Composable
private fun EmojiTauntBar(
    onSendTaunt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val emojis = listOf("🔥", "😎", "⚡", "😱", "🎉")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SleekSurface.copy(alpha = 0.90f),
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            emojis.forEach { emoji ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onSendTaunt(emoji) }
                        .padding(2.dp)
                        .testTag("taunt_$emoji")
                ) {
                    Text(text = emoji, fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun BattleTopHud(
    playerScore: Int,
    playerCombo: Int,
    opponentName: String,
    opponentScore: Int,
    opponentCombo: Int,
    opponentAvatar: String,
    difficulty: GameDifficulty,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diff = playerScore - opponentScore
    val isLeading = diff >= 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SleekSurface.copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Player Side
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .background(SleekCyan.copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, SleekCyan, CircleShape)
                    ) {
                        Text("😎", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "YOU", color = SleekCyan, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text(text = "$playerScore", color = SleekTextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }

                // Lead Difference Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = (if (isLeading) SleekGreen else SleekPink).copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isLeading) SleekGreen else SleekPink)
                    ) {
                        Text(
                            text = if (isLeading) "+$diff AHEAD" else "$diff BEHIND",
                            color = if (isLeading) SleekGreen else SleekPink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "1v1 BATTLE",
                        color = SleekGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Opponent Side
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = opponentName, color = SleekPink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text(text = "$opponentScore", color = SleekTextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .background(SleekPink.copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, SleekPink, CircleShape)
                    ) {
                        Text(opponentAvatar, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTopHud(
    score: Int,
    comboMultiplier: Float,
    difficulty: GameDifficulty,
    progress: Float,
    stars: Int,
    crowns: Int,
    songTitle: String,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Pause Button & Difficulty Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .size(42.dp)
                        .background(SleekSurface.copy(alpha = 0.85f), CircleShape)
                        .border(1.dp, SleekCardBorder, CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause", tint = SleekTextPrimary)
                }

                // Difficulty Mode Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(difficulty.badgeColor.copy(alpha = 0.2f))
                        .border(1.dp, difficulty.badgeColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("hud_difficulty_badge")
                ) {
                    Text(
                        text = difficulty.label.uppercase(),
                        color = difficulty.badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Score & Multiplier
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$score",
                    color = SleekTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.testTag("game_score")
                )
                if (comboMultiplier > 1.0f) {
                    Text(
                        text = "%.1fx Score".format(comboMultiplier),
                        color = SleekGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Star / Crown Indicator Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (i in 1..3) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (i <= stars) SleekGold else SleekCardBorder,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Bar
        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(150, easing = FastOutSlowInEasing),
            label = "progress"
        )
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (stars >= 3) SleekGold else SleekCyan,
            trackColor = SleekCard.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun PauseOverlay(
    currentDifficulty: GameDifficulty,
    onResume: () -> Unit,
    onRestart: (GameDifficulty) -> Unit,
    onQuit: () -> Unit
) {
    var restartDifficulty by remember { mutableStateOf(currentDifficulty) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, SleekCardBorder, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = SleekSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GAME PAUSED",
                    color = SleekTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DIFFICULTY MODE",
                    color = SleekTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SleekCard, RoundedCornerShape(14.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GameDifficulty.values().forEach { diff ->
                        val isSelected = restartDifficulty == diff
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) diff.badgeColor else Color.Transparent)
                                .clickable { restartDifficulty = diff }
                                .padding(vertical = 8.dp)
                                .testTag("pause_difficulty_${diff.id}")
                        ) {
                            Text(
                                text = diff.label,
                                color = if (isSelected) Color(0xFF0A0C10) else SleekTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekCyan, contentColor = Color(0xFF0A0C10)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RESUME", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onRestart(restartDifficulty) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekCard, contentColor = SleekTextPrimary),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RESTART (${restartDifficulty.label.uppercase()})", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onQuit,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("QUIT TO MENU", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReviveOverlay(
    countdown: Int,
    userDiamonds: Int,
    isVip: Boolean,
    onRevive: () -> Unit,
    onSkip: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "heart")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "heart_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, SleekPink, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = SleekSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.scale(pulseScale)
                ) {
                    CircularProgressIndicator(
                        progress = { countdown / 5f },
                        modifier = Modifier.size(76.dp),
                        color = SleekPink,
                        strokeWidth = 6.dp,
                        trackColor = SleekCard
                    )
                    Text(
                        text = "$countdown",
                        color = SleekPink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SECOND CHANCE?",
                    color = SleekTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Revive instantly with 2-second Shield!",
                    color = SleekTextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                Button(
                    onClick = onRevive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("revive_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekPink, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isVip) "FREE VIP REVIVE" else "REVIVE (1 💎)",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "No Thanks",
                    color = SleekTextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onSkip() }
                        .padding(8.dp)
                        .testTag("skip_revive_button")
                )
            }
        }
    }
}

@Composable
private fun BattleResultOverlay(
    uiState: GameUiState,
    isSeekerConnected: Boolean = false,
    seekerUsername: String? = null,
    onConnectSeeker: () -> Unit = {},
    onExit: () -> Unit
) {
    val isVictory = uiState.status == GameStatus.BATTLE_VICTORY
    val wonTrophies = uiState.battleResultTrophies
    val playerHandle = seekerUsername ?: "seeker_player.skr"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .border(
                    width = 2.dp,
                    color = if (isVictory) SleekGold else SleekPink,
                    shape = RoundedCornerShape(26.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isVictory) "🏆 VICTORY!" else "DEFEAT",
                    color = if (isVictory) SleekGold else SleekPink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Score comparison vs Opponent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SleekCard, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "@$playerHandle", color = SleekCyan, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text(text = "${uiState.score}", color = SleekTextPrimary, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }

                    Text(text = "VS", color = SleekTextMuted, fontWeight = FontWeight.Black, fontSize = 16.sp)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = uiState.opponentName, color = SleekPink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text(text = "${uiState.opponentScore}", color = SleekTextPrimary, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Trophies and Wager Rewards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = (if (wonTrophies >= 0) SleekGold else SleekPink).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (wonTrophies >= 0) SleekGold else SleekPink)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "TROPHIES", color = SleekTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (wonTrophies >= 0) "+$wonTrophies 🏆" else "$wonTrophies 🏆",
                                color = if (wonTrophies >= 0) SleekGold else SleekPink,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = SleekGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SleekGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "COINS", color = SleekTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isVictory) "+${uiState.earnedCoins} 🪙" else "0 🪙",
                                color = SleekGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                if (!isSeekerConnected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF15172A),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(SolanaPurple, SolanaGreen))),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onConnectSeeker() }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📱", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Link .skr Seed Vault (+500 🪙)",
                                    color = SolanaGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Verify @$playerHandle on leaderboards",
                                    color = SleekTextSecondary,
                                    fontSize = 9.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SolanaGreen
                            ) {
                                Text(
                                    text = "CONNECT",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val battleContext = LocalContext.current
                Button(
                    onClick = {
                        SolanaBlinksManager.shareBlinkChallenge(
                            context = battleContext,
                            songTitle = "1v1 PvP Duel vs ${uiState.opponentName}",
                            score = uiState.score,
                            playerHandle = playerHandle
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF131728),
                        contentColor = SolanaGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SolanaGreen.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("⚡ SHARE SOLANA BLINK", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.5.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVictory) SleekGold else SleekCyan,
                        contentColor = Color(0xFF0A0C10)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("battle_exit_button")
                ) {
                    Text("BACK TO ARENA", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun GameResultOverlay(
    uiState: GameUiState,
    isSeekerConnected: Boolean = false,
    seekerUsername: String? = null,
    onConnectSeeker: () -> Unit = {},
    onPlayAgain: (GameDifficulty) -> Unit,
    onExit: () -> Unit
) {
    val isCleared = uiState.status == GameStatus.SONG_CLEARED || uiState.stars >= 3
    val playerHandle = seekerUsername ?: "seeker_player.skr"
    var replayDifficulty by remember { mutableStateOf(uiState.difficulty) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, SleekCardBorder, RoundedCornerShape(26.dp)),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Stars & Crowns Display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (i <= uiState.stars) SleekGold else SleekCardBorder,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    if (uiState.crowns > 0) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFFFF9100),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isCleared) "SONG CLEARED!" else "GAME OVER",
                    color = if (isCleared) SleekCyan else SleekPink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = uiState.song.title,
                        color = SleekTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .background(uiState.difficulty.badgeColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .border(1.dp, uiState.difficulty.badgeColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = uiState.difficulty.label,
                            color = uiState.difficulty.badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Score Board Card
                Surface(
                    color = SleekCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "FINAL SCORE",
                            color = SleekTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${uiState.score}",
                            color = SleekGold,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )

                        if (uiState.isNewHighScore) {
                            Text(
                                text = "★ NEW HIGH SCORE! ★",
                                color = SleekGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stats breakdown grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatItem(label = "Accuracy", value = "${uiState.accuracyPercent.toInt()}%")
                            StatItem(label = "Max Combo", value = "${uiState.maxCombo}x")
                            StatItem(label = "Perfects", value = "${uiState.perfectHits}")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Rewards Earned Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SleekCard, RoundedCornerShape(12.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "Earned: ", color = SleekTextSecondary, fontSize = 12.sp)
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = SleekGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "+${uiState.earnedCoins} Coins", color = SleekGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Replay Difficulty Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SleekCard, RoundedCornerShape(12.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GameDifficulty.values().forEach { diff ->
                        val isSelected = replayDifficulty == diff
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) diff.badgeColor else Color.Transparent)
                                .clickable { replayDifficulty = diff }
                                .padding(vertical = 6.dp)
                                .testTag("result_difficulty_${diff.id}")
                        ) {
                            Text(
                                text = diff.label,
                                color = if (isSelected) Color(0xFF0A0C10) else SleekTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                            )
                        }
                    }
                }

                if (!isSeekerConnected) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF15172A),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(SolanaPurple, SolanaGreen))),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onConnectSeeker() }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📱", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Link .skr Seed Vault (+500 🪙)",
                                    color = SolanaGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Mint Genesis Maestro cNFT & verify @$playerHandle",
                                    color = SleekTextSecondary,
                                    fontSize = 9.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SolanaGreen
                            ) {
                                Text(
                                    text = "1-TAP",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val resultContext = LocalContext.current
                Button(
                    onClick = {
                        SolanaBlinksManager.shareBlinkChallenge(
                            context = resultContext,
                            songTitle = uiState.song.title,
                            score = uiState.score,
                            playerHandle = playerHandle
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF131728),
                        contentColor = SolanaGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SolanaGreen.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("⚡ SHARE SOLANA BLINK", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.5.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = SleekCard, contentColor = SleekTextPrimary),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("result_exit_button")
                    ) {
                        Text("Song List", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onPlayAgain(replayDifficulty) },
                        colors = ButtonDefaults.buttonColors(containerColor = replayDifficulty.badgeColor, contentColor = Color(0xFF0A0C10)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.3f).height(48.dp).testTag("result_retry_button")
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PLAY ${replayDifficulty.label.uppercase()}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = SleekTextMuted, fontSize = 10.sp)
        Text(text = value, color = SleekTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
