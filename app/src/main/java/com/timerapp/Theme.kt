package com.timerapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// iOS 26-inspired color palette
private val LiquidBlue = Color(0xFF007AFF)
private val LiquidPurple = Color(0xFF5856D6)
private val LiquidPink = Color(0xFFFF2D55)
private val LiquidCyan = Color(0xFF34C759)
private val LiquidOrange = Color(0xFFFF9500)

private val LightColorScheme = lightColorScheme(
    primary = LiquidBlue,
    secondary = LiquidPurple,
    tertiary = LiquidPink,
    background = Color(0xFFF2F2F7),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1C1C1E),
    onSurface = Color(0xFF1C1C1E),
)

@Composable
fun TimerAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
