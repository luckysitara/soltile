package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.InstrumentType
import com.example.model.Pitch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * High-performance polyphonic sound synthesizer with Multi-Instrument Band Mode.
 * Synthesizes Grand Piano, EDM Synth, Music Box, 8-Bit Arcade, and Acoustic Guitar.
 */
class PianoAudioEngine {

    companion object {
        const val SAMPLE_RATE = 44100
        private const val MAX_POLYPHONY = 10
    }

    private val sampleCache = ConcurrentHashMap<Pair<Pitch, InstrumentType>, ShortArray>()
    private val activeTracks = ArrayDeque<AudioTrack>()
    private val scope = CoroutineScope(Dispatchers.Default + Job())

    var activeInstrument: InstrumentType = InstrumentType.GRAND_PIANO
    var isMuted: Boolean = false
    var soundEffectsMuted: Boolean = false
    var volume: Float = 1.0f

    init {
        // Pre-warm common piano notes asynchronously for instant zero-latency playback
        scope.launch {
            Pitch.values().forEach { pitch ->
                sampleCache[pitch to InstrumentType.GRAND_PIANO] = generateInstrumentSample(pitch.frequency, 1.4f, InstrumentType.GRAND_PIANO)
            }
        }
    }

    /**
     * Synthesize an instrument note waveform into 16-bit PCM data according to instrument type.
     */
    private fun generateInstrumentSample(frequency: Float, durationSeconds: Float, instrument: InstrumentType): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationSeconds).toInt()
        val buffer = ShortArray(totalSamples)
        val twoPi = 2.0 * PI

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE

            val sampleFloat: Float = when (instrument) {
                InstrumentType.GRAND_PIANO -> {
                    // Acoustic Piano: 6 overtones + hammer transient noise
                    val attack = if (t < 0.005f) (t / 0.005f) else 1.0f
                    val decayFund = exp(-t * 2.2).toFloat()
                    val decay2 = exp(-t * 3.5).toFloat()
                    val decay3 = exp(-t * 4.8).toFloat()
                    val decay4 = exp(-t * 6.5).toFloat()
                    val decay5 = exp(-t * 8.5).toFloat()
                    val decay6 = exp(-t * 11.0).toFloat()

                    val hammerNoise = if (t < 0.008f) {
                        ((Math.random() - 0.5) * 0.15 * (1.0 - t / 0.008)).toFloat()
                    } else 0f

                    val fund = sin(twoPi * frequency * t).toFloat() * 1.0f * decayFund
                    val harm2 = sin(twoPi * frequency * 2.0 * t).toFloat() * 0.55f * decay2
                    val harm3 = sin(twoPi * frequency * 3.0 * t).toFloat() * 0.30f * decay3
                    val harm4 = sin(twoPi * frequency * 4.0 * t).toFloat() * 0.18f * decay4
                    val harm5 = sin(twoPi * frequency * 5.0 * t).toFloat() * 0.09f * decay5
                    val harm6 = sin(twoPi * frequency * 6.0 * t).toFloat() * 0.04f * decay6

                    attack * (fund + harm2 + harm3 + harm4 + harm5 + harm6 + hammerNoise) * 0.45f
                }

                InstrumentType.ELECTRIC_SYNTH -> {
                    // EDM Synth: Resonant saw-tooth + sub-octave square wave
                    val attack = if (t < 0.008f) (t / 0.008f) else 1.0f
                    val decay = exp(-t * 3.2).toFloat()
                    // Approximated band-limited sawtooth
                    var saw = 0f
                    for (h in 1..8) {
                        saw += (sin(twoPi * frequency * h * t) / h).toFloat()
                    }
                    val sub = (if (sin(twoPi * (frequency * 0.5f) * t) > 0) 0.3f else -0.3f)
                    attack * (saw * 0.5f + sub * 0.25f) * decay * 0.55f
                }

                InstrumentType.MUSIC_BOX -> {
                    // Music Box / Celesta: Pure bell sine tones + high ringing 3rd/5th harmonics
                    val attack = if (t < 0.002f) (t / 0.002f) else 1.0f
                    val decayFund = exp(-t * 2.8).toFloat()
                    val decayBell = exp(-t * 4.2).toFloat()
                    val fund = sin(twoPi * frequency * t).toFloat() * 0.8f * decayFund
                    val bell2 = sin(twoPi * frequency * 3.01 * t).toFloat() * 0.4f * decayBell
                    val bell3 = sin(twoPi * frequency * 5.04 * t).toFloat() * 0.2f * decayBell
                    attack * (fund + bell2 + bell3) * 0.5f
                }

                InstrumentType.CHIPTUNE_8BIT -> {
                    // 8-Bit Arcade: 50% pulse wave with 6Hz pitch vibrato
                    val vibrato = sin(twoPi * 6.0 * t).toFloat() * 3.5f
                    val currentFreq = frequency + vibrato
                    val phase = (t * currentFreq) % 1.0f
                    val pulse = if (phase < 0.35f) 0.5f else -0.5f
                    val decay = exp(-t * 2.5).toFloat()
                    pulse * decay * 0.4f
                }

                InstrumentType.ACOUSTIC_GUITAR -> {
                    // Acoustic Guitar: Crisp pluck attack + warm body resonance
                    val attack = if (t < 0.004f) (t / 0.004f) else 1.0f
                    val decayFund = exp(-t * 3.0).toFloat()
                    val decayHarms = exp(-t * 5.5).toFloat()
                    val pluck = sin(twoPi * frequency * t).toFloat() * 0.7f * decayFund +
                            sin(twoPi * frequency * 2.0 * t).toFloat() * 0.35f * decayHarms +
                            sin(twoPi * frequency * 3.0 * t).toFloat() * 0.20f * decayHarms
                    attack * pluck * 0.5f
                }
            }

            val clamped = sampleFloat.coerceIn(-1.0f, 1.0f)
            buffer[i] = (clamped * 32767).toInt().toShort()
        }
        return buffer
    }

    /**
     * Play a single note with the current active instrument sound pack.
     */
    fun playNote(pitch: Pitch, instrument: InstrumentType = activeInstrument) {
        if (isMuted) return
        scope.launch {
            val samples = sampleCache.getOrPut(pitch to instrument) {
                generateInstrumentSample(pitch.frequency, 1.4f, instrument)
            }
            playPcmBuffer(samples, volume)
        }
    }

    /**
     * Play a chord (two or more simultaneous notes).
     */
    fun playChord(vararg pitches: Pitch) {
        if (isMuted) return
        pitches.forEach { pitch ->
            playNote(pitch)
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, vol: Float) {
        try {
            val minBufSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val trackSize = maxOf(minBufSize, buffer.size * 2)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(trackSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.setVolume(vol.coerceIn(0f, 1f))
            track.write(buffer, 0, buffer.size)
            track.play()

            synchronized(activeTracks) {
                if (activeTracks.size >= MAX_POLYPHONY) {
                    val oldTrack = activeTracks.removeFirstOrNull()
                    try {
                        oldTrack?.stop()
                        oldTrack?.release()
                    } catch (_: Exception) {}
                }
                activeTracks.addLast(track)
            }

            scope.launch {
                val durationMs = (buffer.size.toFloat() / SAMPLE_RATE * 1000).toLong()
                delay(durationMs + 50)
                synchronized(activeTracks) {
                    activeTracks.remove(track)
                }
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {
            // AudioTrack allocation fallback
        }
    }

    // --- SOUND EFFECTS ---

    /**
     * Miss sound effect: low dissonant metallic thud.
     */
    fun playMissSfx() {
        if (soundEffectsMuted) return
        scope.launch {
            val totalSamples = (SAMPLE_RATE * 0.35f).toInt()
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / SAMPLE_RATE
                val decay = exp(-t * 8.0).toFloat()
                val noise = ((Math.random() - 0.5) * 0.3).toFloat()
                val wave = (sin(2.0 * PI * 110.0 * t).toFloat() * 0.5f +
                        sin(2.0 * PI * 155.0 * t).toFloat() * 0.4f + noise) * decay
                buffer[i] = (wave.coerceIn(-1f, 1f) * 28000).toInt().toShort()
            }
            playPcmBuffer(buffer, volume * 0.9f)
        }
    }

    /**
     * Perfect combo chime sparkle.
     */
    fun playPerfectChime() {
        if (soundEffectsMuted) return
        scope.launch {
            val totalSamples = (SAMPLE_RATE * 0.25f).toInt()
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / SAMPLE_RATE
                val decay = exp(-t * 12.0).toFloat()
                val wave = (sin(2.0 * PI * 1760.0 * t).toFloat() * 0.5f +
                        sin(2.0 * PI * 2637.0 * t).toFloat() * 0.4f) * decay
                buffer[i] = (wave.coerceIn(-1f, 1f) * 20000).toInt().toShort()
            }
            playPcmBuffer(buffer, volume * 0.6f)
        }
    }

    /**
     * Coin pickup ding sound.
     */
    fun playCoinSfx() {
        if (soundEffectsMuted) return
        scope.launch {
            val totalSamples = (SAMPLE_RATE * 0.20f).toInt()
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / SAMPLE_RATE
                val freq = if (t < 0.08f) 987.77f else 1318.51f
                val decay = exp(-t * 10.0).toFloat()
                val wave = sin(2.0 * PI * freq * t).toFloat() * decay
                buffer[i] = (wave.coerceIn(-1f, 1f) * 24000).toInt().toShort()
            }
            playPcmBuffer(buffer, volume * 0.8f)
        }
    }

    /**
     * Heartbeat pulse SFX for the Revive countdown.
     */
    fun playHeartbeatSfx() {
        if (soundEffectsMuted) return
        scope.launch {
            val totalSamples = (SAMPLE_RATE * 0.15f).toInt()
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / SAMPLE_RATE
                val decay = exp(-t * 22.0).toFloat()
                val wave = sin(2.0 * PI * 75.0 * t).toFloat() * decay
                buffer[i] = (wave.coerceIn(-1f, 1f) * 30000).toInt().toShort()
            }
            playPcmBuffer(buffer, volume * 0.85f)
        }
    }

    /**
     * Revive powerup shield chime.
     */
    fun playReviveFanfare() {
        if (soundEffectsMuted) return
        scope.launch {
            val notes = listOf(Pitch.G4, Pitch.C5, Pitch.E5, Pitch.G5, Pitch.C6)
            for (note in notes) {
                playNote(note)
                delay(70)
            }
        }
    }

    /**
     * Battle taunt sound effect.
     */
    fun playTauntSfx() {
        if (soundEffectsMuted) return
        scope.launch {
            val totalSamples = (SAMPLE_RATE * 0.18f).toInt()
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / SAMPLE_RATE
                val freq = 440.0f + (t * 2200f)
                val decay = exp(-t * 9.0).toFloat()
                val wave = sin(2.0 * PI * freq * t).toFloat() * decay
                buffer[i] = (wave.coerceIn(-1f, 1f) * 22000).toInt().toShort()
            }
            playPcmBuffer(buffer, volume * 0.7f)
        }
    }

    /**
     * Level complete victory fanfare.
     */
    fun playVictoryFanfare() {
        if (soundEffectsMuted) return
        scope.launch {
            val notes = listOf(Pitch.C5, Pitch.E5, Pitch.G5, Pitch.C6)
            for (note in notes) {
                playNote(note)
                delay(120)
            }
        }
    }

    /**
     * Battle 1v1 Victory fanfare.
     */
    fun playBattleVictoryFanfare() {
        if (soundEffectsMuted) return
        scope.launch {
            val notes = listOf(Pitch.E5, Pitch.G5, Pitch.B5, Pitch.E6)
            for (note in notes) {
                playNote(note)
                delay(100)
            }
        }
    }

    /**
     * Preview snippet for an instrument sound pack.
     */
    fun playInstrumentPreview(instrument: InstrumentType) {
        scope.launch {
            val arpeggio = listOf(Pitch.C4, Pitch.E4, Pitch.G4, Pitch.C5)
            for (pitch in arpeggio) {
                playNote(pitch, instrument)
                delay(160)
            }
        }
    }

    /**
     * Preview snippet for a song.
     */
    private var previewJob: Job? = null

    fun playPreview(notes: List<Pitch>, bpm: Int, instrument: InstrumentType = activeInstrument) {
        stopPreview()
        if (isMuted) return
        previewJob = scope.launch {
            val beatIntervalMs = (60_000f / bpm).toLong()
            for (pitch in notes.take(12)) {
                playNote(pitch, instrument)
                delay(beatIntervalMs / 2)
            }
        }
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
    }

    fun release() {
        stopPreview()
        synchronized(activeTracks) {
            activeTracks.forEach {
                try {
                    it.stop()
                    it.release()
                } catch (_: Exception) {}
            }
            activeTracks.clear()
        }
    }
}
