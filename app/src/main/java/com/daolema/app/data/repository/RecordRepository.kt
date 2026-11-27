package com.daolema.app.data.repository

import androidx.room.withTransaction
import com.daolema.app.data.db.AppDatabase
import com.daolema.app.data.db.dao.HourCount
import com.daolema.app.data.db.dao.MoodCount
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepository @Inject constructor(
    private val db: AppDatabase,
    private val recordDao: RecordDao,
    private val streakDao: StreakDao
) {
    fun getAllFlow(): Flow<List<Record>> = recordDao.getAllFlow()

    suspend fun getAll(): List<Record> = recordDao.getAll()

    suspend fun addRecord(record: Record): Long = db.withTransaction {
        val id = recordDao.insert(record)
        rebuildStreaksLocked()
        id
    }

    suspend fun addRecords(records: List<Record>) = db.withTransaction {
        records.forEach { recordDao.insert(it) }
        rebuildStreaksLocked()
    }

    suspend fun updateRecord(record: Record) {
        db.withTransaction {
            recordDao.update(record)
            rebuildStreaksLocked()
        }
    }

    suspend fun deleteRecord(record: Record) {
        db.withTransaction {
            recordDao.delete(record)
            rebuildStreaksLocked()
        }
    }

    suspend fun rebuildStreaks() {
        db.withTransaction {
            rebuildStreaksLocked()
        }
    }

    /**
     * Rebuilds the streaks table so it always matches the records.
     * Each record ends the previous streak and starts a new one, so adding
     * back-dated records or deleting records can no longer corrupt the data.
     * Must be called inside a [db.withTransaction] block.
     */
    private suspend fun rebuildStreaksLocked() {
        val records = recordDao.getAll().sortedBy { it.timestamp }
        streakDao.deleteAll()
        if (records.isEmpty()) return

        val zone = ZoneId.systemDefault()
        var previousStart = records.first().timestamp
        for (i in 1 until records.size) {
            val current = records[i].timestamp
            val days = ChronoUnit.DAYS.between(
                Instant.ofEpochMilli(previousStart).atZone(zone).toLocalDate(),
                Instant.ofEpochMilli(current).atZone(zone).toLocalDate()
            ).toInt().coerceAtLeast(0)
            streakDao.insert(
                StreakRecord(
                    startTime = previousStart,
                    endTime = current,
                    daysCount = days
                )
            )
            previousStart = current
        }
        // The streak that is still running (no end time yet)
        streakDao.insert(StreakRecord(startTime = previousStart, daysCount = 0))
    }

    suspend fun getLatest(): Record? = recordDao.getLatest()

    suspend fun getRecent(limit: Int = 5): List<Record> = recordDao.getRecent(limit)

    fun getRecentFlow(limit: Int = 5): Flow<List<Record>> = recordDao.getRecentFlow(limit)

    suspend fun totalCount(): Int = recordDao.totalCount()

    suspend fun countByRange(start: Long, end: Long): Int = recordDao.countByRange(start, end)

    suspend fun getByRangeList(start: Long, end: Long): List<Record> = recordDao.getByRangeList(start, end)

    fun getByRange(start: Long, end: Long): Flow<List<Record>> = recordDao.getByRange(start, end)

    suspend fun avgDuration(): Float? = recordDao.avgDuration()

    suspend fun avgMood(): Float? = recordDao.avgMood()

    suspend fun getMoodDistribution(): List<MoodCount> = recordDao.getMoodDistribution()

    suspend fun getHourlyDistribution(): List<HourCount> = recordDao.getHourlyDistribution()

    suspend fun getDailyDistribution(start: Long, end: Long) = recordDao.getDailyDistribution(start, end)

    suspend fun getWeeklyDistribution() = recordDao.getWeeklyDistribution()

    suspend fun getDayOfWeekDistribution(): List<HourCount> = recordDao.getDayOfWeekDistribution()

    suspend fun searchByNote(query: String): List<Record> = recordDao.searchByNote(query)

    suspend fun filterByTag(tag: String): List<Record> = recordDao.filterByTag(tag)

    suspend fun getCurrentStreakDays(): Int {
        val latest = recordDao.getLatest() ?: return 0
        val elapsed = (System.currentTimeMillis() - latest.timestamp).coerceAtLeast(0L)
        return (elapsed / 86400_000L).toInt()
    }

    suspend fun getLongestStreak(): Int = streakDao.getLongestDays() ?: 0

    suspend fun getPreviousStreak(): Int = streakDao.getPreviousStreakDays() ?: 0

    suspend fun getAllStreaks(): List<StreakRecord> = streakDao.getAll()

    fun getAllStreaksFlow(): Flow<List<StreakRecord>> = streakDao.getAllFlow()

    suspend fun countToday(): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return recordDao.countByRange(cal.timeInMillis, System.currentTimeMillis())
    }

    suspend fun countThisWeek(): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // 如果当前周几在 firstDayOfWeek 之前，Calendar 可能跳到下一周
            if (timeInMillis > System.currentTimeMillis()) {
                add(Calendar.WEEK_OF_YEAR, -1)
            }
        }
        return recordDao.countByRange(cal.timeInMillis, System.currentTimeMillis())
    }

    suspend fun countThisMonth(): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return recordDao.countByRange(cal.timeInMillis, System.currentTimeMillis())
    }
}
