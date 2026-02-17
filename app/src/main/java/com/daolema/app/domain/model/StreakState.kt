package com.daolema.app.domain.model

data class StreakState(
    val currentDays: Int,
    val currentHours: Int,
    val currentMinutes: Int,
    val currentSeconds: Int,
    val totalSeconds: Long,
    val isActive: Boolean,
    val longestDays: Int,
    val previousDays: Int
)
