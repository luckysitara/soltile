package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserStats
import com.example.solana.SolanaGreen
import com.example.solana.SolanaPurple
import com.example.ui.theme.SleekCard
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCyan
import com.example.ui.theme.SleekGold
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryVariant
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun TopBar(
    userStats: UserStats,
    onSettingsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSeekerClick: () -> Unit = onProfileClick,
    modifier: Modifier = Modifier
) {
    val expNeeded = userStats.playerLevel * 150
    val expProgress = (userStats.currentExp.toFloat() / expNeeded).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .border(1.dp, SleekCardBorder, RoundedCornerShape(20.dp)),
        color = SleekSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Player Level & EXP / .skr Handle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSeekerClick() }
                    .padding(4.dp)
                    .testTag("profile_badge")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            brush = if (userStats.isSeekerConnected) {
                                Brush.linearGradient(listOf(SolanaPurple, SolanaGreen))
                            } else {
                                Brush.radialGradient(listOf(SleekPrimaryVariant, SleekPrimary))
                            },
                            shape = CircleShape
                        )
                ) {
                    if (userStats.isSeekerConnected) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Seeker",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Lv.${userStats.playerLevel}",
                            color = Color(0xFF0A0C10),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.widthIn(max = 110.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = userStats.displayName,
                            color = if (userStats.isSeekerConnected) SolanaGreen else SleekTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (userStats.isSeekerConnected) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = SolanaGreen,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { expProgress },
                        modifier = Modifier
                            .width(55.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (userStats.isSeekerConnected) SolanaGreen else SleekCyan,
                        trackColor = SleekCard
                    )
                }
            }

            // Currency & Seeker Quick Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Coins
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(SleekCard, RoundedCornerShape(12.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                        .testTag("coins_counter")
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins",
                        tint = SleekGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${userStats.coins}",
                        color = SleekGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Diamonds
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(SleekCard, RoundedCornerShape(12.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                        .testTag("diamonds_counter")
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = "Diamonds",
                        tint = SleekCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${userStats.diamonds}",
                        color = SleekCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Settings Gear
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(34.dp)
                        .background(SleekCard, CircleShape)
                        .border(1.dp, SleekCardBorder, CircleShape)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = SleekTextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

