package com.daolema.app.domain.usecase

import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.InsightEngine
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.sqrt

class GetStatsUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    suspend operator fun invoke(period: StatsPeriod): StatsResult {
        val now = System.currentTimeMillis()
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
            StatsPeriod.ALL -> 0L
        }

        val records = if (start == 0L) repo.getAll() else repo.getByRangeList(start, now)
        val totalCount = records.size
        val weekCount = repo.countThisWeek()
        val monthCount = repo.countThisMonth()

        // Calculate averages
        val daysInPeriod = ((now - start) / 86400_000f).coerceAtLeast(1f)
        val avgPerWeek = totalCount / (daysInPeriod / 7f)
        val avgPerMonth = totalCount / (daysInPeriod / 30f)
        val avgDuration = repo.avgDuration()
        val avgMood = repo.avgMood()

        // Weekly data
        val weeklyData = repo.getWeeklyDistribution().map { it.week to it.count }

        // Hourly data
        val hourlyData = repo.getHourlyDistribution().associate { it.hour to it.count }

        // Calendar data
        val calendarData = repo.getDailyDistribution(start, now).associate { it.date to it.count }

        // Mood trend
        val moodTrend = records.filter { it.mood != null }
            .sortedBy { it.timestamp }
            .map { it.timestamp to it.mood!!.toFloat() }

        // Insights
        val allRecords = repo.getAll()
        val insights = InsightEngine.generate(allRecords)

        // Interval stability
        val sorted = records.sortedByDescending { it.timestamp }
        val intervals = sorted.zipWithNext { a, b -> (a.timestamp - b.timestamp) / 3600_000f }
        val intervalStdDev: Float
        val stabilityScore: Int
        if (intervals.size >= 2) {
            val mean = intervals.average().toFloat()
            intervalStdDev = if (mean > 0) sqrt(intervals.map { (it - mean).pow(2) }.average()).toFloat() else 0f
            stabilityScore = if (mean > 0) (100 - (intervalStdDev / mean * 100).coerceAtMost(100f)).toInt().coerceAtLeast(0) else 0
        } else {
            intervalStdDev = 0f
            stabilityScore = 0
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
            insights = insights,
            intervalStdDev = intervalStdDev,
            stabilityScore = stabilityScore
        )
    }
}
