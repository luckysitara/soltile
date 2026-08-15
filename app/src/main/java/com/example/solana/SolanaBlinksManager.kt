package com.example.solana

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object SolanaBlinksManager {

    /**
     * Generates a Solana Action / Blink URL for sharing rhythm game challenges on X/Discord/Telegram.
     */
    fun createChallengeBlinkUrl(
        songId: String,
        songTitle: String,
        score: Int,
        playerHandle: String,
        wagerSol: Double = 0.05
    ): String {
        val encodedTitle = Uri.encode(songTitle)
        val encodedHandle = Uri.encode(playerHandle)
        val actionEndpoint = "https://seekerbeats.app/api/actions/challenge?song=$songId&title=$encodedTitle&score=$score&player=$encodedHandle&wager=$wagerSol"
        val encodedAction = Uri.encode(actionEndpoint)
        return "https://dial.to/?action=solana-action:$encodedAction"
    }

    /**
     * Triggers native Android share sheet with formatted Solana Blink challenge text.
     */
    fun shareBlinkChallenge(
        context: Context,
        songTitle: String,
        score: Int,
        playerHandle: String
    ) {
        val blinkUrl = createChallengeBlinkUrl(
            songId = songTitle.lowercase().replace(" ", "_"),
            songTitle = songTitle,
            score = score,
            playerHandle = playerHandle
        )

        val shareText = """
            🎵 I just scored $score on "$songTitle" in Seeker Beats!
            ⚡ Challenge my score or micro-wager 0.05 ${'$'}SOL directly via this Solana Blink:
            $blinkUrl
            
            #SeekerBeats #SolanaSeeker #SolanaBlinks
        """.trimIndent()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Solana Blink Challenge")
        context.startActivity(shareIntent)
    }
}
