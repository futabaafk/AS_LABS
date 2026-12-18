package com.example.pomidor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.pomidor.TimerMode

private val PomodoroColorScheme = lightColorScheme(
    primary = Color(0xFFC62828),
    secondary = Color(0xFF2E7D32),
    tertiary = Color(0xFF1565C0)
)

// Цвет оформления для каждого режима
fun TimerMode.color(): Color = when (this) {
    TimerMode.FOCUS -> Color(0xFFC62828)       // красный
    TimerMode.SHORT_BREAK -> Color(0xFF2E7D32) // зелёный
    TimerMode.LONG_BREAK -> Color(0xFF1565C0)  // синий
}

@Composable
fun PomodoroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PomodoroColorScheme,
        content = content
    )
}