package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SongLibrary
import com.example.data.db.UserStats
import com.example.model.GameDifficulty
import com.example.model.Song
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
import kotlinx.coroutines.delay
import kotlin.random.Random

data class BattleArena(
    val id: String,
    val name: String,
    val minTrophies: Int,
    val wagerCoins: Int,
    val trophyReward: Int,
    val difficulty: GameDifficulty,
    val badgeColor: Color,
    val iconEmoji: String
)

val BATTLE_ARENAS = listOf(
    BattleArena(
        id = "bronze_court",
        name = "Beginner Stage",
        minTrophies = 0,
        wagerCoins = 50,
        trophyReward = 20,
        difficulty = GameDifficulty.EASY,
        badgeColor = Color(0xFF00E676),
        iconEmoji = "🥉"
    ),
    BattleArena(
        id = "silver_hall",
        name = "Pro Rhythm Arena",
        minTrophies = 200,
        wagerCoins = 150,
        trophyReward = 35,
        difficulty = GameDifficulty.MEDIUM,
        badgeColor = Color(0xFF00E5FF),
        iconEmoji = "🥈"
    ),
    BattleArena(
        id = "gold_championship",
        name = "Master Champions League",
        minTrophies = 600,
        wagerCoins = 300,
        trophyReward = 50,
        difficulty = GameDifficulty.HARD,
        badgeColor = Color(0xFFFFD700),
        iconEmoji = "👑"
    ),
    BattleArena(
        id = "solana_speed_arena",
        name = "⚡ Solana Speed Wager Arena",
        minTrophies = 400,
        wagerCoins = 250,
        trophyReward = 75,
        difficulty = GameDifficulty.HARD,
        badgeColor = Color(0xFF14F195),
        iconEmoji = "⚡"
    )
)

val OPPONENT_NAMES = listOf(
    "solseeker.skr" to "📱",
    "NeonVirtuoso" to "⚡",
    "TokyoMelody" to "🌸",
    "genesis_beat.skr" to "🛡️",
    "RhythmGod99" to "🔥",
    "ChopinFanatic" to "🎹",
    "precious_flow.skr" to "👑",
    "CyberBeast" to "👾",
    "maestro_sol.skr" to "🚀",
    "AcousticSoul" to "🎸"
)

@Composable
fun BattleScreen(
    userStats: UserStats,
    onStartBattleMatch: (song: Song, difficulty: GameDifficulty, opponentName: String, opponentAvatar: String, wagerCoins: Int, trophies: Int) -> Unit,
    onOpenSeekerDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedArena by remember { mutableStateOf(BATTLE_ARENAS[1]) }
    var isSearchingMatch by remember { mutableStateOf(false) }
    var matchedOpponent by remember { mutableStateOf<Pair<String, String>?>(null) }
    var matchedSong by remember { mutableStateOf<Song?>(null) }

    // Matchmaking Simulation
    LaunchedEffect(isSearchingMatch) {
        if (isSearchingMatch) {
            matchedOpponent = null
            matchedSong = null
            delay(1800) // Realistic search time
            val opponent = OPPONENT_NAMES.random()
            val availableSongs = SongLibrary.songs
            val song = availableSongs.random()
            matchedOpponent = opponent
            matchedSong = song
            delay(1200) // Brief showdown display
            onStartBattleMatch(
                song,
                selectedArena.difficulty,
                opponent.first,
                opponent.second,
                selectedArena.wagerCoins,
                selectedArena.trophyReward
            )
            isSearchingMatch = false
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {

            // Header Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "1v1 BATTLE ARENA",
                        color = SleekTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Real-time rhythm duel against global players",
                        color = SleekTextSecondary,
                        fontSize = 12.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SleekGold.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SleekGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${userStats.trophies} 🏆",
                            color = SleekGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Rank & Stats Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, SleekCardBorder, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = SleekCard)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .background(
                                    Brush.radialGradient(listOf(SleekPrimaryVariant, SleekPrimary)),
                                    CircleShape
                                )
                                .border(2.dp, SleekGold, CircleShape)
                        ) {
                            Text(text = "👑", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            val rankTitle = when {
                                userStats.trophies >= 1000 -> "Grandmaster"
                                userStats.trophies >= 600 -> "Diamond Virtuoso"
                                userStats.trophies >= 300 -> "Gold Pianist"
                                userStats.trophies >= 100 -> "Silver Maestro"
                                else -> "Bronze Rookie"
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "@${userStats.displayName}",
                                    color = if (userStats.isSeekerConnected) Color(0xFF14F195) else SleekCyan,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                                if (userStats.isSeekerConnected) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Seeker",
                                        tint = Color(0xFF14F195),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$rankTitle • Level ${userStats.playerLevel}",
                                color = SleekTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Win / Loss Record
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${userStats.battleWins}", color = SleekGreen, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text(text = "WINS", color = SleekTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(SleekCardBorder))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${userStats.battleLosses}", color = SleekPink, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text(text = "LOSSES", color = SleekTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Arena Selection Title
        item {
            Text(
                text = "SELECT BATTLE LEAGUE",
                color = SleekTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        // Arena Cards
        items(BATTLE_ARENAS.size) { index ->
            val arena = BATTLE_ARENAS[index]
            val isSelected = selectedArena == arena
            val isUnlocked = userStats.trophies >= arena.minTrophies
            val canAffordWager = userStats.coins >= arena.wagerCoins

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) arena.badgeColor else SleekCardBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = isUnlocked && !isSearchingMatch) {
                        selectedArena = arena
                    }
                    .testTag("battle_arena_${arena.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) SleekCard.copy(alpha = 0.95f) else SleekSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .background(arena.badgeColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, arena.badgeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Text(text = arena.iconEmoji, fontSize = 22.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = arena.name,
                                    color = SleekTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(arena.difficulty.badgeColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = arena.difficulty.label,
                                        color = arena.difficulty.badgeColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Stake: ${arena.wagerCoins} 🪙",
                                    color = SleekGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Prize: +${arena.trophyReward} 🏆",
                                    color = arena.badgeColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!isUnlocked) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SleekPink.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Req: ${arena.minTrophies} 🏆",
                                color = SleekPink,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else if (isSelected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(arena.badgeColor, CircleShape)
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Action Match Button / Searching Indicator
        item {
            Spacer(modifier = Modifier.height(8.dp))

            if (!isSearchingMatch) {
                val canPlay = userStats.coins >= selectedArena.wagerCoins

                Button(
                    onClick = { isSearchingMatch = true },
                    enabled = canPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedArena.badgeColor,
                        contentColor = Color(0xFF0A0C10)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("start_matchmaking_button")
                ) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (canPlay) "FIND 1v1 MATCH (${selectedArena.wagerCoins} 🪙)" else "NOT ENOUGH COINS",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            } else {
                // Matchmaking Radar Dialog Card
                MatchmakingRadarCard(
                    arena = selectedArena,
                    userStats = userStats,
                    matchedOpponent = matchedOpponent,
                    matchedSong = matchedSong,
                    onCancel = { isSearchingMatch = false }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MatchmakingRadarCard(
    arena: BattleArena,
    userStats: UserStats,
    matchedOpponent: Pair<String, String>?,
    matchedSong: Song?,
    onCancel: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.5.dp, arena.badgeColor, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SleekSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (matchedOpponent == null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .scale(pulseScale)
                        .background(arena.badgeColor.copy(alpha = 0.15f), CircleShape)
                        .border(2.dp, arena.badgeColor, CircleShape)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(72.dp),
                        color = arena.badgeColor,
                        strokeWidth = 3.dp
                    )
                    Text(text = "📡", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SEARCHING FOR RIVAL...",
                    color = SleekTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Connecting to global matchmaking pool",
                    color = SleekTextSecondary,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(containerColor = SleekCard, contentColor = SleekTextPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CANCEL")
                }
            } else {
                // Showdown Match Found Card!
                Text(
                    text = "MATCH FOUND!",
                    color = arena.badgeColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // You
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    if (userStats.isSeekerConnected) Color(0xFF14F195).copy(alpha = 0.2f) else SleekCyan.copy(alpha = 0.2f),
                                    CircleShape
                                )
                                .border(
                                    2.dp,
                                    if (userStats.isSeekerConnected) Color(0xFF14F195) else SleekCyan,
                                    CircleShape
                                )
                        ) {
                            Text(text = if (userStats.isSeekerConnected) "📱" else "😎", fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (userStats.isSeekerConnected) (userStats.seekerUsername ?: "YOU") else "YOU",
                            color = if (userStats.isSeekerConnected) Color(0xFF14F195) else SleekCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    Text(text = "VS", color = SleekPink, fontWeight = FontWeight.Black, fontSize = 22.sp)

                    // Opponent
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .background(SleekPink.copy(alpha = 0.2f), CircleShape)
                                .border(2.dp, SleekPink, CircleShape)
                        ) {
                            Text(text = matchedOpponent.second, fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = matchedOpponent.first, color = SleekPink, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                matchedSong?.let { song ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SleekCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder)
                    ) {
                        Text(
                            text = "Track: \"${song.title}\"",
                            color = SleekTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
