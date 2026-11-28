package com.winlator.star.ui.vkprobe

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object VkProbeColors {
    val Background = Color(0xFF0A0A0D)
    val Panel = Color(0xFF14141B)
    val Panel2 = Color(0xFF1B1B24)
    val Line = Color(0xFF292932)
    val Text = Color(0xFFF3F3F6)
    val Muted = Color(0xFF8F8F9E)
    val Red = Color(0xFFE5484D)
    val Green = Color(0xFF3DD68C)
    val Amber = Color(0xFFF5B700)
    val Blue = Color(0xFF7AA2FF)
}

private val DarkColors = darkColorScheme(
    primary = VkProbeColors.Red,
    onPrimary = Color.White,
    background = VkProbeColors.Background,
    onBackground = VkProbeColors.Text,
    surface = VkProbeColors.Panel,
    onSurface = VkProbeColors.Text,
    surfaceVariant = VkProbeColors.Panel2,
    onSurfaceVariant = VkProbeColors.Muted,
    outline = VkProbeColors.Line,
)

@Composable
fun VkProbeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
