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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SongLibrary
import com.example.data.db.SongRecord
import com.example.data.db.UserStats
import com.example.model.GameDifficulty
import com.example.model.Song
import com.example.model.SongGenre
import com.example.solana.SolanaGreen
import com.example.solana.SolanaPurple
import com.example.ui.components.DifficultySelectDialog
import com.example.ui.components.SongCard
import com.example.ui.components.TopBar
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

enum class HomeTab(val label: String, val iconEmoji: String) {
    SONGS("Songs", "🎵"),
    BATTLE("1v1 PvP", "⚔️"),
    INSTRUMENTS("Band", "🎹"),
    THEMES("Skins", "🎨"),
    QUESTS("Quests", "🏆"),
    STATS("Profile", "👤")
}

@Composable
fun HomeScreen(
    userStats: UserStats,
    songRecords: List<SongRecord>,
    previewingSongId: String?,
    customSongs: List<Song> = emptyList(),
    onPlaySong: (Song, GameDifficulty) -> Unit,
    onPreviewSong: (Song) -> Unit,
    onUnlockSong: (Song) -> Unit,
    onSettingsClick: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onNavigateTab: (HomeTab) -> Unit,
    activeTab: HomeTab,
    onSeekerClick: () -> Unit = { onNavigateTab(HomeTab.STATS) },
    onImportCustomSongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedGenre by remember { mutableStateOf(SongGenre.ALL) }
    var selectedDifficulty by remember { mutableStateOf(GameDifficulty.MEDIUM) }
    var searchQuery by remember { mutableStateOf("") }
    var songForDifficultySelect by remember { mutableStateOf<Song?>(null) }

    val recordMap = remember(songRecords) {
        songRecords.associateBy { it.songId }
    }

    val allAvailableSongs = remember(customSongs) {
        customSongs + SongLibrary.songs
    }

    val filteredSongs = remember(selectedGenre, searchQuery, allAvailableSongs) {
        allAvailableSongs.filter { song ->
            val matchGenre = (selectedGenre == SongGenre.ALL || song.genre == selectedGenre)
            val matchSearch = searchQuery.isBlank() ||
                    song.title.contains(searchQuery, ignoreCase = true) ||
                    song.artist.contains(searchQuery, ignoreCase = true)
            matchGenre && matchSearch
        }
    }

    // Difficulty Selection Dialog
    songForDifficultySelect?.let { song ->
        DifficultySelectDialog(
            song = song,
            initialDifficulty = selectedDifficulty,
            onConfirmPlay = { diff ->
                selectedDifficulty = diff
                songForDifficultySelect = null
                onPlaySong(song, diff)
            },
            onDismiss = { songForDifficultySelect = null }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Featured Hero Banner
        item {
            FeaturedHeroCard(
                onQuickPlay = {
                    val randomSong = SongLibrary.songs.first()
                    songForDifficultySelect = randomSong
                },
                onDailyRewardClick = onClaimDailyReward
            )
        }

            // Search Field
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = SleekSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = SleekTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search songs or artists...",
                                    color = SleekTextMuted,
                                    fontSize = 13.sp
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = SleekTextPrimary,
                                unfocusedTextColor = SleekTextPrimary
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("song_search_input")
                        )
                    }
                }
            }

            // Seeker Genesis Welcome Banner (Progressive Onboarding)
            if (!userStats.isSeekerConnected) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clickable { onSeekerClick() }
                            .testTag("seeker_banner_connect"),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF141328),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(listOf(SolanaPurple, SolanaGreen))
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                            Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)),
                                            CircleShape
                                        )
                                ) {
                                    Text("⚡", fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "SEEKER BONUS: +500 COINS",
                                        color = SolanaGreen,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Link your @${userStats.displayName} in 1-tap",
                                        color = SleekTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SolanaGreen
                            ) {
                                Text(
                                    text = "CLAIM",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Genre Pill Chips
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SongGenre.values()) { genre ->
                        val isSelected = selectedGenre == genre
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) SleekCyan.copy(alpha = 0.2f) else SleekSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SleekCyan else SleekCardBorder
                            ),
                            modifier = Modifier
                                .clickable { selectedGenre = genre }
                                .testTag("genre_tab_${genre.name}")
                        ) {
                            Text(
                                text = genre.label,
                                color = if (isSelected) SleekCyan else SleekTextSecondary,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Custom Audio Import Banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onImportCustomSongClick() }
                        .testTag("custom_mp3_import_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF131024),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(SolanaPurple, SolanaGreen))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎧", fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "UPLOAD & PLAY YOUR OWN MP3",
                                    color = SolanaGreen,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Procedural on-device beat engine with vocals",
                                    color = SleekTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolanaGreen
                        ) {
                            Text(
                                text = "IMPORT",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Song List Title Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (selectedGenre == SongGenre.CUSTOM) "Custom Uploads (${filteredSongs.size})" else "Song Catalog (${filteredSongs.size})",
                        color = SleekTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${userStats.playerLevel} Stars Tier",
                        color = SleekGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (filteredSongs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎵", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (selectedGenre == SongGenre.CUSTOM) "No Custom Tracks Imported Yet" else "No songs found",
                                color = SleekTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (selectedGenre == SongGenre.CUSTOM) "Pick any MP3 or audio file to generate your first custom beat map!" else "Try searching with a different keyword",
                                color = SleekTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            if (selectedGenre == SongGenre.CUSTOM) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = onImportCustomSongClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = SolanaGreen, contentColor = Color.Black),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("IMPORT MP3 NOW ⚡", fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }

            // Song Cards
            items(filteredSongs, key = { it.id }) { song ->
                SongCard(
                    song = song,
                    record = recordMap[song.id],
                    isPlayingPreview = previewingSongId == song.id,
                    onPlayClick = { songForDifficultySelect = song },
                    onPreviewClick = { onPreviewSong(song) },
                    onUnlockClick = { onUnlockSong(song) }
                )
            }
        }
}

@Composable
private fun FeaturedHeroCard(
    onQuickPlay: () -> Unit,
    onDailyRewardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, SleekCardBorder, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF4C1D95), Color(0xFF831843), Color(0xFF1E1B4B))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SEEKER BEATS • SOLANA MOBILE",
                        color = Color(0xFF14F195),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )

                    // Daily Reward Button
                    Button(
                        onClick = onDailyRewardClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekGold,
                            contentColor = Color(0xFF0A0C10)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("daily_reward_button")
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Daily Chest", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Master the Solana Rhythm",
                    color = SleekTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Experience sub-second rhythm tapping on Seeker Chapter 2 with Seed Vault security and 1v1 PvP Solana micro-wagers!",
                    color = SleekTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onQuickPlay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekCyan,
                            contentColor = Color(0xFF0A0C10)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("quick_play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("QUICK PLAY", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
