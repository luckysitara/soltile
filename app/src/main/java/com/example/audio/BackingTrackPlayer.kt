package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.model.Pitch
import com.example.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dual-Track Backing Player for Seeker Beats.
 * Plays studio backing tracks/vocals via Android MediaPlayer (or procedural chord accompaniment fallback)
 * synchronized with live falling tiles.
 */
class BackingTrackPlayer(private val context: Context) {

    companion object {
        private const val TAG = "BackingTrackPlayer"
        private const val SAMPLE_RATE = 44100
    }

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private var proceduralBackingJob: Job? = null
    private var proceduralAudioTrack: AudioTrack? = null

    private val isPlayingState = AtomicBoolean(false)
    private var isPrepared = false
    private var currentSpeed: Float = 1.0f

    var volume: Float = 0.85f
        set(value) {
            field = value.coerceIn(0f, 1f)
            try {
                mediaPlayer?.setVolume(field, field)
                proceduralAudioTrack?.setVolume(field)
            } catch (e: Exception) {
                Log.w(TAG, "Error adjusting volume: ${e.message}")
            }
        }

    var isMuted: Boolean = false
        set(value) {
            field = value
            val effectiveVol = if (value) 0f else volume
            try {
                mediaPlayer?.setVolume(effectiveVol, effectiveVol)
                proceduralAudioTrack?.setVolume(effectiveVol)
            } catch (e: Exception) {
                Log.w(TAG, "Error setting mute state: ${e.message}")
            }
        }

    /**
     * Prepares and loads the backing track for the given song.
     * Supports remote streaming URLs or falls back to procedural ambient chord backing.
     */
    fun loadSong(song: Song, onPrepared: () -> Unit = {}) {
        stop()

        if (!song.audioUrl.isNullOrBlank()) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .build()
                    )
                    setDataSource(context, Uri.parse(song.audioUrl))
                    val effVol = if (isMuted) 0f else (volume * song.backingVolume)
                    setVolume(effVol, effVol)
                    setOnPreparedListener {
                        isPrepared = true
                        onPrepared()
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.w(TAG, "MediaPlayer streaming error ($what, $extra), falling back to procedural backing")
                        isPrepared = false
                        startProceduralBacking(song)
                        true
                    }
                    setOnCompletionListener {
                        isPlayingState.set(false)
                    }
                    prepareAsync()
                }
                return
            } catch (e: Exception) {
                Log.w(TAG, "Failed to initialize MediaPlayer for ${song.title}: ${e.message}")
            }
        }

        // Procedural Accompaniment Engine fallback
        startProceduralBacking(song)
        onPrepared()
    }

    /**
     * Start playing the backing track in sync with the first tile hit.
     */
    fun play() {
        if (isPlayingState.get()) return
        isPlayingState.set(true)

        try {
            if (isPrepared && mediaPlayer != null) {
                mediaPlayer?.start()
                applySpeed(currentSpeed)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error starting MediaPlayer: ${e.message}")
        }
    }

    /**
     * Pauses the backing track when the game is paused or during a miss.
     */
    fun pause() {
        isPlayingState.set(false)
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error pausing MediaPlayer: ${e.message}")
        }
    }

    /**
     * Resumes the backing track when the game resumes.
     */
    fun resume() {
        if (isPlayingState.get()) return
        isPlayingState.set(true)
        try {
            if (isPrepared && mediaPlayer != null) {
                mediaPlayer?.start()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error resuming MediaPlayer: ${e.message}")
        }
    }

    /**
     * Seeks to a specific millisecond position (e.g. after using a revive).
     */
    fun seekTo(positionMs: Int) {
        try {
            mediaPlayer?.seekTo(positionMs)
        } catch (e: Exception) {
            Log.w(TAG, "Error seeking MediaPlayer: ${e.message}")
        }
    }

    /**
     * Adjusts playback speed in real-time (for Endless Mode tempo accelerations).
     */
    fun setPlaybackSpeed(speed: Float) {
        currentSpeed = speed
        applySpeed(speed)
    }

    private fun applySpeed(speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                if (mediaPlayer != null && isPrepared) {
                    val params = mediaPlayer?.playbackParams ?: PlaybackParams()
                    params.speed = speed.coerceIn(0.5f, 2.5f)
                    mediaPlayer?.playbackParams = params
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error setting playback speed: ${e.message}")
            }
        }
    }

    /**
     * Procedural accompaniment generator for songs without external audio files.
     * Generates ambient harmonic chords, bass pads, and rhythm pulses in the background.
     */
    private fun startProceduralBacking(song: Song) {
        proceduralBackingJob?.cancel()

        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            proceduralAudioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufferSize * 4)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val effVol = if (isMuted) 0f else (volume * song.backingVolume * 0.45f)
            proceduralAudioTrack?.setVolume(effVol)
            proceduralAudioTrack?.play()
        } catch (e: Exception) {
            Log.w(TAG, "Could not initialize procedural AudioTrack: ${e.message}")
            return
        }

        proceduralBackingJob = scope.launch {
            val chordProgressions = generateChordsForSong(song)
            var chordIndex = 0
            val beatDurationMs = (60_000f / song.bpm).toLong()

            while (isActive) {
                if (!isPlayingState.get()) {
                    delay(30)
                    continue
                }

                val currentChord = chordProgressions[chordIndex % chordProgressions.size]
                chordIndex++

                val pcmBuffer = generateHarmonicPadBuffer(currentChord, beatDurationMs * 2 / 1000f)
                proceduralAudioTrack?.write(pcmBuffer, 0, pcmBuffer.size)

                delay((beatDurationMs * 2).coerceAtLeast(100))
            }
        }
    }

    private fun generateChordsForSong(song: Song): List<List<Float>> {
        return when (song.id) {
            "fur_elise" -> listOf(
                listOf(220.00f, 261.63f, 329.63f), // Am
                listOf(164.81f, 246.94f, 329.63f), // E
                listOf(220.00f, 261.63f, 329.63f), // Am
                listOf(174.61f, 220.00f, 261.63f)  // F
            )
            "canon_in_d" -> listOf(
                listOf(146.83f, 220.00f, 293.66f), // D
                listOf(196.00f, 246.94f, 293.66f), // G
                listOf(220.00f, 277.18f, 329.63f), // A
                listOf(164.81f, 246.94f, 329.63f), // Bm
                listOf(174.61f, 220.00f, 261.63f), // F#m
                listOf(196.00f, 246.94f, 293.66f), // G
                listOf(146.83f, 220.00f, 293.66f), // D
                listOf(220.00f, 277.18f, 329.63f)  // A
            )
            "astronomia" -> listOf(
                listOf(196.00f, 233.08f, 293.66f), // Gm
                listOf(174.61f, 220.00f, 261.63f), // F
                listOf(130.81f, 164.81f, 196.00f), // C
                listOf(233.08f, 293.66f, 349.23f)  // Bb
            )
            else -> listOf(
                listOf(130.81f, 164.81f, 196.00f), // C
                listOf(196.00f, 246.94f, 293.66f), // G
                listOf(220.00f, 261.63f, 329.63f), // Am
                listOf(174.61f, 220.00f, 261.63f)  // F
            )
        }
    }

    private fun generateHarmonicPadBuffer(chordFreqs: List<Float>, durationSec: Float): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(100)
        val buffer = ShortArray(totalSamples)
        val twoPi = 2.0 * PI

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            // Subtle warm attack and gentle fade envelope
            val env = (sin(PI * (i.toFloat() / totalSamples))).toFloat().coerceIn(0f, 1f)

            var chordWave = 0.0f
            for (freq in chordFreqs) {
                val base = sin(twoPi * freq * t).toFloat()
                val overtone = sin(twoPi * (freq * 2) * t).toFloat() * 0.25f
                chordWave += (base + overtone)
            }
            chordWave /= chordFreqs.size.toFloat()

            // Add low-frequency rhythmic bass pulse
            val bassPulse = sin(twoPi * (chordFreqs.first() * 0.5f) * t).toFloat() * 0.35f
            val total = (chordWave * 0.7f + bassPulse) * env * 0.4f

            val clamped = total.coerceIn(-1.0f, 1.0f)
            buffer[i] = (clamped * 32767).toInt().toShort()
        }
        return buffer
    }

    /**
     * Stops the backing track and cleans up running background jobs.
     */
    fun stop() {
        isPlayingState.set(false)
        isPrepared = false
        proceduralBackingJob?.cancel()
        proceduralBackingJob = null

        try {
            proceduralAudioTrack?.stop()
            proceduralAudioTrack?.release()
            proceduralAudioTrack = null
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping procedural track: ${e.message}")
        }

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping MediaPlayer: ${e.message}")
        }
    }

    /**
     * Completely release all audio resources upon ViewModel / Activity destruction.
     */
    fun release() {
        stop()
    }
}
