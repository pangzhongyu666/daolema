package com.daolema.app.data.repository

import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.entity.Achievement
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepository @Inject constructor(
    private val achievementDao: AchievementDao
) {
    fun getAllFlow(): Flow<List<Achievement>> = achievementDao.getAllFlow()

    suspend fun getUnlockedIds(): List<String> = achievementDao.getUnlockedIds()

    suspend fun unlock(achievement: Achievement) = achievementDao.unlock(achievement)

    suspend fun markNotified(id: String) = achievementDao.markNotified(id)

    suspend fun getUnnotified(): List<Achievement> = achievementDao.getUnnotified()
}
