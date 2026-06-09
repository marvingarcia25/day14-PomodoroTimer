package com.example.pomodorotimer.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PomodoroColorScheme = darkColorScheme(
    primary = FocusTeal,
    onPrimary = DarkBackground,
    secondary = BreakCoral,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceLight,
    onSurfaceVariant = TextSecondary,
)

@Composable
fun PomodoroTimerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PomodoroColorScheme,
        typography = Typography,
        content = content,
    )
}
