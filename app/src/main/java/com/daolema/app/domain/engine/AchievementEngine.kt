package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.AchievementDef
import java.util.Calendar
import java.util.Date

object AchievementEngine {

    fun check(records: List<Record>, currentStreakDays: Int): List<AchievementDef> {
        val unlocked = mutableListOf<AchievementDef>()

        // 1. Streak Achievements (Based on "Rest" / Abstinence time)
        if (currentStreakDays >= 3) unlocked += AchievementDef.BEGINNER
        if (currentStreakDays >= 7) unlocked += AchievementDef.INTERMEDIATE
        if (currentStreakDays >= 30) unlocked += AchievementDef.ADVANCED
        if (currentStreakDays >= 90) unlocked += AchievementDef.MASTER
        if (currentStreakDays >= 365) unlocked += AchievementDef.LEGEND

        // 2. Activity Achievements (Based on Records)
        if (records.isEmpty()) return unlocked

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

        // Duration achievements
        val hasSpeedrun = records.any { (it.duration ?: 0) in 1..5 }
        if (hasSpeedrun) unlocked += AchievementDef.SPEEDRUNNER

        val hasMarathon = records.any { (it.duration ?: 0) > 30 }
        if (hasMarathon) unlocked += AchievementDef.MARATHON

        // Daily Driver (3 days consecutive activity)
        if (calculateActivityStreak(records) >= 3) unlocked += AchievementDef.DAILY_DRIVER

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
}


