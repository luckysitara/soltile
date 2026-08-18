package com.example

import com.example.solana.SeekerWalletManager
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAddressAbbreviation() {
        val address = "7nxr2N8n3P8C3P9vK8hG4K2q8vL7m1Q4W8yZ3V6"
        val abbreviated = SeekerWalletManager.abbreviateAddress(address)
        assertEquals("7nxr...3V6", abbreviated)
    }

    @Test
    fun testHandleFormatting() {
        val handle = "precious"
        val formatted = if (handle.endsWith(".skr")) handle else "$handle.skr"
        assertEquals("precious.skr", formatted)
    }

    @Test
    fun testResolveSkrUsername() {
        val address = "7nxr2N8n3P8C3P9vK8hG4K2q8vL7m1Q4W8yZ3V6"
        
        // When accountLabel from Seed Vault is "bughacker.skr"
        val fromLabel1 = SeekerWalletManager.resolveSkrUsername(address, accountLabel = "bughacker.skr")
        assertEquals("bughacker.skr", fromLabel1)

        // When accountLabel from Seed Vault is "bughacker"
        val fromLabel2 = SeekerWalletManager.resolveSkrUsername(address, accountLabel = "bughacker")
        assertEquals("bughacker.skr", fromLabel2)

        // When custom handle is provided
        val fromCustom = SeekerWalletManager.resolveSkrUsername(address, accountLabel = "bughacker", preferredHandle = "maestro")
        assertEquals("maestro.skr", fromCustom)
    }

    @Test
    fun testCustomBeatMapSerialization() {
        val notes = listOf(
            com.example.model.NoteEvent(
                id = 1,
                lane = 0,
                pitch = com.example.model.Pitch.C4,
                beatOffset = 0.0f,
                durationBeats = 0.5f,
                tileType = com.example.model.TileType.SINGLE
            ),
            com.example.model.NoteEvent(
                id = 2,
                lane = 2,
                pitch = com.example.model.Pitch.G4,
                beatOffset = 0.5f,
                durationBeats = 1.5f,
                tileType = com.example.model.TileType.HOLD
            )
        )
        val serialized = com.example.audio.AudioBeatAnalyzer.serializeNotes(notes)
        val deserialized = com.example.audio.AudioBeatAnalyzer.deserializeNotes(serialized)
        assertEquals(2, deserialized.size)
        assertEquals(com.example.model.Pitch.C4, deserialized[0].pitch)
        assertEquals(com.example.model.TileType.HOLD, deserialized[1].tileType)
    }
}
