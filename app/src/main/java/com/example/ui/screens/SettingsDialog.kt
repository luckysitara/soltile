package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.db.UserStats
import com.example.solana.SolanaGreen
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

@Composable
fun SettingsDialog(
    userStats: UserStats,
    onSaveSettings: (Float, Float, Boolean, Int) -> Unit,
    onOpenSeekerDialog: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var soundVol by remember { mutableFloatStateOf(userStats.soundVolume) }
    var sfxVol by remember { mutableFloatStateOf(userStats.sfxVolume) }
    var haptics by remember { mutableStateOf(userStats.hapticsEnabled) }
    var offsetMs by remember { mutableFloatStateOf(userStats.calibrationOffsetMs.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .testTag("settings_dialog")
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, SleekCardBorder, RoundedCornerShape(24.dp)),
        containerColor = SleekSurface,
        title = {
            Text(
                text = "Settings & Audio Calibration",
                color = SleekTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Solana Seeker Banner in Settings
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onDismiss()
                            onOpenSeekerDialog()
                        }
                        .testTag("settings_seeker_link"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF14192A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)),
                                    RoundedCornerShape(10.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Solana Seeker & .skr Identity",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (userStats.isSeekerConnected) "Connected: ${userStats.seekerUsername}" else "Connect Seeker Wallet & MWA",
                                color = if (userStats.isSeekerConnected) SolanaGreen else SleekTextMuted,
                                fontSize = 10.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = SolanaGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Piano Music Volume
                Text(
                    text = "Piano Sound Volume (${(soundVol * 100).toInt()}%)",
                    color = SleekTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = soundVol,
                    onValueChange = { soundVol = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = SleekCyan,
                        activeTrackColor = SleekCyan,
                        inactiveTrackColor = SleekCard
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // SFX Volume
                Text(
                    text = "Sound Effects Volume (${(sfxVol * 100).toInt()}%)",
                    color = SleekTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = sfxVol,
                    onValueChange = { sfxVol = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = SleekPink,
                        activeTrackColor = SleekPink,
                        inactiveTrackColor = SleekCard
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Haptic Feedback Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TouchApp, contentDescription = null, tint = SleekCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Haptic Vibration",
                            color = SleekTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = haptics,
                        onCheckedChange = { haptics = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SleekCyan,
                            checkedTrackColor = SleekCyan.copy(alpha = 0.3f),
                            uncheckedThumbColor = SleekTextMuted,
                            uncheckedTrackColor = SleekCard
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Audio Offset Calibration
                Text(
                    text = "Touch-to-Audio Offset: ${offsetMs.toInt()} ms",
                    color = SleekTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = offsetMs,
                    onValueChange = { offsetMs = it },
                    valueRange = -100f..100f,
                    steps = 20,
                    colors = SliderDefaults.colors(
                        thumbColor = SleekGold,
                        activeTrackColor = SleekGold,
                        inactiveTrackColor = SleekCard
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // How to play guide box
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SleekCard)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = SleekCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("How to Play", color = SleekCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(
                            text = "• Tap falling black tiles as they cross the hit line\n" +
                                    "• Press & hold tiles with long tails until released\n" +
                                    "• Earn 3 Stars to trigger the infinite Endless Rush!\n" +
                                    "• Don't tap empty tracks or miss any falling tile",
                            color = SleekTextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // About Seeker Beats Branding
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Seeker Beats • Solana Chapter 2 Edition (v1.0)",
                        color = SolanaGreen.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveSettings(soundVol, sfxVol, haptics, offsetMs.toInt())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SleekCyan, contentColor = Color(0xFF0A0C10)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("SAVE", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = SleekTextSecondary)
            ) {
                Text("Cancel")
            }
        }
    )
}


