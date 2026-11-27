package com.daolema.app.domain.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.daolema.app.R

enum class AchievementDef(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val descResId: Int,
    val conditionType: ConditionType,
    val threshold: Int = 0
) {
    // 连续天数成就
    BEGINNER("beginner", R.string.ach_beginner_title, R.string.ach_beginner_desc, ConditionType.STREAK_DAYS, 3),
    INTERMEDIATE("intermediate", R.string.ach_intermediate_title, R.string.ach_intermediate_desc, ConditionType.STREAK_DAYS, 7),
    ADVANCED("advanced", R.string.ach_advanced_title, R.string.ach_advanced_desc, ConditionType.STREAK_DAYS, 30),
    MASTER("master", R.string.ach_master_title, R.string.ach_master_desc, ConditionType.STREAK_DAYS, 90),
    LEGEND("legend", R.string.ach_legend_title, R.string.ach_legend_desc, ConditionType.STREAK_DAYS, 365),

    // 累计记录里程碑
    COUNT_10("count_10", R.string.ach_count_10_title, R.string.ach_count_10_desc, ConditionType.TOTAL_COUNT, 10),
    COUNT_50("count_50", R.string.ach_count_50_title, R.string.ach_count_50_desc, ConditionType.TOTAL_COUNT, 50),
    COUNT_100("count_100", R.string.ach_count_100_title, R.string.ach_count_100_desc, ConditionType.TOTAL_COUNT, 100),

    // 时段成就
    NIGHT_OWL("night_owl", R.string.ach_night_owl_title, R.string.ach_night_owl_desc, ConditionType.TIME_WINDOW, 0),
    MORNING_GLORY("morning_glory", R.string.ach_morning_glory_title, R.string.ach_morning_glory_desc, ConditionType.TIME_WINDOW, 5),
    AFTERNOON_TEA("afternoon_tea", R.string.ach_afternoon_tea_title, R.string.ach_afternoon_tea_desc, ConditionType.TIME_WINDOW, 14),
    EVENING_RELAX("evening_relax", R.string.ach_evening_relax_title, R.string.ach_evening_relax_desc, ConditionType.TIME_WINDOW, 18),

    // 时长成就
    SPEEDRUNNER("speedrunner", R.string.ach_speedrunner_title, R.string.ach_speedrunner_desc, ConditionType.DURATION_UNDER, 5),
    MARATHON("marathon", R.string.ach_marathon_title, R.string.ach_marathon_desc, ConditionType.DURATION_OVER, 30),

    // 活动连续成就
    DAILY_DRIVER("daily_driver", R.string.ach_daily_driver_title, R.string.ach_daily_driver_desc, ConditionType.ACTIVITY_STREAK, 3),

    // 特别与挑战成就
    WEEKEND_WARRIOR("weekend_warrior", R.string.ach_weekend_warrior_title, R.string.ach_weekend_warrior_desc, ConditionType.WEEKEND_ACTIVITY, 0),
    MONTHLY_CHAMPION("monthly_champion", R.string.ach_monthly_champion_title, R.string.ach_monthly_champion_desc, ConditionType.MONTHLY_COUNT, 10),
    CHALLENGE_WINNER("challenge_winner", R.string.ach_challenge_winner_title, R.string.ach_challenge_winner_desc, ConditionType.CHALLENGE_COMPLETED, 1),
    CHALLENGE_MASTER("challenge_master", R.string.ach_challenge_master_title, R.string.ach_challenge_master_desc, ConditionType.CHALLENGE_COMPLETED, 5);

    val icon: ImageVector
        get() = when (this) {
            BEGINNER -> Icons.Rounded.Spa
            INTERMEDIATE -> Icons.Rounded.LocalFireDepartment
            ADVANCED -> Icons.Rounded.Bolt
            MASTER -> Icons.Rounded.FitnessCenter
            LEGEND -> Icons.Rounded.EmojiEvents
            COUNT_10 -> Icons.Rounded.EditNote
            COUNT_50 -> Icons.AutoMirrored.Rounded.Assignment
            COUNT_100 -> Icons.AutoMirrored.Rounded.FactCheck
            NIGHT_OWL -> Icons.Rounded.NightsStay
            MORNING_GLORY -> Icons.Rounded.WbSunny
            AFTERNOON_TEA -> Icons.Rounded.LocalCafe
            EVENING_RELAX -> Icons.Rounded.Nightlight
            SPEEDRUNNER -> Icons.Rounded.Speed
            MARATHON -> Icons.Rounded.Timer
            DAILY_DRIVER -> Icons.Rounded.CalendarMonth
            WEEKEND_WARRIOR -> Icons.Rounded.Weekend
            MONTHLY_CHAMPION -> Icons.Rounded.EmojiEvents
            CHALLENGE_WINNER -> Icons.Rounded.MilitaryTech
            CHALLENGE_MASTER -> Icons.Rounded.WorkspacePremium
        }

    enum class ConditionType {
        STREAK_DAYS,
        TOTAL_COUNT,
        TIME_WINDOW,
        DURATION_UNDER,
        DURATION_OVER,
        ACTIVITY_STREAK,
        WEEKEND_ACTIVITY,
        MONTHLY_COUNT,
        CHALLENGE_COMPLETED
    }

    companion object {
        fun fromId(id: String): AchievementDef? = entries.find { it.id == id }
    }
}
