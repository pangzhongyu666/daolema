package com.daolema.app.data.repository

import com.daolema.app.data.db.dao.GoalDao
import com.daolema.app.data.db.entity.Goal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val goalDao: GoalDao
) {
    fun getActiveGoals(): Flow<List<Goal>> = goalDao.getActiveGoals()

    suspend fun insert(goal: Goal) = goalDao.insert(goal)

    suspend fun upsertActiveGoal(type: String, value: Int) {
        goalDao.deactivateByType(type)
        goalDao.insert(Goal(type = type, value = value, isActive = true))
    }

    suspend fun deactivate(id: Long) = goalDao.deactivate(id)

    suspend fun getAll(): List<Goal> = goalDao.getAll()

    suspend fun deleteAll() = goalDao.deleteAll()
}
