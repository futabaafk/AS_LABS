package com.example.pomidor



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Режимы таймера. Для проверки можно временно поставить секунды вместо минут (например, 10)
enum class TimerMode(val label: String, val shortLabel: String, val durationSeconds: Int) {
    FOCUS("Учёба", "Учёба", 25 * 60),
    SHORT_BREAK("Короткий перерыв", "Короткий", 5 * 60),
    LONG_BREAK("Длинный перерыв", "Длинный", 15 * 60)
}

// Единое состояние экрана
data class PomodoroUiState(
    val mode: TimerMode = TimerMode.FOCUS,
    val remainingSeconds: Int = TimerMode.FOCUS.durationSeconds,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0
) {
    val progress: Float
        get() = remainingSeconds.toFloat() / mode.durationSeconds
    val isFinishedOrIdle: Boolean
        get() = !isRunning && remainingSeconds == mode.durationSeconds
}

// События (команды) от UI
sealed interface PomodoroEvent {
    data object Start : PomodoroEvent
    data object Pause : PomodoroEvent
    data object Reset : PomodoroEvent
    data class SelectMode(val mode: TimerMode) : PomodoroEvent
}

class PomodoroViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun onEvent(event: PomodoroEvent) {
        when (event) {
            PomodoroEvent.Start -> startTimer()
            PomodoroEvent.Pause -> pauseTimer()
            PomodoroEvent.Reset -> resetTimer()
            is PomodoroEvent.SelectMode -> selectMode(event.mode)
        }
    }

    private fun startTimer() {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(isRunning = true) }

        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0) {
                delay(1000)
                _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            onTimerFinished()
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    private fun resetTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(isRunning = false, remainingSeconds = it.mode.durationSeconds)
        }
    }

    private fun selectMode(mode: TimerMode) {
        timerJob?.cancel()
        _uiState.update {
            it.copy(mode = mode, remainingSeconds = mode.durationSeconds, isRunning = false)
        }
    }

    // Таймер дошёл до нуля: считаем сессию и переключаем режим
    private fun onTimerFinished() {
        _uiState.update { state ->
            val sessions = if (state.mode == TimerMode.FOCUS) {
                state.completedSessions + 1
            } else {
                state.completedSessions
            }
            val nextMode = when (state.mode) {
                TimerMode.FOCUS ->
                    if (sessions % 4 == 0) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK
                else -> TimerMode.FOCUS
            }
            state.copy(
                mode = nextMode,
                remainingSeconds = nextMode.durationSeconds,
                isRunning = false,
                completedSessions = sessions
            )
        }
    }
}