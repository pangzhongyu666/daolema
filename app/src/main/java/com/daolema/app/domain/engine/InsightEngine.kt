package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.Insight
import com.daolema.app.domain.model.InsightLevel
import com.daolema.app.domain.model.TagStat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

object InsightEngine {

    fun analyzeTags(records: List<Record>): List<TagStat> {
        if (records.isEmpty()) return emptyList()
        val counts = mutableMapOf<String, Int>()
        val moodSums = mutableMapOf<String, Int>()
        val moodCounts = mutableMapOf<String, Int>()
        var taggedRecords = 0

        for (r in records) {
            val tags = r.tags
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.distinct()
                ?: emptyList()
            if (tags.isEmpty()) continue
            taggedRecords++
            for (tag in tags) {
                counts[tag] = (counts[tag] ?: 0) + 1
                r.mood?.let { m ->
                    moodSums[tag] = (moodSums[tag] ?: 0) + m
                    moodCounts[tag] = (moodCounts[tag] ?: 0) + 1
                }
            }
        }

        if (taggedRecords == 0) return emptyList()
        return counts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { (tag, count) ->
                val mc = moodCounts[tag] ?: 0
                val avg = if (mc > 0) (moodSums[tag] ?: 0).toFloat() / mc else null
                TagStat(
                    tag = tag,
                    count = count,
                    sharePercent = percent(count, taggedRecords),
                    avgMood = avg,
                    moodCount = mc
                )
            }
    }

    fun generate(records: List<Record>): List<Insight> {
        if (records.isEmpty()) return emptyList()
        val insights = mutableListOf<Insight>()

        val now = Calendar.getInstance()
        val thisYear = now.get(Calendar.YEAR)
        val thisMonthIndex = now.get(Calendar.MONTH)
        val lastMonthCal = (now.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val lastYear = lastMonthCal.get(Calendar.YEAR)
        val lastMonthIndex = lastMonthCal.get(Calendar.MONTH)

        val cal = Calendar.getInstance()
        val hourCounts = IntArray(24)
        var weekdayCount = 0
        var weekendCount = 0
        var thisMonthCount = 0
        var lastMonthCount = 0
        var moodSum = 0
        var moodCount = 0

        for (r in records) {
            cal.timeInMillis = r.timestamp
            hourCounts[cal.get(Calendar.HOUR_OF_DAY)]++

            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                weekendCount++
            } else {
                weekdayCount++
            }

            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH)
            if (y == thisYear && m == thisMonthIndex) thisMonthCount++
            if (y == lastYear && m == lastMonthIndex) lastMonthCount++

            r.mood?.let {
                moodSum += it
                moodCount++
            }
        }

        // 1. 高频活跃时段
        var peakHour = 0
        var peakCount = 0
        for (h in 0..23) {
            if (hourCounts[h] > peakCount) {
                peakCount = hourCounts[h]
                peakHour = h
            }
        }
        if (peakCount > 0) {
            val endHour = (peakHour + 1) % 24
            insights += Insight(
                emoji = "clock",
                title = "高发时段",
                description = "${String.format(Locale.getDefault(), "%02d:00–%02d:00", peakHour, endHour)} · 占 ${percent(peakCount, records.size)}%",
                level = InsightLevel.INFO
            )
        }

        // 2. 周末 vs 平日效应
        if (weekdayCount > 0 && weekendCount > 0) {
            val weekendPerDay = weekendCount / 2f
            val weekdayPerDay = weekdayCount / 5f
            val ratio = weekendPerDay / weekdayPerDay
            val level = if (ratio > 1.8f) InsightLevel.WARNING else InsightLevel.INFO
            insights += Insight(
                emoji = "calendar",
                title = "周末对比",
                description = if (ratio > 1.25f) {
                    "周末约为平日的 ${fmt1(ratio)} 倍，建议多安排户外或运动"
                } else {
                    "周末与平日节奏接近，分布平稳"
                },
                level = level
            )
        }

        // 3. 月度趋势
        if (lastMonthCount > 0) {
            val trend = (thisMonthCount - lastMonthCount).toFloat() / lastMonthCount * 100f
            val level = when {
                trend <= -10f -> InsightLevel.POSITIVE
                trend >= 20f -> InsightLevel.WARNING
                else -> InsightLevel.INFO
            }
            val desc = when {
                abs(trend) < 1f -> "本月与上月持平"
                trend < 0f -> "较上月减少 ${fmt0(abs(trend))}%，节奏正在好转"
                else -> "较上月增加 ${fmt0(trend)}%，留意作息与压力"
            }
            insights += Insight(
                emoji = if (trend <= 0f) "trend_down" else "trend_up",
                title = "月度变化",
                description = desc,
                level = level
            )
        }

        // 4. 间隔规律性
        if (records.size >= 3) {
            val sorted = records.sortedByDescending { it.timestamp }
            val intervals = sorted.zipWithNext { a, b -> (a.timestamp - b.timestamp) / 3600_000f }
                .filter { it >= 0f }
            if (intervals.isNotEmpty()) {
                val mean = intervals.average().toFloat()
                if (mean > 0f) {
                    val stdDev = sqrt(intervals.map { (it - mean).pow(2) }.average()).toFloat()
                    val score = (100 - (stdDev / mean * 100).coerceAtMost(100f)).toInt().coerceAtLeast(0)
                    insights += Insight(
                        emoji = "rhythm",
                        title = "节律稳定度",
                        description = "$score / 100 · 平均间隔 ${fmt1(mean / 24f)} 天",
                        level = InsightLevel.INFO
                    )
                }
            }
        }

        // 5. 情绪状态
        val overallAvgMood = if (moodCount >= 3) moodSum.toFloat() / moodCount else null
        if (overallAvgMood != null) {
            val level = if (overallAvgMood >= 3.5f) InsightLevel.POSITIVE else InsightLevel.WARNING
            insights += Insight(
                emoji = "mood",
                title = "情绪均值",
                description = "${fmt1(overallAvgMood)} / 5.0 · 共 $moodCount 条",
                level = level
            )
        }

        // 6. 诱因标签归因与情绪关联
        val tagStats = analyzeTags(records)
        val topTag = tagStats.firstOrNull()
        if (topTag != null && topTag.count >= 2) {
            val lowMoodTag = tagStats
                .filter { it.moodCount >= 2 && it.avgMood != null }
                .minByOrNull { it.avgMood!! }

            val moodNote = if (lowMoodTag != null && overallAvgMood != null && lowMoodTag.avgMood!! <= overallAvgMood - 0.5f) {
                "；「${lowMoodTag.tag}」心情偏低（${fmt1(lowMoodTag.avgMood)}）"
            } else if (topTag.avgMood != null) {
                " · 均分 ${fmt1(topTag.avgMood)}"
            } else {
                ""
            }

            val level = if (lowMoodTag != null && overallAvgMood != null && lowMoodTag.avgMood!! <= overallAvgMood - 0.5f) {
                InsightLevel.WARNING
            } else {
                InsightLevel.INFO
            }

            insights += Insight(
                emoji = "tag",
                title = "高频诱因",
                description = "「${topTag.tag}」${topTag.count} 次（${topTag.sharePercent}%）$moodNote",
                level = level
            )
        }

        return insights
    }

    private fun percent(part: Int, total: Int): Int = if (total > 0) (part * 100 / total) else 0
    private fun fmt1(v: Float): String = String.format(Locale.getDefault(), "%.1f", v)
    private fun fmt0(v: Float): String = String.format(Locale.getDefault(), "%.0f", v)
}
