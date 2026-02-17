package com.daolema.app.domain.usecase

import com.daolema.app.data.export.ExportManager
import com.daolema.app.data.repository.AchievementRepository
import com.daolema.app.data.repository.RecordRepository
import javax.inject.Inject

class ExportDataUseCase @Inject constructor(
    private val recordRepo: RecordRepository,
    private val achievementRepo: AchievementRepository
) {
    suspend fun exportCsv(): String {
        val records = recordRepo.getAll()
        return ExportManager.exportCsv(records)
    }

    suspend fun exportJson(): String {
        val records = recordRepo.getAll()
        val streaks = recordRepo.getAllStreaks()
        val achievements = achievementRepo.getUnlockedIds().map {
            com.daolema.app.data.db.entity.Achievement(it, 0L, true)
        }
        return ExportManager.exportJson(records, streaks, achievements)
    }

    fun importCsv(csv: String) = ExportManager.importCsv(csv)
}
