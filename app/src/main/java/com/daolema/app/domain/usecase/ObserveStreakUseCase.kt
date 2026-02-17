package com.daolema.app.domain.usecase

import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.StreakState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ObserveStreakUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    operator fun invoke(): Flow<StreakState> = flow {
        while (true) {
            val latest = repo.getLatest()
            val longestStreak = repo.getLongestStreak()
            val previousStreak = repo.getPreviousStreak()

            val state = if (latest == null) {
                StreakState(0, 0, 0, 0, 0L, false, longestStreak, previousStreak)
            } else {
                val elapsed = System.currentTimeMillis() - latest.timestamp
                val totalSec = elapsed / 1000
                StreakState(
                    currentDays = (totalSec / 86400).toInt(),
                    currentHours = ((totalSec % 86400) / 3600).toInt(),
                    currentMinutes = ((totalSec % 3600) / 60).toInt(),
                    currentSeconds = (totalSec % 60).toInt(),
                    totalSeconds = totalSec,
                    isActive = true,
                    longestDays = longestStreak,
                    previousDays = previousStreak
                )
            }
            emit(state)
            delay(1000L)
        }
    }
}
