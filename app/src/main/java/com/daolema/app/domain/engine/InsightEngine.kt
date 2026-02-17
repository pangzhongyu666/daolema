package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.Insight
import com.daolema.app.domain.model.InsightLevel
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

object InsightEngine {

    fun generate(records: List<Record>): List<Insight> {
        if (records.isEmpty()) return emptyList()
        val insights = mutableListOf<Insight>()

        // 1. Peak activity hour
        val hourDist = records.groupBy { hourOf(it.timestamp) }
        val peakHour = hourDist.maxByOrNull { it.value.size }
        if (peakHour != null) {
            insights += Insight(
                "🕐", "最活跃时段",
                "${peakHour.key}:00–${peakHour.key + 1}:00，占总次数 ${percent(peakHour.value.size, records.size)}%",
                InsightLevel.INFO
            )
        }

        // 2. Weekday vs Weekend
        val weekdayCount = records.count { isWeekday(it.timestamp) }
        val weekendCount = records.size - weekdayCount
        if (weekdayCount > 0 && weekendCount > 0) {
            val ratio = (weekendCount / 2f) / (weekdayCount / 5f)
            val level = if (ratio > 2f) InsightLevel.WARNING else InsightLevel.INFO
            insights += Insight(
                "📅", "周末是工作日的 ${fmt1(ratio)} 倍",
                "周末每天平均 ${fmt1(weekendCount / 2f)} 次 vs 工作日 ${fmt1(weekdayCount / 5f)} 次",
                level
            )
        }

        // 3. Month-over-month trend
        val thisMonth = records.count { isThisMonth(it.timestamp) }
        val lastMonth = records.count { isLastMonth(it.timestamp) }
        if (lastMonth > 0) {
            val trend = (thisMonth - lastMonth).toFloat() / lastMonth * 100
            val emoji = if (trend < 0) "📉" else "📈"
            val level = when {
                trend < -10 -> InsightLevel.POSITIVE
                trend > 20 -> InsightLevel.WARNING
                else -> InsightLevel.INFO
            }
            insights += Insight(
                emoji, "本月趋势",
                "相比上月${if (trend < 0) "减少" else "增加"} ${fmt0(abs(trend))}%",
                level
            )
        }

        // 4. Interval stability score
        if (records.size >= 3) {
            val sorted = records.sortedByDescending { it.timestamp }
            val intervals = sorted.zipWithNext { a, b -> (a.timestamp - b.timestamp) / 3600_000f }
            if (intervals.isNotEmpty()) {
                val mean = intervals.average().toFloat()
                if (mean > 0) {
                    val stdDev = sqrt(intervals.map { (it - mean).pow(2) }.average()).toFloat()
                    val score = (100 - (stdDev / mean * 100).coerceAtMost(100f)).toInt().coerceAtLeast(0)
                    insights += Insight("📐", "行为稳定性评分", "$score / 100", InsightLevel.INFO)
                }
            }
        }

        // 5. Mood correlation
        val moodRecords = records.filter { it.mood != null }
        if (moodRecords.size >= 5) {
            val avgMood = moodRecords.map { it.mood!! }.average()
            val level = if (avgMood >= 3.5) InsightLevel.POSITIVE else InsightLevel.WARNING
            insights += Insight("😊", "平均心情评分", "${fmt1(avgMood.toFloat())} / 5.0", level)
        }

        // 6. Total records milestone
        val total = records.size
        val milestone = when {
            total >= 100 -> "💯 已达成百次记录里程碑！"
            total >= 50 -> "📊 已积累 ${total} 条数据，继续加油！"
            total >= 10 -> "📝 累计记录 ${total} 次"
            else -> null
        }
        if (milestone != null) {
            insights += Insight("🏅", "记录里程碑", milestone, InsightLevel.POSITIVE)
        }

        return insights
    }

    private fun hourOf(timestamp: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    private fun isWeekday(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return dow != Calendar.SATURDAY && dow != Calendar.SUNDAY
    }

    private fun isThisMonth(timestamp: Long): Boolean {
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
               cal.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }

    private fun isLastMonth(timestamp: Long): Boolean {
        val now = Calendar.getInstance()
        now.add(Calendar.MONTH, -1)
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
               cal.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }

    private fun percent(part: Int, total: Int): Int = if (total > 0) (part * 100 / total) else 0
    private fun fmt1(v: Float): String = "%.1f".format(v)
    private fun fmt0(v: Float): String = "%.0f".format(v)
}
