package com.daolema.app.domain.model

data class TagStat(
    val tag: String,
    val count: Int,
    val sharePercent: Int,
    val avgMood: Float?,
    val moodCount: Int
)

data class StatsResult(
    val totalCount: Int,
    val weekCount: Int,
    val monthCount: Int,
    val avgPerWeek: Float,
    val avgPerMonth: Float,
    val avgDurationMin: Float?,
    val avgMood: Float?,
    val weeklyData: List<Pair<String, Int>>,
    val hourlyData: Map<Int, Int>,
    val calendarData: Map<String, Int>,
    val moodTrend: List<Pair<Long, Float>>,
    val moodDistribution: Map<Int, Int>,
    val tagStats: List<TagStat> = emptyList(),
    val taggedRecordCount: Int = 0,
    val insights: List<Insight>,
    val avgIntervalDays: Float,
    val challengeSuccessRate: Int,
    val totalChallenges: Int
)

enum class StatsPeriod {
    WEEK, MONTH, YEAR, ALL
}
