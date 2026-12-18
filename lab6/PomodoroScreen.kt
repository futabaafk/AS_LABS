package com.example.pomidor


import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pomidor.ui.theme.PomodoroTheme
import com.example.pomidor.ui.theme.color

@Composable
fun PomodoroScreen(
    state: PomodoroUiState,
    onEvent: (PomodoroEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    // Фон плавно меняется при смене режима
    val background by animateColorAsState(targetValue = state.mode.color(), label = "bg")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Text(
            text = "Pomodoro",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        ModeSelector(
            selected = state.mode,
            onSelect = { onEvent(PomodoroEvent.SelectMode(it)) }
        )

        TimerDisplay(state = state)

        ControlButtons(
            state = state,
            onEvent = onEvent
        )

        SessionCounter(count = state.completedSessions)
    }
}

@Composable
fun ModeSelector(
    selected: TimerMode,
    onSelect: (TimerMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimerMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Button(
                onClick = { onSelect(mode) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.2f),
                    contentColor = if (isSelected) mode.color() else Color.White
                )
            ) {
                Text(text = mode.shortLabel, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun TimerDisplay(state: PomodoroUiState, modifier: Modifier = Modifier) {
    val status = when {
        state.isRunning -> "Идёт: ${state.mode.label}"
        state.isFinishedOrIdle -> "Готов к старту"
        else -> "Пауза"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxSize(),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                strokeWidth = 8.dp
            )
            Text(
                text = formatTime(state.remainingSeconds),
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(text = status, color = Color.White, fontSize = 18.sp)
    }
}

@Composable
fun ControlButtons(
    state: PomodoroUiState,
    onEvent: (PomodoroEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color.White,
        contentColor = state.mode.color(),
        disabledContainerColor = Color.White.copy(alpha = 0.3f),
        disabledContentColor = Color.White.copy(alpha = 0.6f)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { onEvent(PomodoroEvent.Start) },
            enabled = !state.isRunning,
            colors = buttonColors,
            modifier = Modifier.weight(1f)
        ) { Text("Старт") }

        Button(
            onClick = { onEvent(PomodoroEvent.Pause) },
            enabled = state.isRunning,
            colors = buttonColors,
            modifier = Modifier.weight(1f)
        ) { Text("Пауза") }

        Button(
            onClick = { onEvent(PomodoroEvent.Reset) },
            colors = buttonColors,
            modifier = Modifier.weight(1f)
        ) { Text("Сброс") }
    }
}

@Composable
fun SessionCounter(count: Int, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = "Завершено сессий: $count",
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium
    )
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true)
@Composable
private fun PomodoroScreenPreview() {
    PomodoroTheme {
        PomodoroScreen(
            state = PomodoroUiState(
                mode = TimerMode.FOCUS,
                remainingSeconds = 17 * 60 + 42,
                isRunning = true,
                completedSessions = 2
            ),
            onEvent = {}
        )
    }
}