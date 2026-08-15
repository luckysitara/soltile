package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.Achievement
import com.example.data.db.UserStats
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
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.example.solana.SolanaGreen
import com.example.solana.SolanaPurple
import com.example.solana.SolanaTransactionManager
import kotlinx.coroutines.launch

@Composable
fun QuestsScreen(
    userStats: UserStats,
    achievements: List<Achievement>,
    onClaimAchievement: (String) -> Unit,
    onSpinWheelReward: (Int, Int) -> Unit,
    onToggleVip: (Boolean) -> Unit,
    activityResultSender: ActivityResultSender? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasSpunToday by remember { mutableStateOf(false) }
    var spinResultMsg by remember { mutableStateOf<String?>(null) }
    var isPayingVip by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Quests & VIP Pass",
                color = SleekTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Complete musical feats, spin lucky rewards, and activate VIP pass perks",
                color = SleekTextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // VIP Membership Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, SleekGold, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2E1065), Color(0xFF6B21A8), Color(0xFF9333EA))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = SleekGold, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "VIP ROYAL PASS",
                                        color = SleekGold,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = if (userStats.isVip) "ACTIVE MEMBERSHIP" else "UNLIMITED RHYTHM POWER",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Button(
                                onClick = { onToggleVip(!userStats.isVip) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userStats.isVip) SleekGreen else SleekGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("vip_toggle_button")
                            ) {
                                Text(
                                    text = if (userStats.isVip) "ACTIVE ✓" else "ACTIVATE",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "• Free unlimited song revives (no diamond cost)\n• 1.5x Coin & EXP boost on all song plays\n• Exclusive Gold Crown profile badge",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )

                        if (!userStats.isVip && activityResultSender != null && userStats.isSeekerConnected) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    if (!isPayingVip) {
                                        isPayingVip = true
                                        scope.launch {
                                            val res = SolanaTransactionManager.payWithSol(
                                                sender = activityResultSender,
                                                amountSol = 0.05,
                                                itemTitle = "VIP Royal Pass"
                                            )
                                            isPayingVip = false
                                            res.onSuccess { sig ->
                                                onToggleVip(true)
                                                Toast.makeText(context, "👑 VIP Pass Activated on Solana! Sig: ${sig.take(8)}...", Toast.LENGTH_LONG).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, "Payment: ${err.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolanaGreen,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isPayingVip,
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Text(
                                    text = if (isPayingVip) "AUTHORIZING SEED VAULT..." else "⚡ BUY VIP PASS (0.05 SOL)",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Lucky Spin Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, SleekCardBorder, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFF78350F))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Casino, contentDescription = null, tint = Color(0xFF0A0C10), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DAILY LUCKY SPIN",
                                    color = Color(0xFF0A0C10),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "Streak: ${userStats.dailyStreak}d",
                                color = Color(0xFF0A0C10).copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (spinResultMsg != null) spinResultMsg!! else "Spin the wheel for guaranteed bonus diamonds and coins!",
                            color = Color(0xFF0A0C10).copy(alpha = 0.95f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (!hasSpunToday) {
                                    hasSpunToday = true
                                    val coins = listOf(100, 150, 200, 300, 500).random()
                                    val diamonds = listOf(1, 2, 3, 5).random()
                                    spinResultMsg = "Lucky Prize: +$coins Coins & +$diamonds Diamonds!"
                                    onSpinWheelReward(coins, diamonds)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0A0C10),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !hasSpunToday,
                            modifier = Modifier.testTag("lucky_spin_button")
                        ) {
                            Text(if (hasSpunToday) "CLAIMED TODAY" else "SPIN NOW", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Milestones & Achievements",
                color = SleekTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(achievements, key = { it.id }) { ach ->
            AchievementCard(
                achievement = ach,
                onClaim = { onClaimAchievement(ach.id) }
            )
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: Achievement,
    onClaim: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SleekCardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SleekSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                        .size(42.dp)
                        .background(
                            if (achievement.isClaimed) SleekCard else SleekPrimaryVariant.copy(alpha = 0.3f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (achievement.isClaimed) Icons.Default.Check else Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (achievement.isClaimed) SleekGreen else SleekGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = achievement.title,
                        color = SleekTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = achievement.description,
                        color = SleekTextSecondary,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val progressRatio = (achievement.progress.toFloat() / achievement.maxProgress).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .width(130.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = SleekCyan,
                        trackColor = SleekCard
                    )
                }
            }

            // Reward / Claim button
            if (achievement.isClaimed) {
                Text(
                    text = "CLAIMED",
                    color = SleekTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            } else if (achievement.isCompleted) {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = SleekGold, contentColor = Color(0xFF0A0C10)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("claim_achievement_${achievement.id}")
                ) {
                    Text("CLAIM", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "+${achievement.rewardCoins}", color = SleekGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = SleekGold, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
