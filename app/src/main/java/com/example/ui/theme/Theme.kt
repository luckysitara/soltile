package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SleekCyan,
    onPrimary = Color(0xFF0A0C10),
    primaryContainer = SleekPrimaryVariant.copy(alpha = 0.25f),
    onPrimaryContainer = SleekPrimary,
    secondary = SleekPrimary,
    onSecondary = Color(0xFF0A0C10),
    secondaryContainer = Color(0xFF231B38),
    onSecondaryContainer = SleekPrimary,
    tertiary = SleekGold,
    onTertiary = Color(0xFF0A0C10),
    background = SleekBackground,
    onBackground = SleekTextPrimary,
    surface = SleekSurface,
    onSurface = SleekTextPrimary,
    surfaceVariant = SleekCard,
    onSurfaceVariant = SleekTextSecondary,
    outline = SleekCardBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
