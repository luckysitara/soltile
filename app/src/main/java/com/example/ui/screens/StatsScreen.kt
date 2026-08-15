package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SongLibrary
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.example.data.db.SongRecord
import com.example.data.db.UserStats
import com.example.solana.SolanaBlinksManager
import com.example.solana.SolanaGreen
import com.example.solana.SolanaLeaderboardManager
import com.example.solana.SolanaNftBadge
import com.example.solana.SolanaNftManager
import com.example.solana.SolanaPurple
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
import kotlinx.coroutines.launch

enum class StatsTab(val title: String) {
    SOLANA_RECORDS("Song Records"),
    GLOBAL_LEADERBOARD("Solana Leaderboard"),
    CNFT_BADGES("cNFT Badges")
}

@Composable
fun StatsScreen(
    userStats: UserStats,
    songRecords: List<SongRecord>,
    onOpenSeekerDialog: () -> Unit = {},
    activityResultSender: ActivityResultSender? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedStatsTab by remember { mutableStateOf(StatsTab.SOLANA_RECORDS) }
    val badges = remember { mutableStateListOf(*SolanaNftManager.defaultBadges.toTypedArray()) }
    var mintingBadgeId by remember { mutableStateOf<String?>(null) }

    val totalStars = remember(songRecords) {
        songRecords.sumOf { it.starsEarned }
    }
    val totalCrowns = remember(songRecords) {
        songRecords.sumOf { it.crownsEarned }
    }
    val totalPlays = remember(songRecords) {
        songRecords.sumOf { it.playCount }
    }
    val averageAccuracy = remember(songRecords) {
        val played = songRecords.filter { it.playCount > 0 }
        if (played.isEmpty()) 100f else (played.map { it.accuracyPercent }.sum() / played.size)
    }

    val expNeeded = userStats.playerLevel * 150
    val expProgress = (userStats.currentExp.toFloat() / expNeeded).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Seeker Profile & Stats",
                        color = SleekTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Solana Chapter 2 Ecosystem",
                        color = SolanaGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IconButton(
                    onClick = {
                        SolanaBlinksManager.shareBlinkChallenge(
                            context = context,
                            songTitle = "Seeker Beats High Score",
                            score = totalStars * 1000,
                            playerHandle = userStats.seekerUsername ?: "seeker.skr"
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.IosShare,
                        contentDescription = "Share Blink",
                        tint = SolanaGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Profile Avatar Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.5.dp,
                        if (userStats.isSeekerConnected) {
                            Brush.linearGradient(listOf(SolanaPurple, SolanaGreen))
                        } else {
                            Brush.linearGradient(listOf(SleekCardBorder, SleekCardBorder))
                        },
                        RoundedCornerShape(20.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = SleekSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                if (userStats.isSeekerConnected) {
                                    Brush.linearGradient(listOf(SolanaPurple, SolanaGreen))
                                } else {
                                    Brush.radialGradient(listOf(SleekPrimaryVariant, SleekPrimary))
                                },
                                CircleShape
                            )
                    ) {
                        if (userStats.isSeekerConnected) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(34.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFF0A0C10),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = userStats.displayName,
                                color = if (userStats.isSeekerConnected) SolanaGreen else SleekTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (userStats.isSeekerConnected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = SolanaGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = if (userStats.isSeekerConnected) "Solana Seeker Maestro • Lv.${userStats.playerLevel}" else "Level ${userStats.playerLevel} Maestro",
                            color = if (userStats.isSeekerConnected) SolanaPurple else SleekCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { expProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (userStats.isSeekerConnected) SolanaGreen else SleekCyan,
                            trackColor = SleekCard
                        )
                        Text(
                            text = "${userStats.currentExp} / $expNeeded EXP",
                            color = SleekTextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Solana Seeker Device Integration Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(SolanaPurple.copy(alpha = 0.8f), SolanaGreen.copy(alpha = 0.8f))),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onOpenSeekerDialog() }
                    .testTag("seeker_hardware_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131728))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Seeker",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Solana Seeker Seed Vault",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (userStats.isSeekerConnected) {
                            Text(
                                text = "Connected: ${userStats.seekerUsername ?: "seeker.skr"} (Protected)",
                                color = SolanaGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Connect MWA & link your .skr handle (+500 Coins bonus)",
                                color = SleekTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = SolanaGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 4 Key Stats Tiles
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Stars",
                    value = "$totalStars",
                    icon = Icons.Default.Star,
                    iconTint = SleekGold,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Crowns",
                    value = "$totalCrowns",
                    icon = Icons.Default.WorkspacePremium,
                    iconTint = Color(0xFFFF9100),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Accuracy",
                    value = "${averageAccuracy.toInt()}%",
                    icon = Icons.Default.EmojiEvents,
                    iconTint = SleekGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Plays",
                    value = "$totalPlays",
                    icon = Icons.Default.Leaderboard,
                    iconTint = SleekCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section Tabs
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SleekSurface, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatsTab.values().forEach { tab ->
                    val isSelected = selectedStatsTab == tab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(listOf(SolanaPurple, SolanaGreen))
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedStatsTab = tab }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = tab.title,
                            color = if (isSelected) Color.Black else SleekTextSecondary,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Tab Content
        when (selectedStatsTab) {
            StatsTab.SOLANA_RECORDS -> {
                items(SongLibrary.songs) { song ->
                    val record = songRecords.find { it.songId == song.id }
                    val highScore = record?.highScore ?: 0

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, SleekCardBorder, RoundedCornerShape(14.dp)),
                        color = SleekSurface,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    color = SleekTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${song.artist} • ${song.bpm} BPM",
                                    color = SleekTextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (highScore > 0) "$highScore pts" else "Not played",
                                    color = if (highScore > 0) SleekGold else SleekTextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Row {
                                    for (i in 1..3) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (i <= (record?.starsEarned ?: 0)) SleekGold else SleekCardBorder,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StatsTab.GLOBAL_LEADERBOARD -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .border(1.dp, SolanaGreen.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1A1C))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🏆", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Weekly Seeker Prize Pool: 35.0 SOL",
                                    color = SolanaGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Top 50 verified .skr & .sol players share weekly smart contract payouts",
                                    color = SleekTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Player's Own Rank & On-Chain Attestation Card
                item {
                    var isAttesting by remember { mutableStateOf(false) }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .border(1.5.dp, SolanaGreen, RoundedCornerShape(16.dp)),
                        color = Color(0xFF131A26),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)), CircleShape)
                                ) {
                                    Text("👑", fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "@${userStats.displayName}",
                                            color = SolanaGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp
                                        )
                                        if (userStats.isSeekerConnected) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "Verified",
                                                tint = SolanaGreen,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${userStats.trophies} 🏆 • ${userStats.battleWins} Wins",
                                        color = SleekTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            if (userStats.isSeekerConnected && activityResultSender != null) {
                                Button(
                                    onClick = {
                                        if (!isAttesting) {
                                            isAttesting = true
                                            scope.launch {
                                                val res = SolanaLeaderboardManager.signAndSubmitScore(
                                                    sender = activityResultSender,
                                                    score = userStats.trophies,
                                                    songTitle = "Global Seeker Leaderboard",
                                                    handle = userStats.displayName
                                                )
                                                isAttesting = false
                                                res.onSuccess { sig ->
                                                    Toast.makeText(context, "⚡ Score Verified On-Chain! Sig: ${sig.take(8)}...", Toast.LENGTH_SHORT).show()
                                                }.onFailure { err ->
                                                    Toast.makeText(context, "Attestation: ${err.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SolanaGreen,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isAttesting
                                ) {
                                    Text(
                                        text = if (isAttesting) "SIGNING..." else "ATTEST ⚡",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                items(SolanaLeaderboardManager.globalRankings) { player ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(
                                1.dp,
                                if (player.rank <= 3) SolanaGreen.copy(alpha = 0.5f) else SleekCardBorder,
                                RoundedCornerShape(14.dp)
                            ),
                        color = SleekSurface,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                                        .size(28.dp)
                                        .background(
                                            if (player.rank == 1) SleekGold
                                            else if (player.rank == 2) Color(0xFFC0C0C0)
                                            else if (player.rank == 3) Color(0xFFCD7F32)
                                            else SleekCard,
                                            CircleShape
                                        )
                                ) {
                                    Text(
                                        text = "#${player.rank}",
                                        color = if (player.rank <= 3) Color.Black else SleekTextPrimary,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(text = player.avatarEmoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = player.handle,
                                            color = SleekTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        if (player.isSeedVaultVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = null,
                                                tint = SolanaGreen,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${player.winRatePercent}% Win Rate • ${player.trophies} 🏆",
                                        color = SleekTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${player.prizePoolSol} SOL",
                                    color = SolanaGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Prize Tier",
                                    color = SleekTextMuted,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            StatsTab.CNFT_BADGES -> {
                items(badges) { badge ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .border(1.dp, badge.rarityColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SleekSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(badge.rarityColor.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, badge.rarityColor, CircleShape)
                            ) {
                                Text(text = badge.iconEmoji, fontSize = 22.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = badge.title,
                                        color = SleekTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(badge.rarityColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = badge.rarity.uppercase(),
                                            color = badge.rarityColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Text(
                                    text = badge.description,
                                    color = SleekTextSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                if (badge.isMinted && badge.txSignature != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clickable {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse(SolanaNftManager.getExplorerUrl(badge.txSignature))
                                                )
                                                context.startActivity(intent)
                                            }
                                    ) {
                                        Text(
                                            text = "cNFT Minted: ${badge.txSignature.take(8)}...${badge.txSignature.takeLast(6)}",
                                            color = SolanaGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.OpenInNew,
                                            contentDescription = null,
                                            tint = SolanaGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (badge.isMinted) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SolanaGreen.copy(alpha = 0.15f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SolanaGreen)
                                ) {
                                    Text(
                                        text = "MINTED",
                                        color = SolanaGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                val isCurrentlyMinting = mintingBadgeId == badge.id
                                Button(
                                    onClick = {
                                        scope.launch {
                                            mintingBadgeId = badge.id
                                            val (ok, txSig) = SolanaNftManager.mintBadgeOnChain(
                                                badgeId = badge.id,
                                                walletAddress = userStats.seekerWalletAddress ?: "seeker.skr",
                                                sender = activityResultSender
                                            )
                                            mintingBadgeId = null
                                            if (ok) {
                                                val index = badges.indexOfFirst { it.id == badge.id }
                                                if (index >= 0) {
                                                    badges[index] = badge.copy(isMinted = true, txSignature = txSig)
                                                }
                                                Toast.makeText(context, "⚡ cNFT Badge Minted on Solana!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isCurrentlyMinting,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SolanaPurple,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    if (isCurrentlyMinting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("MINT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SleekCardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SleekSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, color = SleekTextSecondary, fontSize = 11.sp)
                Text(text = value, color = SleekTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
