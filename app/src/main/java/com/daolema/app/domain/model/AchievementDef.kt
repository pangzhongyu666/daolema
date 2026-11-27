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
    FIRST_BLOOD("first_blood", R.string.ach_first_blood_title, R.string.ach_first_blood_desc, ConditionType.TOTAL_COUNT, 1),
    COUNT_10("count_10", R.string.ach_count_10_title, R.string.ach_count_10_desc, ConditionType.TOTAL_COUNT, 10),
    COUNT_50("count_50", R.string.ach_count_50_title, R.string.ach_count_50_desc, ConditionType.TOTAL_COUNT, 50),
    COUNT_100("count_100", R.string.ach_count_100_title, R.string.ach_count_100_desc, ConditionType.TOTAL_COUNT, 100),

    // 时段成就
    MIDNIGHT_BELL("midnight_bell", R.string.ach_midnight_bell_title, R.string.ach_midnight_bell_desc, ConditionType.TIME_WINDOW, 0),
    NIGHT_OWL("night_owl", R.string.ach_night_owl_title, R.string.ach_night_owl_desc, ConditionType.TIME_WINDOW, 0),
    MORNING_GLORY("morning_glory", R.string.ach_morning_glory_title, R.string.ach_morning_glory_desc, ConditionType.TIME_WINDOW, 5),
    AFTERNOON_TEA("afternoon_tea", R.string.ach_afternoon_tea_title, R.string.ach_afternoon_tea_desc, ConditionType.TIME_WINDOW, 14),
    EVENING_RELAX("evening_relax", R.string.ach_evening_relax_title, R.string.ach_evening_relax_desc, ConditionType.TIME_WINDOW, 18),
    ALL_DAY_COLLECTOR("all_day_collector", R.string.ach_all_day_collector_title, R.string.ach_all_day_collector_desc, ConditionType.TIME_WINDOW, 4),

    // 时长成就
    SPEEDRUNNER("speedrunner", R.string.ach_speedrunner_title, R.string.ach_speedrunner_desc, ConditionType.DURATION_UNDER, 5),
    MARATHON("marathon", R.string.ach_marathon_title, R.string.ach_marathon_desc, ConditionType.DURATION_OVER, 30),

    // 趣味频率与连续成就
    DOUBLE_TAP("double_tap", R.string.ach_double_tap_title, R.string.ach_double_tap_desc, ConditionType.DAILY_COUNT, 2),
    HAT_TRICK("hat_trick", R.string.ach_hat_trick_title, R.string.ach_hat_trick_desc, ConditionType.DAILY_COUNT, 3),
    DAILY_DRIVER("daily_driver", R.string.ach_daily_driver_title, R.string.ach_daily_driver_desc, ConditionType.ACTIVITY_STREAK, 3),
    SEVEN_DAY_ACT("seven_day_act", R.string.ach_seven_day_streak_act_title, R.string.ach_seven_day_streak_act_desc, ConditionType.ACTIVITY_STREAK, 7),
    MONDAY_BLUES("monday_blues", R.string.ach_monday_blues_title, R.string.ach_monday_blues_desc, ConditionType.SPECIAL_EVENT, 0),
    WEEKEND_WARRIOR("weekend_warrior", R.string.ach_weekend_warrior_title, R.string.ach_weekend_warrior_desc, ConditionType.WEEKEND_ACTIVITY, 0),
    MONTHLY_CHAMPION("monthly_champion", R.string.ach_monthly_champion_title, R.string.ach_monthly_champion_desc, ConditionType.MONTHLY_COUNT, 10),

    // 场景、情绪与写作趣味成就
    SHOWER_THINKER("shower_thinker", R.string.ach_shower_thinker_title, R.string.ach_shower_thinker_desc, ConditionType.TAG_BASED, 1),
    TAG_COLLECTOR("tag_collector", R.string.ach_tag_collector_title, R.string.ach_tag_collector_desc, ConditionType.TAG_BASED, 5),
    ZEN_WEEK("zen_week", R.string.ach_zen_week_title, R.string.ach_zen_week_desc, ConditionType.SPECIAL_EVENT, 5),
    MOOD_JOURNALIST("mood_journalist", R.string.ach_mood_journalist_title, R.string.ach_mood_journalist_desc, ConditionType.SPECIAL_EVENT, 10),
    WRITER("writer", R.string.ach_writer_title, R.string.ach_writer_desc, ConditionType.SPECIAL_EVENT, 10),

    // 挑战成就
    CHALLENGE_WINNER("challenge_winner", R.string.ach_challenge_winner_title, R.string.ach_challenge_winner_desc, ConditionType.CHALLENGE_COMPLETED, 1),
    CHALLENGE_MASTER("challenge_master", R.string.ach_challenge_master_title, R.string.ach_challenge_master_desc, ConditionType.CHALLENGE_COMPLETED, 5);

    val icon: ImageVector
        get() = when (this) {
            BEGINNER -> Icons.Rounded.Spa
            INTERMEDIATE -> Icons.Rounded.LocalFireDepartment
            ADVANCED -> Icons.Rounded.Bolt
            MASTER -> Icons.Rounded.FitnessCenter
            LEGEND -> Icons.Rounded.EmojiEvents
            FIRST_BLOOD -> Icons.Rounded.Flag
            COUNT_10 -> Icons.Rounded.EditNote
            COUNT_50 -> Icons.AutoMirrored.Rounded.Assignment
            COUNT_100 -> Icons.AutoMirrored.Rounded.FactCheck
            MIDNIGHT_BELL -> Icons.Rounded.Bedtime
            NIGHT_OWL -> Icons.Rounded.NightsStay
            MORNING_GLORY -> Icons.Rounded.WbSunny
            AFTERNOON_TEA -> Icons.Rounded.LocalCafe
            EVENING_RELAX -> Icons.Rounded.Nightlight
            ALL_DAY_COLLECTOR -> Icons.Rounded.Public
            SPEEDRUNNER -> Icons.Rounded.Speed
            MARATHON -> Icons.Rounded.Timer
            DOUBLE_TAP -> Icons.Rounded.LooksTwo
            HAT_TRICK -> Icons.Rounded.AutoAwesome
            DAILY_DRIVER -> Icons.Rounded.CalendarMonth
            SEVEN_DAY_ACT -> Icons.Rounded.DateRange
            MONDAY_BLUES -> Icons.Rounded.WorkOutline
            WEEKEND_WARRIOR -> Icons.Rounded.Weekend
            MONTHLY_CHAMPION -> Icons.Rounded.EmojiEvents
            SHOWER_THINKER -> Icons.Rounded.Shower
            TAG_COLLECTOR -> Icons.Rounded.Sell
            ZEN_WEEK -> Icons.Rounded.SentimentVerySatisfied
            MOOD_JOURNALIST -> Icons.Rounded.Psychology
            WRITER -> Icons.Rounded.Create
            CHALLENGE_WINNER -> Icons.Rounded.MilitaryTech
            CHALLENGE_MASTER -> Icons.Rounded.WorkspacePremium
        }

    enum class ConditionType {
        STREAK_DAYS,
        TOTAL_COUNT,
        TIME_WINDOW,
        DURATION_UNDER,
        DURATION_OVER,
        DAILY_COUNT,
        ACTIVITY_STREAK,
        WEEKEND_ACTIVITY,
        MONTHLY_COUNT,
        TAG_BASED,
        SPECIAL_EVENT,
        CHALLENGE_COMPLETED
    }

    companion object {
        fun fromId(id: String): AchievementDef? = entries.find { it.id == id }
    }
}
