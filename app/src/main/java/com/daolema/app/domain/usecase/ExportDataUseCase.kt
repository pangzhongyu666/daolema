package com.daolema.app.domain.usecase

import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.export.ExportManager
import javax.inject.Inject

class ExportDataUseCase @Inject constructor(
    private val recordDao: RecordDao,
    private val streakDao: StreakDao,
    private val achievementDao: AchievementDao,
    private val challengeDao: ChallengeDao
) {
    suspend fun exportCsv(): String {
        val records = recordDao.getAll()
        return ExportManager.exportCsv(records)
    }

    suspend fun exportJson(): String {
        val records: List<Record> = recordDao.getAll()
        val streaks: List<StreakRecord> = streakDao.getAll()
        val achievements: List<Achievement> = achievementDao.getAll()
        val challenges: List<Challenge> = challengeDao.getAll()
        return ExportManager.exportJson(records, streaks, achievements, challenges)
    }

    suspend fun importCsv(csv: String): List<Record> {
        return ExportManager.importCsv(csv)
    }

    suspend fun importJson(json: String): ImportResult {
        return ExportManager.importJson(json)
    }
}

data class ImportResult(
    val recordsImported: Int,
    val streaksImported: Int,
    val achievementsImported: Int,
    val challengesImported: Int
)
