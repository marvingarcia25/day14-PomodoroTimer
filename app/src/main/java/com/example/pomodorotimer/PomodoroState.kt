package com.example.pomodorotimer

enum class PomodoroPhase(val displayName: String, val durationMillis: Long) {
    Focus("Focus", 25 * 60 * 1000L),
    ShortBreak("Short Break", 5 * 60 * 1000L),
    LongBreak("Long Break", 15 * 60 * 1000L),
}

enum class TimerStatus {
    Idle,
    Running,
    Paused,
}

data class SessionRecord(
    val phase: PomodoroPhase,
    val completedAt: Long = System.currentTimeMillis(),
)
