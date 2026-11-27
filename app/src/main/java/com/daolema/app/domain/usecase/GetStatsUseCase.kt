package com.daolema.app.domain.usecase

import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.InsightEngine
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import java.util.Calendar
import javax.inject.Inject

class GetStatsUseCase @Inject constructor(
    private val repo: RecordRepository,
    private val challengeRepo: ChallengeRepository
) {
    suspend operator fun invoke(period: StatsPeriod): StatsResult {
        val now = System.currentTimeMillis()
        val allRecords = repo.getAll()
        val start = when (period) {
            StatsPeriod.WEEK -> {
                Calendar.getInstance().apply {
                    add(Calendar.WEEK_OF_YEAR, -1)
                }.timeInMillis
            }
            StatsPeriod.MONTH -> {
                Calendar.getInstance().apply {
                    add(Calendar.MONTH, -1)
                }.timeInMillis
            }
            StatsPeriod.YEAR -> {
                Calendar.getInstance().apply {
                    add(Calendar.YEAR, -1)
                }.timeInMillis
            }
            StatsPeriod.ALL -> allRecords.minOfOrNull { it.timestamp } ?: now
        }

        val records = when {
            allRecords.isEmpty() -> emptyList()
            period == StatsPeriod.ALL -> allRecords
            else -> allRecords.filter { it.timestamp in start..now }
        }

        val totalCount = records.size
        val weekCount = repo.countThisWeek()
        val monthCount = repo.countThisMonth()

        val daysInPeriod = ((now - start) / 86400_000f).coerceAtLeast(1f)
        val avgPerWeek = totalCount / (daysInPeriod / 7f)
        val avgPerMonth = totalCount / (daysInPeriod / 30f)

        val durations = records.mapNotNull { it.duration }.filter { it > 0 }
        val avgDuration = if (durations.isNotEmpty()) durations.average().toFloat() else null

        val moods = records.mapNotNull { it.mood }
        val avgMood = if (moods.isNotEmpty()) moods.average().toFloat() else null

        val weeklyData = repo.getWeeklyDistribution().map { it.week to it.count }
        val hourlyData = repo.getHourlyDistribution().associate { it.hour to it.count }
        val calendarData = if (allRecords.isEmpty()) {
            emptyMap()
        } else {
            repo.getDailyDistribution(start, now).associate { it.date to it.count }
        }

        val moodTrend = records.filter { it.mood != null }
            .sortedBy { it.timestamp }
            .map { it.timestamp to it.mood!!.toFloat() }

        val moodDistribution = moods.groupingBy { it }.eachCount()
        val tagStats = InsightEngine.analyzeTags(records)
        val taggedRecordCount = records.count { !it.tags.isNullOrBlank() }
        val insights = InsightEngine.generate(allRecords)

        val sorted = records.sortedBy { it.timestamp }
        val intervals = sorted.zipWithNext { a, b -> (b.timestamp - a.timestamp) / 86400_000f }
        val avgIntervalDays: Float = if (intervals.isNotEmpty()) {
            intervals.average().toFloat()
        } else {
            0f
        }

        val challenges = challengeRepo.getAll()
        val completedChallenges = challenges.count { it.isCompleted }
        val totalChallenges = challenges.size
        val challengeSuccessRate: Int = if (totalChallenges > 0) {
            (completedChallenges * 100 / totalChallenges)
        } else {
            0
        }

        return StatsResult(
            totalCount = totalCount,
            weekCount = weekCount,
            monthCount = monthCount,
            avgPerWeek = avgPerWeek,
            avgPerMonth = avgPerMonth,
            avgDurationMin = avgDuration,
            avgMood = avgMood,
            weeklyData = weeklyData,
            hourlyData = hourlyData,
            calendarData = calendarData,
            moodTrend = moodTrend,
            moodDistribution = moodDistribution,
            tagStats = tagStats,
            taggedRecordCount = taggedRecordCount,
            insights = insights,
            avgIntervalDays = avgIntervalDays,
            challengeSuccessRate = challengeSuccessRate,
            totalChallenges = totalChallenges
        )
    }
}
