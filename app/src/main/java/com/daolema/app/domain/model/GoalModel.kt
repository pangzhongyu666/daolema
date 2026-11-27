package com.daolema.app.domain.model

import com.daolema.app.data.db.entity.Goal

enum class GoalType(
    val key: String,
    val title: String,
    val unit: String,
    val description: String,
    val presetValues: List<Int>,
    val range: IntRange
) {
    WEEKLY_LIMIT(
        key = "weekly_limit",
        title = "每周上限",
        unit = "次/周",
        description = "控制每周频次，循序渐进",
        presetValues = listOf(1, 2, 3, 4, 5),
        range = 1..21
    ),
    MONTHLY_LIMIT(
        key = "monthly_limit",
        title = "每月上限",
        unit = "次/月",
        description = "把握月度整体节律",
        presetValues = listOf(2, 4, 6, 8, 12),
        range = 1..60
    ),
    MIN_INTERVAL_DAYS(
        key = "min_interval_days",
        title = "最小间隔",
        unit = "天",
        description = "两次记录间的期望间隔",
        presetValues = listOf(2, 3, 5, 7, 14),
        range = 1..90
    );

    companion object {
        fun fromKey(key: String): GoalType? = entries.find { it.key == key }
    }
}

data class GoalProgress(
    val goal: Goal,
    val type: GoalType,
    val currentValue: Int,
    val targetValue: Int,
    val progressFraction: Float,
    val isWithinPlan: Boolean,
    val statusText: String
)

object GoalEvaluator {
    fun evaluate(
        goals: List<Goal>,
        weekCount: Int,
        monthCount: Int,
        currentStreakDays: Int,
        hasRecords: Boolean
    ): List<GoalProgress> {
        return goals.mapNotNull { goal ->
            val type = GoalType.fromKey(goal.type) ?: return@mapNotNull null
            val target = goal.value.coerceAtLeast(1)
            when (type) {
                GoalType.WEEKLY_LIMIT -> {
                    val within = weekCount <= target
                    val remaining = (target - weekCount).coerceAtLeast(0)
                    val status = when {
                        weekCount == 0 -> "本周 0/$target · 剩余 $target 次"
                        within && remaining > 0 -> "本周 $weekCount/$target · 余 $remaining 次"
                        within -> "本周 $weekCount/$target · 已达上限"
                        else -> "本周 $weekCount/$target · 超出 ${weekCount - target} 次"
                    }
                    GoalProgress(
                        goal = goal,
                        type = type,
                        currentValue = weekCount,
                        targetValue = target,
                        progressFraction = (weekCount.toFloat() / target).coerceIn(0f, 1f),
                        isWithinPlan = within,
                        statusText = status
                    )
                }
                GoalType.MONTHLY_LIMIT -> {
                    val within = monthCount <= target
                    val remaining = (target - monthCount).coerceAtLeast(0)
                    val status = when {
                        monthCount == 0 -> "本月 0/$target · 剩余 $target 次"
                        within && remaining > 0 -> "本月 $monthCount/$target · 余 $remaining 次"
                        within -> "本月 $monthCount/$target · 已达上限"
                        else -> "本月 $monthCount/$target · 超出 ${monthCount - target} 次"
                    }
                    GoalProgress(
                        goal = goal,
                        type = type,
                        currentValue = monthCount,
                        targetValue = target,
                        progressFraction = (monthCount.toFloat() / target).coerceIn(0f, 1f),
                        isWithinPlan = within,
                        statusText = status
                    )
                }
                GoalType.MIN_INTERVAL_DAYS -> {
                    if (!hasRecords) {
                        GoalProgress(
                            goal = goal,
                            type = type,
                            currentValue = 0,
                            targetValue = target,
                            progressFraction = 0f,
                            isWithinPlan = true,
                            statusText = "目标 ≥ $target 天 · 待计时"
                        )
                    } else {
                        val reached = currentStreakDays >= target
                        val remain = (target - currentStreakDays).coerceAtLeast(0)
                        val status = if (reached) {
                            "已隔 $currentStreakDays 天 · 已达标"
                        } else {
                            "已隔 $currentStreakDays/$target 天 · 差 $remain 天"
                        }
                        GoalProgress(
                            goal = goal,
                            type = type,
                            currentValue = currentStreakDays,
                            targetValue = target,
                            progressFraction = (currentStreakDays.toFloat() / target).coerceIn(0f, 1f),
                            isWithinPlan = reached,
                            statusText = status
                        )
                    }
                }
            }
        }.sortedBy { it.type.ordinal }
    }
}
