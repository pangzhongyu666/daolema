package com.daolema.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.backup.CloudBackupManager
import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.export.ExportManager
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.domain.usecase.ExportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
    private val cloudBackupManager: CloudBackupManager,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) : ViewModel() {

    data class UiState(
        val darkMode: String = "system",
        val isAppLockEnabled: Boolean = false,
        val biometricEnabled: Boolean = false,
        val pinCode: String? = null,
        val autoLockTimeout: Int = 30,
        val isDailySummaryEnabled: Boolean = true,
        val isGoalWarningEnabled: Boolean = true,
        val isRiskAlertEnabled: Boolean = true,
        val userNickname: String = "�û�",
        val userAvatarUri: String? = null,
        val exportResult: String? = null,
        val importResult: String? = null,
        val isClearing: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.darkMode.collect { mode ->
                _uiState.update { it.copy(darkMode = mode) }
            }
        }
        viewModelScope.launch {
            prefs.isAppLockEnabled.collect { enabled ->
                _uiState.update { it.copy(isAppLockEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            prefs.pinCode.collect { pin ->
                _uiState.update { it.copy(pinCode = pin) }
            }
        }
        viewModelScope.launch {
            prefs.biometricEnabled.collect { enabled ->
                _uiState.update { it.copy(biometricEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            prefs.autoLockTimeout.collect { timeout ->
                _uiState.update { it.copy(autoLockTimeout = timeout) }
            }
        }
        viewModelScope.launch {
            prefs.isDailySummaryEnabled.collect { enabled ->
                _uiState.update { it.copy(isDailySummaryEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            prefs.isGoalWarningEnabled.collect { enabled ->
                _uiState.update { it.copy(isGoalWarningEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            prefs.isRiskAlertEnabled.collect { enabled ->
                _uiState.update { it.copy(isRiskAlertEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            prefs.userNickname.collect { nickname ->
                _uiState.update { it.copy(userNickname = nickname) }
            }
        }
        viewModelScope.launch {
            prefs.userAvatarUri.collect { uri ->
                _uiState.update { it.copy(userAvatarUri = uri) }
            }
        }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DARK_MODE, mode) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_APP_LOCK_ENABLED, enabled) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.BIOMETRIC_ENABLED, enabled) }
    }

    fun setPinCode(pin: String) {
        viewModelScope.launch { prefs.update(AppPreferences.PIN_CODE, pin) }
    }

    fun setAutoLockTimeout(timeout: Int) {
        viewModelScope.launch { prefs.update(AppPreferences.AUTO_LOCK_TIMEOUT, timeout) }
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

    fun setUserNickname(nickname: String) {
        viewModelScope.launch { prefs.update(AppPreferences.USER_NICKNAME, nickname) }
    }

    fun setUserAvatarUri(uri: String?) {
        viewModelScope.launch {
            if (uri != null) {
                prefs.update(AppPreferences.USER_AVATAR_URI, uri)
            }
        }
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
                _uiState.update { it.copy(exportResult = "�����ɹ�") }
            } catch (e: Exception) {
                _uiState.update { it.copy(exportResult = "����ʧ��: ${e.message}") }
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
                    val challenges = ExportManager.parseChallengesFromJson(content)

                    records.forEach { recordDao.insert(it) }
                    streaks.forEach { streakDao.insert(it) }
                    achievements.forEach { achievementDao.unlock(it) }
                    challenges.forEach { challengeDao.insert(it) }

                    _uiState.update {
                        it.copy(importResult = "�ɹ����� ${records.size} ����¼��${streaks.size} ��������¼��${achievements.size} ���ɾ͡�${challenges.size} ����ս")
                    }
                } else {
                    val records = ExportManager.importCsv(content)
                    records.forEach { recordDao.insert(it) }
                    _uiState.update { it.copy(importResult = "�ɹ����� ${records.size} ����¼") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(importResult = "����ʧ��: ${e.message}") }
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
                _uiState.update { it.copy(isClearing = false, exportResult = "���������") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isClearing = false, exportResult = "���ʧ��: ${e.message}") }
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
        } ?: throw Exception("�޷���ȡ�ļ�")
    }

    fun clearExportResult() = _uiState.update { it.copy(exportResult = null) }
    fun clearImportResult() = _uiState.update { it.copy(importResult = null) }
}
