package com.daolema.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.export.ExportManager
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.domain.usecase.ExportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: AppPreferences,
    private val exportDataUseCase: ExportDataUseCase,
    private val recordDao: RecordDao,
    private val streakDao: StreakDao,
    private val challengeDao: ChallengeDao,
    private val achievementDao: AchievementDao,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) : ViewModel() {

    data class UiState(
        val darkMode: String = "dark",
        val isDailySummaryEnabled: Boolean = true,
        val isGoalWarningEnabled: Boolean = true,
        val isRiskAlertEnabled: Boolean = true,
        val exportResult: String? = null,
        val importResult: String? = null,
        val isClearing: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefs.darkMode,
                prefs.isDailySummaryEnabled,
                prefs.isGoalWarningEnabled,
                prefs.isRiskAlertEnabled
            ) { dark, daily, goalWarning, riskAlert ->
                UiState(
                    darkMode = dark,
                    isDailySummaryEnabled = daily,
                    isGoalWarningEnabled = goalWarning,
                    isRiskAlertEnabled = riskAlert
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DARK_MODE, mode) }
    }

    fun setDailySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DAILY_SUMMARY_ENABLED, enabled) }
    }

    fun setGoalWarningEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_GOAL_WARNING_ENABLED, enabled) }
    }

    fun setRiskAlertEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_RISK_ALERT_ENABLED, enabled) }
    }

    fun exportData(uri: Uri, format: String) {
        viewModelScope.launch {
            try {
                val data = if (format.equals("csv", ignoreCase = true)) {
                    exportDataUseCase.exportCsv()
                } else {
                    exportDataUseCase.exportJson()
                }
                writeUri(uri, data)
                _uiState.update { it.copy(exportResult = "导出成功") }
            } catch (e: Exception) {
                _uiState.update { it.copy(exportResult = "导出失败: ${e.message}") }
            }
        }
    }

    fun importData(uri: Uri) {
        viewModelScope.launch {
            try {
                val content = readUri(uri)
                val isJson = content.trim().startsWith("{")
                
                if (isJson) {
                    val records = ExportManager.parseRecordsFromJson(content)
                    val streaks = ExportManager.parseStreaksFromJson(content)
                    val achievements = ExportManager.parseAchievementsFromJson(content)
                    
                    records.forEach { recordDao.insert(it) }
                    streaks.forEach { streakDao.insert(it) }
                    achievements.forEach { achievementDao.unlock(it) }
                    
                    _uiState.update { it.copy(importResult = "成功导入 ${records.size} 条记录、${streaks.size} 条连续记录、${achievements.size} 个成就") }
                } else {
                    val records = ExportManager.importCsv(content)
                    records.forEach { recordDao.insert(it) }
                    _uiState.update { it.copy(importResult = "成功导入 ${records.size} 条记录") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(importResult = "导入失败: ${e.message}") }
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearing = true) }
            try {
                recordDao.deleteAll()
                streakDao.deleteAll()
                challengeDao.deleteAll()
                achievementDao.deleteAll()
                _uiState.update { it.copy(isClearing = false, exportResult = "数据已清除") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isClearing = false, exportResult = "清除失败: ${e.message}") }
            }
        }
    }

    private fun writeUri(uri: Uri, data: String) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(data.toByteArray(Charsets.UTF_8))
        }
    }

    private fun readUri(uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw Exception("无法读取文件")
    }

    fun clearExportResult() = _uiState.update { it.copy(exportResult = null) }
    fun clearImportResult() = _uiState.update { it.copy(importResult = null) }
}
