package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.AchievementDef
import java.util.Calendar

object AchievementEngine {

    fun check(records: List<Record>, currentStreakDays: Int): List<AchievementDef> {
        val unlocked = mutableListOf<AchievementDef>()
        val total = records.size
        val noteChars = records.sumOf { it.note?.length ?: 0 }
        val moodCount = records.count { it.mood != null }
        val earlyCount = records.count { hourOf(it.timestamp) in 6..8 }
        val nightCount = records.count {
            val h = hourOf(it.timestamp)
            h == 23 || h in 0..1
        }

        if (total >= 1) unlocked += AchievementDef.FIRST_RECORD
        if (total >= 10) unlocked += AchievementDef.COUNT_10
        if (total >= 50) unlocked += AchievementDef.COUNT_50
        if (total >= 100) unlocked += AchievementDef.COUNT_100
        if (currentStreakDays >= 3) unlocked += AchievementDef.STREAK_3
        if (currentStreakDays >= 7) unlocked += AchievementDef.STREAK_7
        if (currentStreakDays >= 14) unlocked += AchievementDef.STREAK_14
        if (currentStreakDays >= 30) unlocked += AchievementDef.STREAK_30
        if (currentStreakDays >= 90) unlocked += AchievementDef.STREAK_90
        if (moodCount >= 7) unlocked += AchievementDef.MOOD_LOGGER
        if (earlyCount >= 5) unlocked += AchievementDef.EARLY_BIRD
        if (nightCount >= 10) unlocked += AchievementDef.NIGHT_OWL
        if (noteChars >= 500) unlocked += AchievementDef.NOTE_TAKER

        return unlocked
    }

    private fun hourOf(timestamp: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.HOUR_OF_DAY)
    }
}
