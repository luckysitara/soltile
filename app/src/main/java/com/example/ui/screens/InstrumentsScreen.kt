package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UnlockedInstrument
import com.example.data.db.UserStats
import com.example.model.InstrumentType
import com.example.model.Pitch
import com.example.ui.theme.SleekBackground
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
fun InstrumentsScreen(
    userStats: UserStats,
    unlockedInstruments: List<UnlockedInstrument>,
    onSelectInstrument: (String) -> Unit,
    onUnlockInstrument: (String, Int) -> Unit,
    onPreviewInstrument: (InstrumentType) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedIds = unlockedInstruments.map { it.instrumentId }.toSet() + "grand_piano"
    val allInstruments = InstrumentType.values().toList()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {

            // Header Title
            Column {
                Text(
                    text = "BAND SOUND PACKS",
                    color = SleekTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Switch instrument synthesizers to change timbre and music style",
                    color = SleekTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        items(allInstruments) { instrument ->
            val isUnlocked = unlockedIds.contains(instrument.id)
            val isSelected = userStats.selectedInstrumentId == instrument.id
            val canAfford = userStats.coins >= instrument.unlockCostCoins

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) instrument.badgeColor else SleekCardBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        if (isUnlocked) {
                            onSelectInstrument(instrument.id)
                        }
                    }
                    .testTag("instrument_card_${instrument.id}"),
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
                        // Emoji Icon
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(instrument.badgeColor.copy(alpha = 0.3f), instrument.badgeColor.copy(alpha = 0.05f))
                                    ),
                                    CircleShape
                                )
                                .border(1.5.dp, instrument.badgeColor, CircleShape)
                        ) {
                            Text(text = instrument.emoji, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = instrument.displayName,
                                    color = SleekTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = instrument.badgeColor.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "ACTIVE",
                                            color = instrument.badgeColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = instrument.subtitle,
                                color = SleekTextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Preview Button & Action Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onPreviewInstrument(instrument) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(SleekCard, CircleShape)
                                .border(1.dp, SleekCardBorder, CircleShape)
                                .testTag("preview_instrument_${instrument.id}")
                        ) {
                            Icon(
                                Icons.Default.VolumeUp,
                                contentDescription = "Preview sound",
                                tint = instrument.badgeColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (isUnlocked) {
                            if (isSelected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(instrument.badgeColor, CircleShape)
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onSelectInstrument(instrument.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SleekCard,
                                        contentColor = SleekTextPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("USE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = { onUnlockInstrument(instrument.id, instrument.unlockCostCoins) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SleekGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${instrument.unlockCostCoins} 🪙", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
