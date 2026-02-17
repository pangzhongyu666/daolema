package com.daolema.app.data.repository

import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.entity.Challenge
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepository @Inject constructor(
    private val challengeDao: ChallengeDao
) {
    fun getActiveFlow(): Flow<Challenge?> = challengeDao.getActiveFlow()

    suspend fun getActive(): Challenge? = challengeDao.getActive()

    fun getAllFlow(): Flow<List<Challenge>> = challengeDao.getAllFlow()

    suspend fun getAll(): List<Challenge> = challengeDao.getAll()

    suspend fun insert(challenge: Challenge): Long = challengeDao.insert(challenge)

    suspend fun update(challenge: Challenge) = challengeDao.update(challenge)
}
