package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.AchievementDef
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar

object AchievementEngine {

    fun check(records: List<Record>, currentStreakDays: Int, completedChallenges: Int = 0): List<AchievementDef> {
        val unlocked = mutableListOf<AchievementDef>()

        // 1. 连续天数成就
        if (currentStreakDays >= 3) unlocked += AchievementDef.BEGINNER
        if (currentStreakDays >= 7) unlocked += AchievementDef.INTERMEDIATE
        if (currentStreakDays >= 30) unlocked += AchievementDef.ADVANCED
        if (currentStreakDays >= 90) unlocked += AchievementDef.MASTER
        if (currentStreakDays >= 365) unlocked += AchievementDef.LEGEND

        // 2. 挑战成就（独立于记录数量）
        if (completedChallenges >= 1) unlocked += AchievementDef.CHALLENGE_WINNER
        if (completedChallenges >= 5) unlocked += AchievementDef.CHALLENGE_MASTER

        // 3. 记录类成就
        if (records.isEmpty()) return unlocked

        val totalCount = records.size
        if (totalCount >= 1) unlocked += AchievementDef.FIRST_BLOOD
        if (totalCount >= 10) unlocked += AchievementDef.COUNT_10
        if (totalCount >= 50) unlocked += AchievementDef.COUNT_50
        if (totalCount >= 100) unlocked += AchievementDef.COUNT_100

        // 单次遍历提取全部时段、时长、日期、标签与情绪指标
        val cal = Calendar.getInstance()
        val zone = ZoneId.systemDefault()
        var hasMidnight = false
        var hasNightOwl = false
        var hasMorning = false
        var hasAfternoon = false
        var hasEvening = false
        var hasSpeedrun = false
        var hasMarathon = false
        var hasMonday = false
        var hasWeekend = false
        var hasShowerTag = false
        var hasTopMood = false
        var moodRecordedCount = 0
        var noteRecordedCount = 0
        val distinctTags = mutableSetOf<String>()
        val monthlyCounts = mutableMapOf<Int, Int>()
        val dailyCounts = mutableMapOf<LocalDate, Int>()

        for (record in records) {
            cal.timeInMillis = record.timestamp
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            if (hour == 0) hasMidnight = true
            when (hour) {
                in 0..4 -> hasNightOwl = true
                in 5..9 -> hasMorning = true
                in 14..17 -> hasAfternoon = true
                in 18..23 -> hasEvening = true
            }

            val dur = record.duration ?: 0
            if (dur in 1 until 5) hasSpeedrun = true
            if (dur > 30) hasMarathon = true

            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow == Calendar.MONDAY) hasMonday = true
            if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                hasWeekend = true
            }

            record.mood?.let { m ->
                moodRecordedCount++
                if (m == 5) hasTopMood = true
            }

            if (!record.note.isNullOrBlank()) {
                noteRecordedCount++
            }

            record.tags?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.forEach { tag ->
                    distinctTags += tag
                    if (tag.contains("洗澡") || tag.contains("沐浴")) {
                        hasShowerTag = true
                    }
                }

            val monthKey = cal.get(Calendar.YEAR) * 12 + cal.get(Calendar.MONTH)
            monthlyCounts[monthKey] = (monthlyCounts[monthKey] ?: 0) + 1

            val localDate = Instant.ofEpochMilli(record.timestamp).atZone(zone).toLocalDate()
            dailyCounts[localDate] = (dailyCounts[localDate] ?: 0) + 1
        }

        if (hasMidnight) unlocked += AchievementDef.MIDNIGHT_BELL
        if (hasNightOwl) unlocked += AchievementDef.NIGHT_OWL
        if (hasMorning) unlocked += AchievementDef.MORNING_GLORY
        if (hasAfternoon) unlocked += AchievementDef.AFTERNOON_TEA
        if (hasEvening) unlocked += AchievementDef.EVENING_RELAX
        if (hasNightOwl && hasMorning && hasAfternoon && hasEvening) {
            unlocked += AchievementDef.ALL_DAY_COLLECTOR
        }

        if (hasSpeedrun) unlocked += AchievementDef.SPEEDRUNNER
        if (hasMarathon) unlocked += AchievementDef.MARATHON

        val maxDailyCount = dailyCounts.values.maxOrNull() ?: 0
        if (maxDailyCount >= 2) unlocked += AchievementDef.DOUBLE_TAP
        if (maxDailyCount >= 3) unlocked += AchievementDef.HAT_TRICK

        val longestActivityStreak = calculateLongestActivityStreak(dailyCounts.keys)
        if (longestActivityStreak >= 3) unlocked += AchievementDef.DAILY_DRIVER
        if (longestActivityStreak >= 7) unlocked += AchievementDef.SEVEN_DAY_ACT

        if (hasMonday) unlocked += AchievementDef.MONDAY_BLUES
        if (hasWeekend) unlocked += AchievementDef.WEEKEND_WARRIOR
        if ((monthlyCounts.values.maxOrNull() ?: 0) >= 10) {
            unlocked += AchievementDef.MONTHLY_CHAMPION
        }

        if (hasShowerTag) unlocked += AchievementDef.SHOWER_THINKER
        if (distinctTags.size >= 5) unlocked += AchievementDef.TAG_COLLECTOR
        if (hasTopMood) unlocked += AchievementDef.ZEN_WEEK
        if (moodRecordedCount >= 10) unlocked += AchievementDef.MOOD_JOURNALIST
        if (noteRecordedCount >= 10) unlocked += AchievementDef.WRITER

        return unlocked
    }

    /**
     * 计算历史上任意一段连续有记录的最大天数。
     */
    private fun calculateLongestActivityStreak(days: Set<LocalDate>): Int {
        if (days.isEmpty()) return 0
        val sortedDays = days.sorted()

        var best = 1
        var current = 1
        for (i in 1 until sortedDays.size) {
            if (ChronoUnit.DAYS.between(sortedDays[i - 1], sortedDays[i]) == 1L) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
