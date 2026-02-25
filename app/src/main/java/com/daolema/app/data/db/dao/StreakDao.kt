package com.daolema.app.data.db.dao

import androidx.room.*
import com.daolema.app.data.db.entity.StreakRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {
    @Insert
    suspend fun insert(streak: StreakRecord): Long

    @Update
    suspend fun update(streak: StreakRecord)

    @Query("SELECT * FROM streaks ORDER BY startTime DESC")
    fun getAllFlow(): Flow<List<StreakRecord>>

    @Query("SELECT * FROM streaks ORDER BY startTime DESC")
    suspend fun getAll(): List<StreakRecord>

    @Query("SELECT * FROM streaks ORDER BY startTime DESC")
    fun getAllSync(): List<StreakRecord>

    @Query("SELECT * FROM streaks WHERE endTime IS NULL LIMIT 1")
    suspend fun getActive(): StreakRecord?

    @Query("SELECT * FROM streaks WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun getLatestSync(): StreakRecord?

    @Query("SELECT MAX(daysCount) FROM streaks")
    suspend fun getLongestDays(): Int?

    @Query("SELECT daysCount FROM streaks WHERE endTime IS NOT NULL ORDER BY endTime DESC LIMIT 1")
    suspend fun getPreviousStreakDays(): Int?

    @Query("DELETE FROM streaks")
    suspend fun deleteAll()
}
