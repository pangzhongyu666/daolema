package com.daolema.app.data.db.dao

import androidx.room.*
import com.daolema.app.data.db.entity.Goal
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal)

    @Query("SELECT * FROM goals WHERE isActive = 1")
    fun getActiveGoals(): Flow<List<Goal>>

    @Query("UPDATE goals SET isActive = 0 WHERE id = :id")
    suspend fun deactivate(id: Long)

    @Query("UPDATE goals SET isActive = 0 WHERE type = :type AND isActive = 1")
    suspend fun deactivateByType(type: String)

    @Query("SELECT * FROM goals")
    suspend fun getAll(): List<Goal>

    @Query("DELETE FROM goals")
    suspend fun deleteAll()
}
