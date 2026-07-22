package com.timerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TimerState(
    val hours: Int = 0,
    val minutes: Int = 0,
    val seconds: Int = 0,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val totalSeconds: Long = 0L
)

class TimerViewModel : ViewModel() {

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun setHours(hours: Int) {
        _state.value = _state.value.copy(
            hours = hours.coerceIn(0, 23),
            isFinished = false
        )
    }

    fun setMinutes(minutes: Int) {
        _state.value = _state.value.copy(
            minutes = minutes.coerceIn(0, 59),
            isFinished = false
        )
    }

    fun setSeconds(seconds: Int) {
        _state.value = _state.value.copy(
            seconds = seconds.coerceIn(0, 59),
            isFinished = false
        )
    }

    fun start() {
        val s = _state.value
        val total = s.hours * 3600L + s.minutes * 60L + s.seconds

        if (total <= 0) return

        _state.value = s.copy(
            totalSeconds = total,
            isRunning = true,
            isFinished = false
        )

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = total
            while (remaining > 0) {
                delay(1000L)
                remaining--
                val h = (remaining / 3600).toInt()
                val m = ((remaining % 3600) / 60).toInt()
                val sec = (remaining % 60).toInt()
                _state.value = _state.value.copy(
                    hours = h,
                    minutes = m,
                    seconds = sec,
                    totalSeconds = remaining
                )
            }
            _state.value = _state.value.copy(
                isRunning = false,
                isFinished = true
            )
        }
    }

    fun pause() {
        timerJob?.cancel()
        _state.value = _state.value.copy(isRunning = false)
    }

    fun reset() {
        timerJob?.cancel()
        _state.value = TimerState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
