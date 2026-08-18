package com.example.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.Color
import com.example.data.db.CustomSongEntity
import com.example.model.NoteEvent
import com.example.model.Pitch
import com.example.model.Song
import com.example.model.SongGenre
import com.example.model.TileType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

object AudioBeatAnalyzer {

    private val PENTATONIC_SCALE = listOf(
        Pitch.C4, Pitch.D4, Pitch.E4, Pitch.G4, Pitch.A4,
        Pitch.C5, Pitch.D5, Pitch.E5, Pitch.G5, Pitch.A5,
        Pitch.C6, Pitch.D6, Pitch.E6
    )

    private val LANE_PATTERNS = listOf(
        listOf(0, 1, 2, 3, 2, 1, 0, 2, 1, 3, 0, 2),
        listOf(1, 2, 3, 0, 3, 2, 1, 0, 2, 1, 3, 0),
        listOf(0, 2, 1, 3, 1, 0, 2, 3, 0, 1, 3, 2),
        listOf(3, 2, 1, 0, 1, 2, 3, 1, 0, 2, 3, 1)
    )

    private val VIBRANT_GRADIENTS = listOf(
        listOf(Color(0xFF9945FF), Color(0xFF14F195)), // Solana Cyberpunk
        listOf(Color(0xFFFF007F), Color(0xFF7928CA)), // Neon Pink / Purple
        listOf(Color(0xFF00E5FF), Color(0xFF0070F3)), // Electric Cyan
        listOf(Color(0xFFFF8008), Color(0xFFFFC837)), // Solar Flare
        listOf(Color(0xFF11998E), Color(0xFF38EF7D))  // Emerald Matrix
    )

    /**
     * Extracts audio metadata and generates a playable rhythm chart for the selected audio file.
     */
    suspend fun analyzeAndGenerateChart(
        context: Context,
        audioUri: Uri,
        customDifficulty: Int = 3
    ): Result<CustomSongEntity> = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, audioUri)

            val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val rawArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull() ?: 180000L
            val durationSeconds = (durationMs / 1000).toInt().coerceIn(30, 360)

            // Resolve file name fallback if title metadata is missing
            val resolvedTitle = if (!rawTitle.isNullOrBlank()) {
                rawTitle
            } else {
                getFileName(context, audioUri)?.substringBeforeLast(".") ?: "Custom Track"
            }

            val resolvedArtist = if (!rawArtist.isNullOrBlank()) {
                rawArtist
            } else {
                "Seeker Beatmaker"
            }

            // Estimate BPM based on title / duration hash or default groovy tempo
            val hash = abs((resolvedTitle + resolvedArtist).hashCode())
            val bpmChoices = when (customDifficulty) {
                1 -> listOf(108, 115, 120)
                2 -> listOf(120, 126, 128)
                3 -> listOf(128, 134, 140)
                4 -> listOf(144, 150, 160)
                else -> listOf(160, 172, 180)
            }
            val bpm = bpmChoices[hash % bpmChoices.size]

            // Generate Note Events
            val notes = generateNotesForDuration(durationSeconds, bpm, customDifficulty, hash)
            val serializedNotes = serializeNotes(notes)

            val gradientIndex = hash % VIBRANT_GRADIENTS.size
            val gradientHex = when (gradientIndex) {
                0 -> "#9945FF,#14F195"
                1 -> "#FF007F,#7928CA"
                2 -> "#00E5FF,#0070F3"
                3 -> "#FF8008,#FFC837"
                else -> "#11998E,#38EF7D"
            }

            val customSong = CustomSongEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                title = resolvedTitle,
                artist = resolvedArtist,
                durationSeconds = durationSeconds,
                bpm = bpm,
                difficulty = customDifficulty,
                audioUriString = audioUri.toString(),
                chartNotesData = serializedNotes,
                gradientColorHexes = gradientHex,
                importedAt = System.currentTimeMillis()
            )

            Result.success(customSong)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun generateNotesForDuration(
        durationSeconds: Int,
        bpm: Int,
        difficulty: Int,
        seed: Int
    ): List<NoteEvent> {
        val notes = mutableListOf<NoteEvent>()
        val totalBeats = (durationSeconds / 60.0f) * bpm
        val lanePattern = LANE_PATTERNS[seed % LANE_PATTERNS.size]
        val rng = Random(seed)

        var currentBeat = 0.0f
        var noteId = 1
        var laneIndex = 0

        val stepChoices = when (difficulty) {
            1 -> listOf(1.0f, 1.0f, 0.5f)
            2 -> listOf(0.5f, 0.5f, 1.0f, 0.5f)
            3 -> listOf(0.5f, 0.5f, 0.25f, 0.5f, 1.0f)
            4 -> listOf(0.25f, 0.5f, 0.25f, 0.5f, 0.25f)
            else -> listOf(0.25f, 0.25f, 0.5f, 0.25f)
        }

        while (currentBeat < totalBeats) {
            val step = stepChoices[rng.nextInt(stepChoices.size)]
            val lane = lanePattern[laneIndex % lanePattern.size]
            laneIndex++

            val isHold = (noteId % 12 == 0) && (currentBeat + 2.0f < totalBeats)
            val duration = if (isHold) (1.5f + rng.nextFloat() * 0.8f) else step
            val isBonus = (noteId % 18 == 0)

            val pitch = PENTATONIC_SCALE[rng.nextInt(PENTATONIC_SCALE.size)]

            notes.add(
                NoteEvent(
                    id = noteId++,
                    lane = lane,
                    pitch = pitch,
                    beatOffset = currentBeat,
                    durationBeats = duration,
                    tileType = when {
                        isBonus -> TileType.BONUS
                        isHold -> TileType.HOLD
                        else -> TileType.SINGLE
                    }
                )
            )

            currentBeat += step
        }

        return notes
    }

    fun serializeNotes(notes: List<NoteEvent>): String {
        return notes.joinToString(";") { note ->
            "${note.id},${note.lane},${note.pitch.name},${note.beatOffset},${note.durationBeats},${note.tileType.name}"
        }
    }

    fun deserializeNotes(data: String): List<NoteEvent> {
        if (data.isBlank()) return emptyList()
        return data.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size >= 6) {
                try {
                    val id = parts[0].toInt()
                    val lane = parts[1].toInt()
                    val pitch = Pitch.valueOf(parts[2])
                    val beatOffset = parts[3].toFloat()
                    val duration = parts[4].toFloat()
                    val tileType = TileType.valueOf(parts[5])
                    NoteEvent(
                        id = id,
                        lane = lane,
                        pitch = pitch,
                        beatOffset = beatOffset,
                        durationBeats = duration,
                        tileType = tileType
                    )
                } catch (_: Exception) {
                    null
                }
            } else null
        }
    }

    fun toSong(entity: CustomSongEntity): Song {
        val colors = entity.gradientColorHexes.split(",").map { hex ->
            try {
                Color(android.graphics.Color.parseColor(hex.trim()))
            } catch (_: Exception) {
                Color(0xFF14F195)
            }
        }
        val notes = deserializeNotes(entity.chartNotesData)
        return Song(
            id = entity.id,
            title = entity.title,
            artist = entity.artist,
            genre = SongGenre.CUSTOM,
            difficulty = entity.difficulty,
            bpm = entity.bpm,
            baseSpeed = 1.15f + (entity.difficulty * 0.06f),
            durationSeconds = entity.durationSeconds,
            unlockCostCoins = 0,
            unlockCostDiamonds = 0,
            isDefaultUnlocked = true,
            gradientColors = if (colors.size >= 2) colors else listOf(Color(0xFF9945FF), Color(0xFF14F195)),
            notes = notes,
            audioUrl = entity.audioUriString,
            hasVocalTrack = true,
            backingVolume = 0.9f
        )
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        result = it.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != null && cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }
}
