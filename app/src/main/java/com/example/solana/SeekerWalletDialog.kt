package com.example.solana

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.UserStats
import com.example.ui.theme.SleekCard
import com.example.ui.theme.SleekCardBorder
import com.example.ui.theme.SleekCyan
import com.example.ui.theme.SleekGold
import com.example.ui.theme.SleekGreen
import com.example.ui.theme.SleekPink
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekTextMuted
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val SolanaPurple = Color(0xFF9945FF)
val SolanaGreen = Color(0xFF14F195)
val SeekerGlow = Brush.horizontalGradient(listOf(SolanaPurple, SolanaGreen))

@Composable
fun SeekerWalletDialog(
    userStats: UserStats,
    onConnect: (address: String, skrUsername: String, isSeedVault: Boolean) -> Unit,
    onDisconnect: () -> Unit,
    onUpdateUsername: (String) -> Unit,
    onDismiss: () -> Unit,
    activityResultSender: ActivityResultSender? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mwaSender = activityResultSender
    var isConnecting by remember { mutableStateOf(false) }
    var enteredHandle by remember {
        mutableStateOf(userStats.seekerUsername?.removeSuffix(".skr") ?: "")
    }
    var isEditingHandle by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(SolanaPurple, SolanaGreen)), RoundedCornerShape(24.dp))
                .testTag("seeker_wallet_dialog"),
            color = Color(0xFF101322),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .background(SeekerGlow, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = "Seeker",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Solana Seeker",
                                color = SleekTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mobile Wallet Adapter (MWA)",
                                color = SolanaGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = SleekTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (userStats.isSeekerConnected) {
                    // Connected State View
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF161B2E), RoundedCornerShape(16.dp))
                            .border(1.dp, SolanaPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = SolanaGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = userStats.seekerUsername ?: "seeker.skr",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                IconButton(
                                    onClick = { isEditingHandle = !isEditingHandle },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit handle",
                                        tint = SleekCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (isEditingHandle) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = enteredHandle,
                                        onValueChange = { enteredHandle = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
                                        label = { Text("Update Handle") },
                                        suffix = { Text(".skr", color = SolanaGreen) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SolanaGreen,
                                            unfocusedBorderColor = SleekCardBorder,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            if (enteredHandle.isNotBlank()) {
                                                onUpdateUsername("${enteredHandle.trim().lowercase()}.skr")
                                                isEditingHandle = false
                                                Toast.makeText(context, "Username updated!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SolanaGreen, contentColor = Color.Black)
                                    ) {
                                        Text("Save")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Address row
                            val address = userStats.seekerWalletAddress ?: "SKR99...seek"
                            val truncated = if (address.length > 12) {
                                "${address.take(6)}...${address.takeLast(6)}"
                            } else address

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0F121E), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Solana Address", address))
                                        Toast.makeText(context, "Wallet Address Copied!", Toast.LENGTH_SHORT).show()
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = SleekTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = truncated,
                                        color = SleekTextSecondary,
                                        fontSize = 12.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = SleekCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Seed Vault Badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(SolanaPurple.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = SolanaPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hardware Seed Vault Enclave Active",
                                    color = Color(0xFFD4B0FF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Perks Active
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeekerPerkBadge(
                            title = "PvP .skr Flair",
                            desc = "Verified Tag",
                            icon = Icons.Default.Verified,
                            modifier = Modifier.weight(1f)
                        )
                        SeekerPerkBadge(
                            title = "Genesis Buff",
                            desc = "+25% EXP Bonus",
                            icon = Icons.Default.Star,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            onDisconnect()
                            onDismiss()
                            Toast.makeText(context, "Seeker Wallet Disconnected", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E1724),
                            contentColor = SleekPink
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Disconnect Seeker Wallet", fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Not Connected State
                    Text(
                        text = "Connect with your Solana Seeker phone to link your verified .skr Web3 username and unlock Genesis rhythm perks.",
                        color = SleekTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = enteredHandle,
                        onValueChange = { enteredHandle = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
                        label = { Text("Desired .skr Handle (Optional)", color = SleekTextMuted) },
                        placeholder = { Text("e.g. maestro, precious", color = SleekTextMuted.copy(alpha = 0.5f)) },
                        suffix = { Text(".skr", color = SolanaGreen, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SolanaGreen,
                            unfocusedBorderColor = SleekCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Benefits box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF141727), RoundedCornerShape(14.dp))
                            .border(1.dp, SleekCardBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BenefitRow(text = "🔥 Claim +500 Starter Coins & +25 Diamonds")
                            BenefitRow(text = "⚡ Real-time .skr Gamer Tag on 1v1 Battle Arena")
                            BenefitRow(text = "🛡️ Seed Vault Biometric Hardware Security")
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (mwaSender == null) {
                                Toast.makeText(context, "Activity context unavailable for MWA", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isConnecting = true
                            scope.launch {
                                val result = SeekerWalletManager.connectWallet(
                                    sender = mwaSender,
                                    customHandle = if (enteredHandle.isNotBlank()) enteredHandle else null
                                )
                                isConnecting = false
                                result.onSuccess { identity ->
                                    onConnect(identity.address, identity.skrUsername, identity.isSeedVaultProtected)
                                    Toast.makeText(context, "⚡ Connected: @${identity.skrUsername}!", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }.onFailure { error ->
                                    Toast.makeText(context, "MWA Error: ${error.message ?: "Connection failed"}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("connect_seeker_mwa_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolanaGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !isConnecting
                    ) {
                        if (isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.Black,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Connecting MWA...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Connect Seeker Seed Vault",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = SolanaGreen,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, color = SleekTextPrimary, fontSize = 12.sp)
    }
}

@Composable
private fun SeekerPerkBadge(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF131728), RoundedCornerShape(12.dp))
            .border(1.dp, SleekCardBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = SolanaGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = title, color = SleekTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = desc, color = SleekTextMuted, fontSize = 10.sp)
            }
        }
    }
}
