package com.daolema.app.domain.usecase

import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.repository.AchievementRepository
import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.AchievementEngine
import com.daolema.app.domain.model.AchievementDef
import javax.inject.Inject

class CheckAchievementsUseCase @Inject constructor(
    private val recordRepo: RecordRepository,
    private val achievementRepo: AchievementRepository,
    private val challengeRepo: ChallengeRepository
) {
    suspend operator fun invoke(): List<AchievementDef> {
        val records = recordRepo.getAll()
        val streak = recordRepo.getCurrentStreakDays()
        val completedChallenges = challengeRepo.getAll().count { it.isCompleted }
        val unlockedIds = achievementRepo.getUnlockedIds().toSet()
        val newlyUnlocked = mutableListOf<AchievementDef>()

        AchievementEngine.check(records, streak, completedChallenges).forEach { def ->
            if (def.id !in unlockedIds) {
                achievementRepo.unlock(Achievement(def.id, System.currentTimeMillis()))
                newlyUnlocked += def
            }
        }
        return newlyUnlocked
    }
}
