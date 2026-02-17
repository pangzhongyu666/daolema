package com.daolema.app.domain.model

enum class AchievementDef(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String
) {
    FIRST_RECORD("FIRST_RECORD", "🌱", "初次记录", "添加了第一条记录"),
    STREAK_3("STREAK_3", "🔥", "三天自律", "连续禁欲达到 3 天"),
    STREAK_7("STREAK_7", "⚡", "一周大师", "连续禁欲达到 7 天"),
    STREAK_14("STREAK_14", "💪", "两周斗士", "连续禁欲达到 14 天"),
    STREAK_30("STREAK_30", "🏆", "钢铁意志", "连续禁欲达到 30 天"),
    STREAK_90("STREAK_90", "👑", "传奇禁欲", "连续禁欲达到 90 天"),
    COUNT_10("COUNT_10", "📝", "记录达人", "累计记录 10 次"),
    COUNT_50("COUNT_50", "📊", "数据控", "累计记录 50 次"),
    COUNT_100("COUNT_100", "💯", "百次记录", "累计记录 100 次"),
    GOAL_MET_WEEK("GOAL_MET_WEEK", "✅", "本周达标", "本周次数达到目标"),
    GOAL_MET_MONTH("GOAL_MET_MONTH", "🎯", "月度自控", "本月次数达到目标"),
    CHALLENGE_COMPLETE("CHALLENGE_COMPLETE", "🎖️", "挑战完成", "完成一次 Focus Challenge"),
    MOOD_LOGGER("MOOD_LOGGER", "😊", "心情记录者", "连续 7 次记录含心情"),
    EARLY_BIRD("EARLY_BIRD", "🌅", "早起之人", "5 次以上记录在 6:00-9:00"),
    NIGHT_OWL("NIGHT_OWL", "🦉", "夜猫子", "10 次以上记录在 23:00-2:00"),
    NOTE_TAKER("NOTE_TAKER", "📖", "日记达人", "累计写备注超过 500 字"),
    RELAPSE_WARRIOR("RELAPSE_WARRIOR", "💫", "浴火重生", "中断后重新开始并超越上次记录");

    companion object {
        fun fromId(id: String): AchievementDef? = entries.find { it.id == id }
    }
}
