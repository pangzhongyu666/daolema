package com.daolema.app.data.db.dao

import androidx.room.*
import com.daolema.app.data.db.entity.Record
import kotlinx.coroutines.flow.Flow

data class HourCount(val hour: Int, val count: Int)
data class DayCount(val date: String, val count: Int)
data class WeekCount(val week: String, val count: Int)
data class MoodCount(val mood: Int, val count: Int)

@Dao
interface RecordDao {
    @Insert
    suspend fun insert(record: Record): Long

    @Update
    suspend fun update(record: Record)

    @Delete
    suspend fun delete(record: Record)

    @Query("SELECT * FROM records ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<Record>>

    @Query("SELECT * FROM records ORDER BY timestamp DESC")
    suspend fun getAll(): List<Record>

    @Query("SELECT * FROM records ORDER BY timestamp DESC")
    fun getAllSync(): List<Record>

    @Query("SELECT * FROM records WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    fun getByRange(start: Long, end: Long): Flow<List<Record>>

    @Query("SELECT * FROM records WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getByRangeList(start: Long, end: Long): List<Record>

    @Query("SELECT COUNT(*) FROM records WHERE timestamp BETWEEN :start AND :end")
    suspend fun countByRange(start: Long, end: Long): Int

    @Query("SELECT AVG(duration) FROM records WHERE duration IS NOT NULL")
    suspend fun avgDuration(): Float?

    @Query("SELECT * FROM records ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): Record?

    @Query("SELECT COUNT(*) FROM records")
    suspend fun totalCount(): Int

    @Query("SELECT * FROM records ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<Record>

    @Query("SELECT * FROM records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentFlow(limit: Int): Flow<List<Record>>

    // Hourly distribution for risk prediction and radar chart
    @Query("""
        SELECT CAST(strftime('%H', datetime(timestamp/1000, 'unixepoch', 'localtime')) AS INTEGER) AS hour, 
               COUNT(*) AS count 
        FROM records 
        GROUP BY hour
    """)
    suspend fun getHourlyDistribution(): List<HourCount>

    // Daily distribution for calendar heatmap
    @Query("""
        SELECT strftime('%Y-%m-%d', datetime(timestamp/1000, 'unixepoch', 'localtime')) AS date, 
               COUNT(*) AS count 
        FROM records 
        WHERE timestamp BETWEEN :start AND :end 
        GROUP BY date
    """)
    suspend fun getDailyDistribution(start: Long, end: Long): List<DayCount>

    // Weekly distribution for bar chart
    @Query("""
        SELECT strftime('%Y-%W', datetime(timestamp/1000, 'unixepoch', 'localtime')) AS week, 
               COUNT(*) AS count 
        FROM records 
        GROUP BY week 
        ORDER BY week DESC 
        LIMIT 12
    """)
    suspend fun getWeeklyDistribution(): List<WeekCount>

    // Day of week distribution for risk engine
    @Query("""
        SELECT CAST(strftime('%w', datetime(timestamp/1000, 'unixepoch', 'localtime')) AS INTEGER) AS hour, 
               COUNT(*) AS count 
        FROM records 
        GROUP BY hour
    """)
    suspend fun getDayOfWeekDistribution(): List<HourCount>

    // Search by note content
    @Query("SELECT * FROM records WHERE note LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    suspend fun searchByNote(query: String): List<Record>

    // Filter by tags
    @Query("SELECT * FROM records WHERE tags LIKE '%' || :tag || '%' ORDER BY timestamp DESC")
    suspend fun filterByTag(tag: String): List<Record>

    // Average mood
    @Query("SELECT AVG(mood) FROM records WHERE mood IS NOT NULL")
    suspend fun avgMood(): Float?

    // Mood distribution
    @Query("SELECT mood, COUNT(*) AS count FROM records WHERE mood IS NOT NULL GROUP BY mood ORDER BY mood")
    suspend fun getMoodDistribution(): List<MoodCount>

    @Query("DELETE FROM records")
    suspend fun deleteAll()
}
