package com.example.model

import kotlin.math.pow

/**
 * Music pitch representation with MIDI note number and frequency calculations.
 */
enum class Pitch(val midiNote: Int, val displayName: String) {
    // Octave 3
    C3(48, "C3"), D3(50, "D3"), E3(52, "E3"), F3(53, "F3"), G3(55, "G3"), A3(57, "A3"), B3(59, "B3"),
    
    // Octave 4 (Middle C)
    C4(60, "C4"), Cs4(61, "C#4"), D4(62, "D4"), Ds4(63, "D#4"), E4(64, "E4"), 
    F4(65, "F4"), Fs4(66, "F#4"), G4(67, "G4"), Gs4(68, "G#4"), A4(69, "A4"), As4(70, "A#4"), B4(71, "B4"),
    
    // Octave 5
    C5(72, "C5"), Cs5(73, "C#5"), D5(74, "D5"), Ds5(75, "D#5"), E5(76, "E5"), 
    F5(77, "F5"), Fs5(78, "F#5"), G5(79, "G5"), Gs5(80, "G#5"), A5(81, "A5"), As5(82, "A#5"), B5(83, "B5"),
    
    // Octave 6
    C6(84, "C6"), Cs6(85, "C#6"), D6(86, "D6"), Ds6(87, "D#6"), E6(88, "E6"), 
    F6(89, "F6"), Fs6(90, "F#6"), G6(91, "G6"), A6(93, "A6"), B6(95, "B6"),
    
    // Octave 7
    C7(96, "C7");

    val frequency: Float
        get() = 440.0f * (2.0.pow((midiNote - 69) / 12.0)).toFloat()
}

/**
 * Type of falling tile.
 */
enum class TileType {
    SINGLE,   // Standard tap tile
    HOLD,     // Long press & hold tile with tail
    DOUBLE,   // Simultaneous tap with another lane
    BONUS     // Special golden star tile giving bonus points
}

/**
 * Representation of a note event in a song chart.
 */
data class NoteEvent(
    val id: Int,
    val lane: Int,            // 0, 1, 2, or 3
    val pitch: Pitch,         // Piano note to play
    val chordPitch: Pitch? = null, // Optional chord harmony note
    val beatOffset: Float,    // Beat position in song (e.g. 0.0, 0.5, 1.0...)
    val durationBeats: Float = 0.5f, // Duration in beats (> 0.75f turns into a HOLD tile)
    val tileType: TileType = if (durationBeats >= 1.0f) TileType.HOLD else TileType.SINGLE
)
