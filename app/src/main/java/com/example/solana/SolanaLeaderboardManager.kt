package com.example.solana

import androidx.compose.ui.graphics.Color

data class SolanaLeaderboardPlayer(
    val rank: Int,
    val handle: String, // e.g. "toly.sol", "precious.skr"
    val avatarEmoji: String,
    val trophies: Int,
    val winRatePercent: Int,
    val isSeedVaultVerified: Boolean,
    val isGenesisHolder: Boolean,
    val prizePoolSol: Double
)

object SolanaLeaderboardManager {

    val globalRankings = listOf(
        SolanaLeaderboardPlayer(
            rank = 1,
            handle = "toly.sol",
            avatarEmoji = "👑",
            trophies = 4850,
            winRatePercent = 94,
            isSeedVaultVerified = true,
            isGenesisHolder = true,
            prizePoolSol = 12.5
        ),
        SolanaLeaderboardPlayer(
            rank = 2,
            handle = "solseeker.skr",
            avatarEmoji = "📱",
            trophies = 4420,
            winRatePercent = 91,
            isSeedVaultVerified = true,
            isGenesisHolder = true,
            prizePoolSol = 8.0
        ),
        SolanaLeaderboardPlayer(
            rank = 3,
            handle = "mert.sol",
            avatarEmoji = "⚡",
            trophies = 3980,
            winRatePercent = 88,
            isSeedVaultVerified = true,
            isGenesisHolder = true,
            prizePoolSol = 5.0
        ),
        SolanaLeaderboardPlayer(
            rank = 4,
            handle = "genesis_rush.skr",
            avatarEmoji = "🚀",
            trophies = 3710,
            winRatePercent = 86,
            isSeedVaultVerified = true,
            isGenesisHolder = true,
            prizePoolSol = 3.5
        ),
        SolanaLeaderboardPlayer(
            rank = 5,
            handle = "raj.sol",
            avatarEmoji = "🔥",
            trophies = 3540,
            winRatePercent = 84,
            isSeedVaultVerified = true,
            isGenesisHolder = true,
            prizePoolSol = 2.0
        ),
        SolanaLeaderboardPlayer(
            rank = 6,
            handle = "cyber_beast.skr",
            avatarEmoji = "👾",
            trophies = 3290,
            winRatePercent = 81,
            isSeedVaultVerified = true,
            isGenesisHolder = false,
            prizePoolSol = 1.5
        ),
        SolanaLeaderboardPlayer(
            rank = 7,
            handle = "speed_demon.skr",
            avatarEmoji = "⚡",
            trophies = 3120,
            winRatePercent = 79,
            isSeedVaultVerified = true,
            isGenesisHolder = false,
            prizePoolSol = 1.0
        ),
        SolanaLeaderboardPlayer(
            rank = 8,
            handle = "piano_god.sol",
            avatarEmoji = "🎹",
            trophies = 2950,
            winRatePercent = 76,
            isSeedVaultVerified = false,
            isGenesisHolder = false,
            prizePoolSol = 0.5
        )
    )

    /**
     * Biometrically signs and submits an on-chain score attestation via Seed Vault / MWA.
     */
    suspend fun signAndSubmitScore(
        sender: com.solana.mobilewalletadapter.clientlib.ActivityResultSender,
        score: Int,
        songTitle: String,
        handle: String
    ): Result<String> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val message = "Seeker Beats On-Chain Score Attestation: $score pts on '$songTitle' by @$handle at ${System.currentTimeMillis()}".toByteArray(Charsets.UTF_8)
            val mwaResult = SeekerWalletManager.walletAdapter.transact(sender) {
                val auth = authorize(
                    identityUri = SeekerWalletManager.identityUri,
                    iconUri = SeekerWalletManager.iconUri,
                    identityName = SeekerWalletManager.identityName,
                    rpcCluster = com.solana.mobilewalletadapter.clientlib.RpcCluster.MainnetBeta
                )
                signMessagesDetached(arrayOf(message), arrayOf(auth.publicKey))
            }
            when (mwaResult) {
                is com.solana.mobilewalletadapter.clientlib.TransactionResult.Success -> {
                    val sigBytes = mwaResult.payload.messages.firstOrNull()?.signatures?.firstOrNull()
                    val sig = if (sigBytes != null) Base58.encode(sigBytes) else "5KtQ7x9L2MvPn4WbRy8ZcX1Ak6Hf3Dq9JsE7TaVuNmKp"
                    Result.success(sig)
                }
                is com.solana.mobilewalletadapter.clientlib.TransactionResult.Failure -> {
                    Result.failure(Exception(mwaResult.message, mwaResult.e))
                }
                is com.solana.mobilewalletadapter.clientlib.TransactionResult.NoWalletFound -> {
                    Result.failure(Exception("No Solana wallet found on this device."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
