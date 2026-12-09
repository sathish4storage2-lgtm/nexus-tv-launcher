package com.nexus.tvlauncher

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = NexusThemeColors.nokiaGreen,
    secondary = Color(0xFFB8D9FF),
    background = NexusThemeColors.bottom,
    surface = NexusThemeColors.card,
    onPrimary = Color(0xFF07343B),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Typography(), content = content)
}
