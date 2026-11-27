package com.daolema.app.widget

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.updateAll
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class ZenWidgetSnapshot(
    val title: String,
    val streakDays: Int,
    val isActive: Boolean,
    val recent7DaysSteady: List<Boolean>, // 索引 0 = 6 天前 .. 索引 6 = 今天；true = 平稳无记录
    val isDarkPreference: String
)

object ZenWidgetSync {

    /**
     * 根据记录列表计算极简去敏感的 7 日节律位掩码（bit i = (6 - i) 天前是否有记录）
     * 并同步刷新全部已放置的 Glance 小组件。
     */
    fun computeRecent7DaysMask(records: List<Record>, today: LocalDate = LocalDate.now()): Int {
        val zone = ZoneId.systemDefault()
        var mask = 0
        for (record in records) {
            val date = Instant.ofEpochMilli(record.timestamp).atZone(zone).toLocalDate()
            val diff = ChronoUnit.DAYS.between(date, today).toInt()
            if (diff in 0..6) {
                val bitIndex = 6 - diff
                mask = mask or (1 shl bitIndex)
            }
        }
        return mask
    }

    fun decodeSteadyDays(mask: Int, snapshotDayStr: String?, today: LocalDate = LocalDate.now()): List<Boolean> {
        val shiftedMask = if (!snapshotDayStr.isNullOrBlank()) {
            val savedDay = runCatching { LocalDate.parse(snapshotDayStr) }.getOrNull()
            if (savedDay != null) {
                val delta = ChronoUnit.DAYS.between(savedDay, today).toInt().coerceAtLeast(0)
                if (delta >= 7) 0 else (mask shr delta)
            } else {
                mask
            }
        } else {
            mask
        }
        return List(7) { idx -> (shiftedMask and (1 shl idx)) == 0 }
    }

    suspend fun syncFromRecords(
        context: Context,
        prefs: AppPreferences,
        records: List<Record>
    ) {
        val today = LocalDate.now()
        val latestTs = records.maxOfOrNull { it.timestamp } ?: 0L
        val mask = computeRecent7DaysMask(records, today)
        prefs.updateWidgetSnapshot(
            lastRecordTimestamp = latestTs,
            hasRecords = records.isNotEmpty(),
            recent7DaysMask = mask,
            snapshotDay = today.toString()
        )
        refreshAllWidgets(context)
    }

    suspend fun refreshAllWidgets(context: Context) {
        runCatching { ZenRingWidget().updateAll(context) }
        runCatching { ZenRhythmWidget().updateAll(context) }
    }

    fun readSnapshot(rawPrefs: Preferences): ZenWidgetSnapshot {
        val title = rawPrefs[AppPreferences.WIDGET_TITLE]?.takeIf { it.isNotBlank() } ?: "清心"
        val hasRecords = rawPrefs[AppPreferences.WIDGET_HAS_RECORDS] ?: false
        val lastTs = rawPrefs[AppPreferences.WIDGET_LAST_RECORD_TS] ?: 0L
        val mask = rawPrefs[AppPreferences.WIDGET_RECENT_7D_MASK] ?: 0
        val dayStr = rawPrefs[AppPreferences.WIDGET_SNAPSHOT_DAY]
        val darkMode = rawPrefs[AppPreferences.IS_DARK_MODE] ?: "system"

        val streakDays = if (hasRecords && lastTs > 0L) {
            ((System.currentTimeMillis() - lastTs).coerceAtLeast(0L) / 86_400_000L).toInt()
        } else {
            0
        }

        return ZenWidgetSnapshot(
            title = title,
            streakDays = streakDays,
            isActive = hasRecords && lastTs > 0L,
            recent7DaysSteady = decodeSteadyDays(mask, dayStr),
            isDarkPreference = darkMode
        )
    }
}
