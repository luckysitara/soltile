package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.NoteEvent
import com.example.model.Pitch
import com.example.model.Song
import com.example.model.SongGenre
import com.example.model.TileType

object SongLibrary {

    private fun chart(
        bpm: Int,
        noteDefs: List<Pair<Pitch, Float>>, // Pitch to duration in beats
        lanePattern: List<Int> = listOf(0, 1, 2, 3, 2, 1, 0, 2, 1, 3, 0, 2)
    ): List<NoteEvent> {
        val list = mutableListOf<NoteEvent>()
        var currentBeat = 0.0f
        var id = 1
        var laneIndex = 0

        noteDefs.forEach { (pitch, duration) ->
            val lane = lanePattern[laneIndex % lanePattern.size]
            laneIndex++

            val isHold = duration >= 1.2f
            val isBonus = (id % 15 == 0)

            list.add(
                NoteEvent(
                    id = id++,
                    lane = lane,
                    pitch = pitch,
                    beatOffset = currentBeat,
                    durationBeats = duration,
                    tileType = if (isBonus) TileType.BONUS else if (isHold) TileType.HOLD else TileType.SINGLE
                )
            )
            currentBeat += duration
        }
        return list
    }

    val songs: List<Song> by lazy {
        listOf(
            // 1. Für Elise - Beethoven (Iconic Masterpiece)
            Song(
                id = "fur_elise",
                title = "Für Elise",
                artist = "Ludwig van Beethoven",
                genre = SongGenre.CLASSICAL,
                difficulty = 2,
                bpm = 138,
                baseSpeed = 1.0f,
                durationSeconds = 62,
                unlockCostCoins = 0,
                isDefaultUnlocked = true,
                hasVocalTrack = false,
                gradientColors = listOf(Color(0xFF6A11CB), Color(0xFF2575FC)),
                notes = chart(
                    bpm = 138,
                    noteDefs = listOf(
                        Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f, Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f,
                        Pitch.E5 to 0.5f, Pitch.B4 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 0.5f,
                        Pitch.A4 to 1.5f, Pitch.C4 to 0.5f, Pitch.E4 to 0.5f, Pitch.A4 to 0.5f,
                        Pitch.B4 to 1.5f, Pitch.E4 to 0.5f, Pitch.Gs4 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.C5 to 1.5f, Pitch.E4 to 0.5f, Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f,
                        Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f, Pitch.E5 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.A4 to 1.5f, Pitch.C4 to 0.5f,
                        Pitch.E4 to 0.5f, Pitch.A4 to 0.5f, Pitch.B4 to 1.5f, Pitch.E4 to 0.5f,
                        Pitch.C5 to 0.5f, Pitch.B4 to 0.5f, Pitch.A4 to 2.0f,
                        // Second Section
                        Pitch.B4 to 0.5f, Pitch.C5 to 0.5f, Pitch.D5 to 0.5f, Pitch.E5 to 1.5f,
                        Pitch.G4 to 0.5f, Pitch.F5 to 0.5f, Pitch.E5 to 0.5f, Pitch.D5 to 1.5f,
                        Pitch.F4 to 0.5f, Pitch.E5 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 1.5f,
                        Pitch.E4 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.B4 to 2.0f,
                        Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f, Pitch.E5 to 0.5f, Pitch.Ds5 to 0.5f,
                        Pitch.E5 to 0.5f, Pitch.B4 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 0.5f,
                        Pitch.A4 to 2.0f
                    ),
                    lanePattern = listOf(0, 1, 2, 1, 3, 2, 0, 1, 3, 2, 1, 0, 2, 3, 1, 0, 3, 2)
                )
            ),

            // 2. Astronomia (Coffin Dance EDM)
            Song(
                id = "astronomia",
                title = "Astronomia (EDM Beats)",
                artist = "Vicetone & Tony Igy",
                genre = SongGenre.EDM,
                difficulty = 3,
                bpm = 126,
                baseSpeed = 1.15f,
                durationSeconds = 55,
                unlockCostCoins = 150,
                isDefaultUnlocked = true,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFFFF416C), Color(0xFFFF4B2B)),
                notes = chart(
                    bpm = 126,
                    noteDefs = listOf(
                        Pitch.G4 to 0.5f, Pitch.G4 to 0.5f, Pitch.G4 to 0.5f, Pitch.G4 to 0.5f,
                        Pitch.B4 to 0.5f, Pitch.B4 to 0.5f, Pitch.B4 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.D5 to 0.5f, Pitch.D5 to 0.5f, Pitch.D5 to 0.5f, Pitch.D5 to 0.5f,
                        Pitch.C5 to 0.5f, Pitch.C5 to 0.5f, Pitch.B4 to 0.5f, Pitch.A4 to 0.5f,
                        Pitch.G4 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.A4 to 1.0f, Pitch.A4 to 0.5f, Pitch.C5 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.A4 to 0.5f, Pitch.G4 to 1.5f, Pitch.G4 to 0.5f, Pitch.B4 to 0.5f,
                        Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.B4 to 0.5f, Pitch.A4 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 2, 1, 0, 3, 2, 1, 0, 2, 3, 1, 0, 2)
                )
            ),

            // 3. Canon in D - Pachelbel (Acoustic Harmony)
            Song(
                id = "canon_in_d",
                title = "Canon in D",
                artist = "Johann Pachelbel",
                genre = SongGenre.CLASSICAL,
                difficulty = 2,
                bpm = 108,
                baseSpeed = 0.95f,
                durationSeconds = 64,
                unlockCostCoins = 0,
                isDefaultUnlocked = true,
                hasVocalTrack = false,
                gradientColors = listOf(Color(0xFF11998E), Color(0xFF38EF7D)),
                notes = chart(
                    bpm = 108,
                    noteDefs = listOf(
                        Pitch.Fs5 to 1.0f, Pitch.E5 to 1.0f, Pitch.D5 to 1.0f, Pitch.Cs5 to 1.0f,
                        Pitch.B4 to 1.0f, Pitch.A4 to 1.0f, Pitch.B4 to 1.0f, Pitch.Cs5 to 1.0f,
                        Pitch.D5 to 0.5f, Pitch.Fs5 to 0.5f, Pitch.E5 to 0.5f, Pitch.G5 to 0.5f,
                        Pitch.Fs5 to 0.5f, Pitch.D5 to 0.5f, Pitch.Cs5 to 0.5f, Pitch.E5 to 0.5f,
                        Pitch.D5 to 0.5f, Pitch.B4 to 0.5f, Pitch.A4 to 0.5f, Pitch.Cs5 to 0.5f,
                        Pitch.B4 to 0.5f, Pitch.D5 to 0.5f, Pitch.Cs5 to 0.5f, Pitch.E5 to 1.5f
                    ),
                    lanePattern = listOf(0, 2, 1, 3, 0, 1, 2, 3, 1, 0, 2, 3, 0, 3, 1, 2)
                )
            ),

            // 4. Faded (Electronic Anthem)
            Song(
                id = "faded_beats",
                title = "Faded (Where Are You Now)",
                artist = "Alan Walker Style",
                genre = SongGenre.EDM,
                difficulty = 3,
                bpm = 120,
                baseSpeed = 1.1f,
                durationSeconds = 58,
                unlockCostCoins = 200,
                isDefaultUnlocked = true,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF00C9FF), Color(0xFF92FE9D)),
                notes = chart(
                    bpm = 120,
                    noteDefs = listOf(
                        Pitch.Ds5 to 0.5f, Pitch.Ds5 to 0.5f, Pitch.Ds5 to 0.5f, Pitch.Ds5 to 0.5f,
                        Pitch.Fs5 to 0.5f, Pitch.Fs5 to 0.5f, Pitch.Fs5 to 0.5f, Pitch.Fs5 to 0.5f,
                        Pitch.Cs5 to 0.5f, Pitch.Cs5 to 0.5f, Pitch.Cs5 to 0.5f, Pitch.Cs5 to 0.5f,
                        Pitch.B4 to 0.5f, Pitch.B4 to 0.5f, Pitch.As4 to 0.5f, Pitch.As4 to 0.5f,
                        Pitch.Ds5 to 1.0f, Pitch.Fs5 to 1.0f, Pitch.Cs5 to 1.0f, Pitch.B4 to 1.5f
                    ),
                    lanePattern = listOf(1, 2, 3, 0, 2, 1, 3, 0, 1, 3, 2, 0, 3, 1, 0, 2)
                )
            ),

            // 5. Gurenge (Anime Speed Rock)
            Song(
                id = "gurenge_anime",
                title = "Gurenge (Demon Slayer)",
                artist = "LiSA Style",
                genre = SongGenre.POP,
                difficulty = 4,
                bpm = 135,
                baseSpeed = 1.25f,
                durationSeconds = 60,
                unlockCostCoins = 250,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFFFF0844), Color(0xFFFFB199)),
                notes = chart(
                    bpm = 135,
                    noteDefs = listOf(
                        Pitch.G4 to 0.5f, Pitch.G4 to 0.5f, Pitch.C5 to 0.5f, Pitch.D5 to 0.5f,
                        Pitch.Ds5 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.D5 to 0.5f,
                        Pitch.Ds5 to 1.0f, Pitch.G5 to 1.0f, Pitch.F5 to 0.5f, Pitch.Ds5 to 0.5f,
                        Pitch.D5 to 0.5f, Pitch.C5 to 0.5f, Pitch.D5 to 0.5f, Pitch.C5 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 1, 0, 2, 3, 3, 2, 1, 0, 2, 1, 3, 0)
                )
            ),

            // 6. Bad Guy (Bass Pop & Drops)
            Song(
                id = "bad_guy_pop",
                title = "Bad Guy",
                artist = "Billie Eilish Style",
                genre = SongGenre.VIRAL,
                difficulty = 3,
                bpm = 135,
                baseSpeed = 1.15f,
                durationSeconds = 52,
                unlockCostCoins = 180,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)),
                notes = chart(
                    bpm = 135,
                    noteDefs = listOf(
                        Pitch.G4 to 0.5f, Pitch.G4 to 0.5f, Pitch.G4 to 0.25f, Pitch.G4 to 0.25f,
                        Pitch.As4 to 0.5f, Pitch.G4 to 0.5f, Pitch.F4 to 0.5f, Pitch.G4 to 1.0f,
                        Pitch.G4 to 0.5f, Pitch.G4 to 0.5f, Pitch.As4 to 0.5f, Pitch.C5 to 0.5f,
                        Pitch.D5 to 1.5f, Pitch.C5 to 0.5f, Pitch.As4 to 0.5f, Pitch.G4 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 0, 3, 1, 2, 3, 0, 2, 1, 3, 1, 0, 2, 3)
                )
            ),

            // 7. Moonlight Sonata 3rd Movement (Speed God)
            Song(
                id = "moonlight_3rd",
                title = "Moonlight Sonata (Presto)",
                artist = "Ludwig van Beethoven",
                genre = SongGenre.CHALLENGE,
                difficulty = 5,
                bpm = 175,
                baseSpeed = 1.4f,
                durationSeconds = 65,
                unlockCostDiamonds = 10,
                isDefaultUnlocked = false,
                gradientColors = listOf(Color(0xFF2C3E50), Color(0xFF000000)),
                notes = chart(
                    bpm = 175,
                    noteDefs = listOf(
                        Pitch.Cs4 to 0.25f, Pitch.E4 to 0.25f, Pitch.Gs4 to 0.25f, Pitch.Cs5 to 0.25f,
                        Pitch.E5 to 0.25f, Pitch.Gs5 to 0.25f, Pitch.Cs6 to 0.5f, Pitch.Gs5 to 0.25f,
                        Pitch.E5 to 0.25f, Pitch.Cs5 to 0.25f, Pitch.Gs4 to 0.25f, Pitch.E4 to 0.25f,
                        Pitch.Cs4 to 0.25f, Pitch.E4 to 0.25f, Pitch.Gs4 to 0.25f, Pitch.Cs5 to 0.25f,
                        Pitch.E5 to 0.25f, Pitch.Gs5 to 0.25f, Pitch.Cs6 to 0.5f,
                        Pitch.Ds5 to 0.25f, Pitch.Fs5 to 0.25f, Pitch.A5 to 0.25f, Pitch.Ds6 to 0.5f,
                        Pitch.E5 to 0.25f, Pitch.Gs5 to 0.25f, Pitch.B5 to 0.25f, Pitch.E6 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2, 1, 0, 3, 1, 2)
                )
            ),

            // 8. Flight of the Bumblebee (Speed Rush)
            Song(
                id = "bumblebee",
                title = "Flight of the Bumblebee",
                artist = "Nikolai Rimsky-Korsakov",
                genre = SongGenre.CHALLENGE,
                difficulty = 5,
                bpm = 180,
                baseSpeed = 1.45f,
                durationSeconds = 54,
                unlockCostDiamonds = 15,
                isDefaultUnlocked = false,
                gradientColors = listOf(Color(0xFFED213A), Color(0xFF93291E)),
                notes = chart(
                    bpm = 180,
                    noteDefs = listOf(
                        Pitch.A5 to 0.25f, Pitch.Gs5 to 0.25f, Pitch.G5 to 0.25f, Pitch.Fs5 to 0.25f,
                        Pitch.F5 to 0.25f, Pitch.E5 to 0.25f, Pitch.Ds5 to 0.25f, Pitch.D5 to 0.25f,
                        Pitch.Cs5 to 0.25f, Pitch.C5 to 0.25f, Pitch.B4 to 0.25f, Pitch.As4 to 0.25f,
                        Pitch.A4 to 0.25f, Pitch.As4 to 0.25f, Pitch.B4 to 0.25f, Pitch.C5 to 0.25f,
                        Pitch.Cs5 to 0.25f, Pitch.D5 to 0.25f, Pitch.Ds5 to 0.25f, Pitch.E5 to 0.25f,
                        Pitch.F5 to 0.25f, Pitch.Fs5 to 0.25f, Pitch.G5 to 0.25f, Pitch.Gs5 to 0.25f,
                        Pitch.A5 to 1.5f
                    ),
                    lanePattern = listOf(3, 2, 1, 0, 1, 2, 3, 2, 1, 0, 1, 2, 3, 0, 1, 2)
                )
            ),

            // 9. Solana Anthem (Breakpoint VIP) - Seeker Exclusive
            Song(
                id = "solana_breakpoint",
                title = "Solana Breakpoint Anthem",
                artist = "Solana Audio Lab",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 4,
                bpm = 150,
                baseSpeed = 1.3f,
                durationSeconds = 60,
                unlockCostCoins = 0,
                isDefaultUnlocked = true, // Free VIP track for Seeker
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF9945FF), Color(0xFF14F195)),
                notes = chart(
                    bpm = 150,
                    noteDefs = listOf(
                        Pitch.E4 to 0.5f, Pitch.G4 to 0.5f, Pitch.A4 to 0.5f, Pitch.B4 to 1.0f,
                        Pitch.D5 to 0.5f, Pitch.B4 to 0.5f, Pitch.A4 to 0.5f, Pitch.G4 to 1.5f,
                        Pitch.E5 to 0.5f, Pitch.D5 to 0.5f, Pitch.B4 to 0.5f, Pitch.D5 to 1.0f,
                        Pitch.E5 to 1.5f, Pitch.G5 to 0.5f, Pitch.E5 to 1.0f, Pitch.D5 to 0.5f,
                        Pitch.B4 to 0.5f, Pitch.A4 to 0.5f, Pitch.G4 to 0.5f, Pitch.E4 to 2.0f,
                        // Synth Drop
                        Pitch.E5 to 0.25f, Pitch.E5 to 0.25f, Pitch.G5 to 0.5f, Pitch.A5 to 0.5f,
                        Pitch.B5 to 0.25f, Pitch.A5 to 0.25f, Pitch.G5 to 0.5f, Pitch.E5 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 1, 2, 0, 3, 2, 1, 3, 0, 1, 2, 3, 0)
                )
            ),

            // 10. Seeker Genesis Rush (180 BPM Turbo)
            Song(
                id = "seeker_genesis_turbo",
                title = "Seeker Genesis Flow",
                artist = "Chapter Two Beats",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 5,
                bpm = 180,
                baseSpeed = 1.45f,
                durationSeconds = 58,
                unlockCostCoins = 0,
                isDefaultUnlocked = true,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF14F195), Color(0xFF00C2FF)),
                notes = chart(
                    bpm = 180,
                    noteDefs = listOf(
                        Pitch.A4 to 0.25f, Pitch.C5 to 0.25f, Pitch.E5 to 0.5f, Pitch.A5 to 0.5f,
                        Pitch.G5 to 0.25f, Pitch.E5 to 0.25f, Pitch.C5 to 0.5f, Pitch.D5 to 1.0f,
                        Pitch.F5 to 0.25f, Pitch.A5 to 0.25f, Pitch.C6 to 0.5f, Pitch.B5 to 0.5f,
                        Pitch.G5 to 0.25f, Pitch.E5 to 0.25f, Pitch.D5 to 0.5f, Pitch.C5 to 1.5f,
                        // High-speed cascade
                        Pitch.C5 to 0.25f, Pitch.D5 to 0.25f, Pitch.E5 to 0.25f, Pitch.G5 to 0.25f,
                        Pitch.A5 to 0.25f, Pitch.C6 to 0.25f, Pitch.D6 to 0.5f, Pitch.C6 to 1.5f
                    ),
                    lanePattern = listOf(0, 2, 1, 3, 0, 3, 1, 2, 3, 1, 0, 2, 1, 3, 2, 0)
                )
            ),

            // 11. Sub-Second Symphony (Proof of History)
            Song(
                id = "sub_second_symphony",
                title = "Sub-Second Symphony",
                artist = "TPS Virtuoso",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 4,
                bpm = 165,
                baseSpeed = 1.35f,
                durationSeconds = 62,
                unlockCostCoins = 200,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFFFF007F), Color(0xFF9945FF)),
                notes = chart(
                    bpm = 165,
                    noteDefs = listOf(
                        Pitch.Cs5 to 0.5f, Pitch.E5 to 0.5f, Pitch.Gs5 to 0.5f, Pitch.Cs6 to 1.0f,
                        Pitch.B5 to 0.5f, Pitch.Gs5 to 0.5f, Pitch.E5 to 0.5f, Pitch.Fs5 to 1.5f,
                        Pitch.A5 to 0.5f, Pitch.Gs5 to 0.5f, Pitch.E5 to 0.5f, Pitch.Ds5 to 1.0f,
                        Pitch.Cs5 to 2.0f
                    ),
                    lanePattern = listOf(1, 2, 3, 0, 2, 1, 3, 0, 3, 2, 1, 0)
                )
            ),

            // 12. Breakpoint Rush (144 BPM Cyber EDM)
            Song(
                id = "breakpoint_rush",
                title = "Breakpoint Rush",
                artist = "Solana Sound Labs",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 5,
                bpm = 144,
                baseSpeed = 1.40f,
                durationSeconds = 58,
                unlockCostCoins = 250,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF9945FF), Color(0xFF14F195)),
                notes = chart(
                    bpm = 144,
                    noteDefs = listOf(
                        Pitch.E5 to 0.25f, Pitch.G5 to 0.25f, Pitch.B5 to 0.5f, Pitch.E6 to 0.5f,
                        Pitch.D6 to 0.25f, Pitch.B5 to 0.25f, Pitch.A5 to 0.5f, Pitch.G5 to 1.0f,
                        Pitch.A5 to 0.25f, Pitch.C6 to 0.25f, Pitch.E6 to 0.5f, Pitch.G6 to 0.5f,
                        Pitch.Fs6 to 0.25f, Pitch.D6 to 0.25f, Pitch.B5 to 0.5f, Pitch.E6 to 1.5f,
                        Pitch.E5 to 0.25f, Pitch.E5 to 0.25f, Pitch.G5 to 0.25f, Pitch.A5 to 0.25f,
                        Pitch.B5 to 0.5f, Pitch.D6 to 0.5f, Pitch.E6 to 1.5f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 2, 1, 0, 3, 1, 2, 0, 3, 2, 1, 3, 0)
                )
            ),

            // 13. Solana Summer (128 BPM Tropical House)
            Song(
                id = "solana_summer",
                title = "Solana Summer",
                artist = "Sunlit Vibes",
                genre = SongGenre.POP,
                difficulty = 3,
                bpm = 128,
                baseSpeed = 1.10f,
                durationSeconds = 64,
                unlockCostCoins = 180,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFFFF9A8B), Color(0xFFFF6A88)),
                notes = chart(
                    bpm = 128,
                    noteDefs = listOf(
                        Pitch.C5 to 0.5f, Pitch.E5 to 0.5f, Pitch.G5 to 0.5f, Pitch.C6 to 1.0f,
                        Pitch.A5 to 0.5f, Pitch.F5 to 0.5f, Pitch.D5 to 0.5f, Pitch.G5 to 1.5f,
                        Pitch.E5 to 0.5f, Pitch.C5 to 0.5f, Pitch.A4 to 0.5f, Pitch.D5 to 1.0f,
                        Pitch.C5 to 2.0f
                    ),
                    lanePattern = listOf(0, 2, 1, 3, 1, 0, 2, 3, 0, 1, 3, 2)
                )
            ),

            // 14. Superteam Anthem (138 BPM Cyber Electro)
            Song(
                id = "superteam_anthem",
                title = "Superteam Anthem",
                artist = "MonkeDAO & Builders",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 4,
                bpm = 138,
                baseSpeed = 1.25f,
                durationSeconds = 60,
                unlockCostCoins = 220,
                isDefaultUnlocked = false,
                hasVocalTrack = true,
                gradientColors = listOf(Color(0xFF00FFA3), Color(0xFFDC1FFF)),
                notes = chart(
                    bpm = 138,
                    noteDefs = listOf(
                        Pitch.D5 to 0.25f, Pitch.F5 to 0.25f, Pitch.A5 to 0.5f, Pitch.D6 to 0.5f,
                        Pitch.C6 to 0.25f, Pitch.A5 to 0.25f, Pitch.F5 to 0.5f, Pitch.G5 to 1.0f,
                        Pitch.As5 to 0.5f, Pitch.A5 to 0.5f, Pitch.F5 to 0.5f, Pitch.D5 to 2.0f
                    ),
                    lanePattern = listOf(1, 3, 0, 2, 3, 1, 2, 0, 1, 2, 3, 0)
                )
            ),

            // 15. Seed Vault Cipher (152 BPM Dark Synth)
            Song(
                id = "seed_vault_cipher",
                title = "Seed Vault Cipher",
                artist = "Enclave 256",
                genre = SongGenre.SOLANA_VIP,
                difficulty = 5,
                bpm = 152,
                baseSpeed = 1.45f,
                durationSeconds = 56,
                unlockCostCoins = 300,
                isDefaultUnlocked = false,
                hasVocalTrack = false,
                gradientColors = listOf(Color(0xFF1F1C2C), Color(0xFF928DAB)),
                notes = chart(
                    bpm = 152,
                    noteDefs = listOf(
                        Pitch.Fs4 to 0.25f, Pitch.A4 to 0.25f, Pitch.Cs5 to 0.5f, Pitch.Fs5 to 0.5f,
                        Pitch.E5 to 0.25f, Pitch.Cs5 to 0.25f, Pitch.A4 to 0.5f, Pitch.B4 to 1.0f,
                        Pitch.D5 to 0.25f, Pitch.Fs5 to 0.25f, Pitch.A5 to 0.5f, Pitch.Cs6 to 1.5f,
                        Pitch.B5 to 0.5f, Pitch.A5 to 0.5f, Pitch.Fs5 to 2.0f
                    ),
                    lanePattern = listOf(0, 1, 2, 3, 3, 2, 1, 0, 1, 3, 0, 2, 3, 1, 0, 2)
                )
            )
        )
    }

    fun getSongById(id: String): Song? = songs.find { it.id == id }
}
