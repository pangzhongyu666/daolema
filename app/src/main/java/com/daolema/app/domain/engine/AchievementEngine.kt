package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.AchievementDef
import java.util.Calendar
import java.util.Date

object AchievementEngine {

    fun check(records: List<Record>, currentStreakDays: Int, completedChallenges: Int = 0): List<AchievementDef> {
        val unlocked = mutableListOf<AchievementDef>()

        // 1. Streak Achievements (Based on "Rest" / Abstinence time)
        if (currentStreakDays >= 3) unlocked += AchievementDef.BEGINNER
        if (currentStreakDays >= 7) unlocked += AchievementDef.INTERMEDIATE
        if (currentStreakDays >= 30) unlocked += AchievementDef.ADVANCED
        if (currentStreakDays >= 90) unlocked += AchievementDef.MASTER
        if (currentStreakDays >= 365) unlocked += AchievementDef.LEGEND

        // 2. Activity Achievements (Based on Records)
        if (records.isEmpty()) return unlocked

        // Total count achievements
        val totalCount = records.size
        if (totalCount >= 10) unlocked += AchievementDef.COUNT_10
        if (totalCount >= 50) unlocked += AchievementDef.COUNT_50
        if (totalCount >= 100) unlocked += AchievementDef.COUNT_100

        // Time window achievements
        val nightOwlCount = records.count {
            val h = hourOf(it.timestamp)
            h in 0..4 // 0am - 4am
        }
        if (nightOwlCount >= 1) unlocked += AchievementDef.NIGHT_OWL

        val morningGloryCount = records.count {
            val h = hourOf(it.timestamp)
            h in 5..9 // 5am - 9am
        }
        if (morningGloryCount >= 1) unlocked += AchievementDef.MORNING_GLORY

        val afternoonTeaCount = records.count {
            val h = hourOf(it.timestamp)
            h in 14..17 // 2pm - 5pm
        }
        if (afternoonTeaCount >= 1) unlocked += AchievementDef.AFTERNOON_TEA

        val eveningRelaxCount = records.count {
            val h = hourOf(it.timestamp)
            h in 18..23 // 6pm - 11pm
        }
        if (eveningRelaxCount >= 1) unlocked += AchievementDef.EVENING_RELAX

        // Duration achievements
        val hasSpeedrun = records.any { (it.duration ?: 0) in 1..5 }
        if (hasSpeedrun) unlocked += AchievementDef.SPEEDRUNNER

        val hasMarathon = records.any { (it.duration ?: 0) > 30 }
        if (hasMarathon) unlocked += AchievementDef.MARATHON

        // Daily Driver (3 days consecutive activity)
        if (calculateActivityStreak(records) >= 3) unlocked += AchievementDef.DAILY_DRIVER

        // Weekend Warrior (activity on weekends)
        val weekendCount = records.count {
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.timestamp
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        }
        if (weekendCount >= 1) unlocked += AchievementDef.WEEKEND_WARRIOR

        // Monthly Champion (10+ records in a single month)
        val maxMonthlyCount = calculateMaxMonthlyCount(records)
        if (maxMonthlyCount >= 10) unlocked += AchievementDef.MONTHLY_CHAMPION

        // Challenge achievements
        if (completedChallenges >= 1) unlocked += AchievementDef.CHALLENGE_WINNER
        if (completedChallenges >= 5) unlocked += AchievementDef.CHALLENGE_MASTER

        return unlocked
    }

    private fun hourOf(timestamp: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    private fun calculateActivityStreak(records: List<Record>): Int {
        if (records.isEmpty()) return 0
        
        // Sort records by timestamp descending (newest first)
        val sorted = records.sortedByDescending { it.timestamp }
        var streak = 0
        val cal = Calendar.getInstance()
        
        // Get today's date at midnight
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis

        // Check if there's activity today or yesterday to start the streak
        val lastRecordTime = sorted.first().timestamp

        // Normalize last record day
        cal.timeInMillis = lastRecordTime
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var currentDayStart = cal.timeInMillis

        // If last record was before yesterday, streak is broken/0 (unless we strictly count "consecutive days of activity when active")
        // But usually "daily steak" implies continuity from now.
        // Let's assume we count the sequence of days present in the history, working backwards.

        // Actually, simpler logic: Get all unique days with activity, sort them, and count consecutive days backwards from the latest day.
        val daysWithActivity = sorted.map {
            cal.timeInMillis = it.timestamp
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (daysWithActivity.isEmpty()) return 0

        streak = 1
        var previousDay = daysWithActivity[0]
        
        for (i in 1 until daysWithActivity.size) {
            val currentDay = daysWithActivity[i]
            val expectedDiff = 24 * 60 * 60 * 1000L
            if (previousDay - currentDay == expectedDiff) {
                streak++
                previousDay = currentDay
            } else {
                break
            }
        }
        
        return streak
    }

    private fun calculateMaxMonthlyCount(records: List<Record>): Int {
        if (records.isEmpty()) return 0

        val cal = Calendar.getInstance()
        val monthlyCounts = mutableMapOf<String, Int>()

        for (record in records) {
            cal.timeInMillis = record.timestamp
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH)
            val key = "$year-$month"
            monthlyCounts[key] = (monthlyCounts[key] ?: 0) + 1
        }

        return monthlyCounts.values.maxOrNull() ?: 0
    }
}


