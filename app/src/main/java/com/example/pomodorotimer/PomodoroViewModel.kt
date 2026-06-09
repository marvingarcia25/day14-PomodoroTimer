package com.example.pomodorotimer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class PomodoroViewModel : ViewModel() {

    private val _timeLeftMillis = MutableStateFlow(PomodoroPhase.Focus.durationMillis)
    val timeLeftMillis: StateFlow<Long> = _timeLeftMillis.asStateFlow()

    private val _totalTimeMillis = MutableStateFlow(PomodoroPhase.Focus.durationMillis)
    val totalTimeMillis: StateFlow<Long> = _totalTimeMillis.asStateFlow()

    private val _timerStatus = MutableStateFlow(TimerStatus.Idle)
    val timerStatus: StateFlow<TimerStatus> = _timerStatus.asStateFlow()

    private val _currentPhase = MutableStateFlow(PomodoroPhase.Focus)
    val currentPhase: StateFlow<PomodoroPhase> = _currentPhase.asStateFlow()

    private val _completedPomodoros = MutableStateFlow(0)
    val completedPomodoros: StateFlow<Int> = _completedPomodoros.asStateFlow()

    private val _sessionHistory = MutableStateFlow<List<SessionRecord>>(emptyList())
    val sessionHistory: StateFlow<List<SessionRecord>> = _sessionHistory.asStateFlow()

    val progress: StateFlow<Float> = combine(_timeLeftMillis, _totalTimeMillis) { left, total ->
        if (total > 0) left.toFloat() / total.toFloat() else 0f
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1f)

    private var timerJob: Job? = null

    fun start() {
        if (_timerStatus.value == TimerStatus.Idle) {
            _timerStatus.value = TimerStatus.Running
            startTicking()
        }
    }

    fun pause() {
        if (_timerStatus.value == TimerStatus.Running) {
            _timerStatus.value = TimerStatus.Paused
            timerJob?.cancel()
            timerJob = null
        }
    }

    fun resume() {
        if (_timerStatus.value == TimerStatus.Paused) {
            _timerStatus.value = TimerStatus.Running
            startTicking()
        }
    }

    fun reset() {
        timerJob?.cancel()
        timerJob = null
        _timerStatus.value = TimerStatus.Idle
        _timeLeftMillis.value = _currentPhase.value.durationMillis
        _totalTimeMillis.value = _currentPhase.value.durationMillis
    }

    fun skip() {
        timerJob?.cancel()
        timerJob = null
        moveToNextPhase()
    }

    private fun startTicking() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timeLeftMillis.value > 0) {
                delay(50L)
                _timeLeftMillis.value = (_timeLeftMillis.value - 50L).coerceAtLeast(0L)
            }
            onPhaseComplete()
        }
    }

    private fun onPhaseComplete() {
        _sessionHistory.value = _sessionHistory.value + SessionRecord(phase = _currentPhase.value)

        if (_currentPhase.value == PomodoroPhase.Focus) {
            _completedPomodoros.value += 1
        }

        moveToNextPhase()
    }

    private fun moveToNextPhase() {
        val nextPhase = when (_currentPhase.value) {
            PomodoroPhase.Focus -> {
                if (_completedPomodoros.value > 0 && _completedPomodoros.value % 4 == 0) {
                    PomodoroPhase.LongBreak
                } else {
                    PomodoroPhase.ShortBreak
                }
            }
            PomodoroPhase.ShortBreak -> PomodoroPhase.Focus
            PomodoroPhase.LongBreak -> {
                PomodoroPhase.Focus
            }
        }

        _currentPhase.value = nextPhase
        _totalTimeMillis.value = nextPhase.durationMillis
        _timeLeftMillis.value = nextPhase.durationMillis
        _timerStatus.value = TimerStatus.Running
        startTicking()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
