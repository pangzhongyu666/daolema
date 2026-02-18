package com.daolema.app.domain.model

import androidx.annotation.StringRes
import com.daolema.app.R

enum class AchievementDef(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val descResId: Int,
    val emoji: String,
    val conditionType: ConditionType,
    val threshold: Int = 0
) {
    // Existing (Reframed as "Rest" / Abstinence time)
    BEGINNER("beginner", R.string.ach_beginner_title, R.string.ach_beginner_desc, "🌱", ConditionType.STREAK_DAYS, 3),
    INTERMEDIATE("intermediate", R.string.ach_intermediate_title, R.string.ach_intermediate_desc, "🔥", ConditionType.STREAK_DAYS, 7),
    ADVANCED("advanced", R.string.ach_advanced_title, R.string.ach_advanced_desc, "⚡", ConditionType.STREAK_DAYS, 21),
    MASTER("master", R.string.ach_master_title, R.string.ach_master_desc, "💪", ConditionType.STREAK_DAYS, 90),
    LEGEND("legend", R.string.ach_legend_title, R.string.ach_legend_desc, "👑", ConditionType.STREAK_DAYS, 365),

    // Activity Milestones
    COUNT_10("count_10", R.string.ach_count_10_title, R.string.ach_count_10_desc, "📝", ConditionType.TOTAL_COUNT, 10),
    COUNT_50("count_50", R.string.ach_count_50_title, R.string.ach_count_50_desc, "📊", ConditionType.TOTAL_COUNT, 50),
    COUNT_100("count_100", R.string.ach_count_100_title, R.string.ach_count_100_desc, "💯", ConditionType.TOTAL_COUNT, 100),

    // New "Activity" Achievements
    NIGHT_OWL("night_owl", R.string.ach_night_owl_title, R.string.ach_night_owl_desc, "🦉", ConditionType.TIME_WINDOW, 0), // 0-4
    MORNING_GLORY("morning_glory", R.string.ach_morning_glory_title, R.string.ach_morning_glory_desc, "🌅", ConditionType.TIME_WINDOW, 5), // 5-9
    SPEEDRUNNER("speedrunner", R.string.ach_speedrunner_title, R.string.ach_speedrunner_desc, "⚡", ConditionType.DURATION_UNDER, 5),
    MARATHON("marathon", R.string.ach_marathon_title, R.string.ach_marathon_desc, "🐢", ConditionType.DURATION_OVER, 30),
    DAILY_DRIVER("daily_driver", R.string.ach_daily_driver_title, R.string.ach_daily_driver_desc, "📅", ConditionType.ACTIVITY_STREAK, 3);

    enum class ConditionType {
        STREAK_DAYS, // Abstinence streak
        TOTAL_COUNT, // Total records
        TIME_WINDOW, // Active at specific hour range (start hour)
        DURATION_UNDER, // Duration < X minutes
        DURATION_OVER, // Duration > X minutes
        ACTIVITY_STREAK // Consecutive days with activity
    }

    companion object {
        fun fromId(id: String): AchievementDef? = entries.find { it.id == id }
    }
}
