package com.daolema.app.data.repository

import com.daolema.app.data.db.dao.HourCount
import com.daolema.app.data.db.dao.MoodCount
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepository @Inject constructor(
    private val recordDao: RecordDao,
    private val streakDao: StreakDao
) {
    fun getAllFlow(): Flow<List<Record>> = recordDao.getAllFlow()

    suspend fun getAll(): List<Record> = recordDao.getAll()

    suspend fun addRecord(record: Record): Long {
        val id = recordDao.insert(record)
        // End any active streak when a new record is added
        val activeStreak = streakDao.getActive()
        if (activeStreak != null) {
            val days = ((record.timestamp - activeStreak.startTime) / 86400_000).toInt()
            streakDao.update(activeStreak.copy(endTime = record.timestamp, daysCount = days))
        }
        // Start a new streak
        streakDao.insert(StreakRecord(startTime = record.timestamp, daysCount = 0))
        return id
    }

    suspend fun updateRecord(record: Record) = recordDao.update(record)

    suspend fun deleteRecord(record: Record) = recordDao.delete(record)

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
        val elapsed = System.currentTimeMillis() - latest.timestamp
        return (elapsed / 86400_000).toInt()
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
