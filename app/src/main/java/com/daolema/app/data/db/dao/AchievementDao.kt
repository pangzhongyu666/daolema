package com.daolema.app.data.db.dao

import androidx.room.*
import com.daolema.app.data.db.entity.Achievement
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlock(achievement: Achievement)

    @Query("SELECT * FROM achievements")
    fun getAllFlow(): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements")
    suspend fun getAll(): List<Achievement>

    @Query("SELECT * FROM achievements")
    fun getAllSync(): List<Achievement>

    @Query("SELECT id FROM achievements")
    suspend fun getUnlockedIds(): List<String>

    @Query("UPDATE achievements SET notified = 1 WHERE id = :id")
    suspend fun markNotified(id: String)

    @Query("SELECT * FROM achievements WHERE notified = 0")
    suspend fun getUnnotified(): List<Achievement>

    @Query("DELETE FROM achievements")
    suspend fun deleteAll()
}
