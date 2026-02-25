package com.daolema.app.data.db.dao

import androidx.room.*
import com.daolema.app.data.db.entity.Challenge
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Insert
    suspend fun insert(challenge: Challenge): Long

    @Update
    suspend fun update(challenge: Challenge)

    @Query("SELECT * FROM challenges WHERE isActive = 1 LIMIT 1")
    fun getActiveFlow(): Flow<Challenge?>

    @Query("SELECT * FROM challenges WHERE isActive = 1 LIMIT 1")
    suspend fun getActive(): Challenge?

    @Query("SELECT * FROM challenges ORDER BY startTime DESC")
    fun getAllFlow(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges ORDER BY startTime DESC")
    suspend fun getAll(): List<Challenge>

    @Query("SELECT * FROM challenges ORDER BY startTime DESC")
    fun getAllSync(): List<Challenge>

    @Query("DELETE FROM challenges")
    suspend fun deleteAll()
}
