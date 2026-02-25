package com.daolema.app.backup

import android.content.Context
import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.export.ExportManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val recordDao: RecordDao,
    private val streakDao: StreakDao,
    private val challengeDao: ChallengeDao,
    private val achievementDao: AchievementDao
) {
    companion object {
        const val BACKUP_FOLDER_NAME = "DaoLeMa_Backup"
        const val BACKUP_FILE_NAME = "daolema_backup.json"
    }

    private val gson = Gson()

    fun isSignedIn(): Boolean = false

    suspend fun backupToCloud(): Result<String> = withContext(Dispatchers.IO) {
        Result.failure(Exception("云端备份功能暂未开放，请使用本地导出功能"))
    }

    suspend fun restoreFromCloud(): Result<String> = withContext(Dispatchers.IO) {
        Result.failure(Exception("云端恢复功能暂未开放，请使用本地导入功能"))
    }
}
