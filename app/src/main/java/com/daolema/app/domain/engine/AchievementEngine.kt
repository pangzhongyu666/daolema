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
        if (totalCount >= 10) unlocked += AchievementDef.COUNT_10
        if (totalCount >= 50) unlocked += AchievementDef.COUNT_50
        if (totalCount >= 100) unlocked += AchievementDef.COUNT_100

        // 单次遍历提取时段、周末、月度统计，避免重复创建 Calendar
        val cal = Calendar.getInstance()
        var hasNightOwl = false
        var hasMorning = false
        var hasAfternoon = false
        var hasEvening = false
        var hasSpeedrun = false
        var hasMarathon = false
        var hasWeekend = false
        val monthlyCounts = mutableMapOf<Int, Int>()

        for (record in records) {
            cal.timeInMillis = record.timestamp
            val hour = cal.get(Calendar.HOUR_OF_DAY)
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
            if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                hasWeekend = true
            }

            val monthKey = cal.get(Calendar.YEAR) * 12 + cal.get(Calendar.MONTH)
            monthlyCounts[monthKey] = (monthlyCounts[monthKey] ?: 0) + 1
        }

        if (hasNightOwl) unlocked += AchievementDef.NIGHT_OWL
        if (hasMorning) unlocked += AchievementDef.MORNING_GLORY
        if (hasAfternoon) unlocked += AchievementDef.AFTERNOON_TEA
        if (hasEvening) unlocked += AchievementDef.EVENING_RELAX
        if (hasSpeedrun) unlocked += AchievementDef.SPEEDRUNNER
        if (hasMarathon) unlocked += AchievementDef.MARATHON
        if (hasWeekend) unlocked += AchievementDef.WEEKEND_WARRIOR

        if (calculateLongestActivityStreak(records) >= 3) {
            unlocked += AchievementDef.DAILY_DRIVER
        }

        if ((monthlyCounts.values.maxOrNull() ?: 0) >= 10) {
            unlocked += AchievementDef.MONTHLY_CHAMPION
        }

        return unlocked
    }

    /**
     * 计算历史上任意一段连续有记录的最大天数，避免历史曾连续 3 天却因最近间隔而漏判。
     */
    private fun calculateLongestActivityStreak(records: List<Record>): Int {
        if (records.isEmpty()) return 0

        val zone = ZoneId.systemDefault()
        val sortedDays: List<LocalDate> = records
            .map { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
            .distinct()
            .sorted()
        if (sortedDays.isEmpty()) return 0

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
