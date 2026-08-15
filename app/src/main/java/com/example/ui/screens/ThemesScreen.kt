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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UnlockedSkin
import com.example.data.db.UserStats
import com.example.model.ThemeSkin
import com.example.model.ThemeSkins
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekCard
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCyan
import com.example.ui.theme.SleekGold
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryVariant
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary

@Composable
fun ThemesScreen(
    userStats: UserStats,
    unlockedSkins: List<UnlockedSkin>,
    onSelectSkin: (String) -> Unit,
    onUnlockSkin: (ThemeSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedIds = unlockedSkins.map { it.skinId }.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Tile Themes & Skins",
            color = SleekTextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Customize your piano keys and glowing hit effects",
            color = SleekTextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(ThemeSkins.allSkins, key = { it.id }) { skin ->
                val isUnlocked = unlockedIds.contains(skin.id) || skin.isDefaultUnlocked
                val isSelected = userStats.selectedThemeId == skin.id

                ThemeCard(
                    skin = skin,
                    isUnlocked = isUnlocked,
                    isSelected = isSelected,
                    onSelect = { onSelectSkin(skin.id) },
                    onUnlock = { onUnlockSkin(skin) }
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    skin: ThemeSkin,
    isUnlocked: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUnlock: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) SleekCyan else SleekCardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable {
                if (isUnlocked) onSelect() else onUnlock()
            }
            .testTag("theme_card_${skin.id}"),
        colors = CardDefaults.cardColors(containerColor = SleekSurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Live Preview of 4 Mini Tile Tracks
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(skin.trackBrush)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(55.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(skin.singleTileBrush)
                    )
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(75.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(skin.holdTileBrush)
                    )
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(45.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(skin.bonusTileBrush)
                    )
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .background(SleekCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = Color(0xFF0A0C10),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = skin.name,
                color = SleekTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = skin.description,
                color = SleekTextSecondary,
                fontSize = 10.sp,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )

            if (isSelected) {
                Button(
                    onClick = onSelect,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekCyan.copy(alpha = 0.15f), contentColor = SleekCyan),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekCyan.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("EQUIPPED", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else if (isUnlocked) {
                Button(
                    onClick = onSelect,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekCard, contentColor = SleekTextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("USE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else {
                Button(
                    onClick = onUnlock,
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (skin.costDiamonds > 0) SleekPrimaryVariant else SleekGold,
                        contentColor = if (skin.costDiamonds > 0) Color.White else Color(0xFF0A0C10)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    if (skin.costDiamonds > 0) {
                        Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${skin.costDiamonds}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    } else {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${skin.costCoins}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

