package com.daolema.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.daolema.app.data.db.AppDatabase
import com.daolema.app.data.db.dao.AchievementDao
import com.daolema.app.data.db.dao.ChallengeDao
import com.daolema.app.data.db.dao.GoalDao
import com.daolema.app.data.db.dao.RecordDao
import com.daolema.app.data.db.dao.StreakDao
import com.daolema.app.data.export.ExportManager
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.usecase.ExportDataUseCase
import com.daolema.app.security.StealthManager
import com.daolema.app.security.StealthPreset
import com.daolema.app.widget.ZenWidgetSync
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: AppPreferences,
    private val exportDataUseCase: ExportDataUseCase,
    private val db: AppDatabase,
    private val recordRepo: RecordRepository,
    private val recordDao: RecordDao,
    private val streakDao: StreakDao,
    private val challengeDao: ChallengeDao,
    private val achievementDao: AchievementDao,
    private val goalDao: GoalDao,
    @ApplicationContext private val context: Context
) : ViewModel() {

    data class UiState(
        val darkMode: String = "system",
        val isAppLockEnabled: Boolean = false,
        val biometricEnabled: Boolean = false,
        val pinCode: String? = null,
        val autoLockTimeout: Int = 30,
        val userNickname: String = "用户",
        val userAvatarUri: String? = null,
        val stealthPreset: StealthPreset = StealthPreset.NONE,
        val isScreenSecureEnabled: Boolean = false,
        val widgetTitle: String = "清心",
        val customTags: List<String> = AppPreferences.DEFAULT_TAGS,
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
                prefs.isAppLockEnabled,
                prefs.pinCode,
                prefs.biometricEnabled,
                prefs.autoLockTimeout
            ) { mode, lockEnabled, pin, bio, timeout ->
                SecurityAndThemePrefs(mode, lockEnabled, pin, bio, timeout)
            }.combine(
                combine(prefs.userNickname, prefs.userAvatarUri) { name, avatar -> name to avatar }
            ) { sec, profile ->
                sec to profile
            }.collect { (sec, profile) ->
                _uiState.update {
                    it.copy(
                        darkMode = sec.darkMode,
                        isAppLockEnabled = sec.lockEnabled,
                        pinCode = sec.pinCode,
                        biometricEnabled = sec.biometricEnabled,
                        autoLockTimeout = sec.autoLockTimeout,
                        userNickname = profile.first,
                        userAvatarUri = profile.second
                    )
                }
            }
        }
        viewModelScope.launch {
            combine(
                prefs.stealthPreset,
                prefs.isScreenSecureEnabled,
                prefs.widgetTitle,
                prefs.customTags
            ) { presetKey, screenSecure, widgetTitle, tags ->
                ExtraPrefs(StealthPreset.fromKey(presetKey), screenSecure, widgetTitle, tags)
            }.collect { extra ->
                _uiState.update {
                    it.copy(
                        stealthPreset = extra.stealthPreset,
                        isScreenSecureEnabled = extra.screenSecure,
                        widgetTitle = extra.widgetTitle,
                        customTags = extra.customTags
                    )
                }
            }
        }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch {
            prefs.update(AppPreferences.IS_DARK_MODE, mode)
            ZenWidgetSync.refreshAllWidgets(context)
        }
    }

    fun setStealthPreset(preset: StealthPreset) {
        viewModelScope.launch {
            prefs.update(AppPreferences.STEALTH_PRESET, preset.key)
            prefs.update(AppPreferences.IS_STEALTH_MODE, preset.isDisguised)
            StealthManager.applyLauncherPreset(context, preset)
        }
    }

    fun setScreenSecureEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.update(AppPreferences.IS_SCREEN_SECURE_ENABLED, enabled)
        }
    }

    fun setWidgetTitle(title: String) {
        val clean = title.trim().ifEmpty { "清心" }
        viewModelScope.launch {
            prefs.update(AppPreferences.WIDGET_TITLE, clean)
            ZenWidgetSync.refreshAllWidgets(context)
        }
    }

    fun addCustomTag(tag: String) {
        viewModelScope.launch { prefs.addCustomTag(tag) }
    }

    fun removeCustomTag(tag: String) {
        viewModelScope.launch { prefs.removeCustomTag(tag) }
    }

    fun resetDefaultTags() {
        viewModelScope.launch { prefs.resetDefaultTags() }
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

    fun setUserNickname(nickname: String) {
        viewModelScope.launch { prefs.update(AppPreferences.USER_NICKNAME, nickname.trim()) }
    }

    fun exportData(uri: Uri, format: String) {
        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    val content = if (format.equals("csv", ignoreCase = true)) {
                        exportDataUseCase.exportCsv()
                    } else {
                        exportDataUseCase.exportJson()
                    }
                    writeUri(uri, content)
                    content
                }
                val label = if (format.equals("csv", ignoreCase = true)) "CSV" else "JSON"
                _uiState.update { it.copy(exportResult = "已导出 $label 备份") }
            } catch (e: Exception) {
                _uiState.update { it.copy(exportResult = "导出失败：${e.message ?: "未知错误"}") }
            }
        }
    }

    fun importData(uri: Uri) {
        viewModelScope.launch {
            try {
                val message = withContext(Dispatchers.IO) {
                    val content = readUri(uri)
                    val isJson = content.trimStart().startsWith("{")

                    if (isJson) {
                        val parsed = ExportManager.parseAllFromJson(content)
                        db.withTransaction {
                            parsed.records.forEach { recordDao.insert(it) }
                            parsed.achievements.forEach { achievementDao.unlock(it) }
                            // 若当前已有活跃挑战，导入的历史活跃挑战降级为非活跃，避免双活跃挑战
                            val hasActive = challengeDao.getActive() != null
                            var importedActive = false
                            parsed.challenges.forEach { ch ->
                                val sanitized = if (ch.isActive && (hasActive || importedActive)) {
                                    ch.copy(isActive = false)
                                } else {
                                    if (ch.isActive) importedActive = true
                                    ch
                                }
                                challengeDao.insert(sanitized)
                            }
                        }
                        // 按全部记录重新生成 streaks，确保数据一致不重复
                        recordRepo.rebuildStreaks()
                        "已导入 ${parsed.records.size} 条记录 · ${parsed.achievements.size} 成就 · ${parsed.challenges.size} 挑战"
                    } else {
                        val records = ExportManager.importCsv(content)
                        if (records.isEmpty()) {
                            throw IllegalArgumentException("未识别到有效记录")
                        }
                        recordRepo.addRecords(records)
                        "已导入 ${records.size} 条记录"
                    }
                }
                _uiState.update { it.copy(importResult = message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(importResult = "导入失败：${e.message ?: "文件格式不正确"}") }
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearing = true) }
            try {
                withContext(Dispatchers.IO) {
                    db.withTransaction {
                        recordDao.deleteAll()
                        streakDao.deleteAll()
                        challengeDao.deleteAll()
                        achievementDao.deleteAll()
                        goalDao.deleteAll()
                    }
                    ZenWidgetSync.syncFromRecords(context, prefs, emptyList())
                    prefs.clearDailyLottery()
                }
                _uiState.update { it.copy(isClearing = false, exportResult = "已清空本地数据") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isClearing = false, exportResult = "清除失败：${e.message}") }
            }
        }
    }

    private fun writeUri(uri: Uri, data: String) {
        val stream = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("无法打开目标文件进行写入")
        stream.use { output ->
            output.write(data.toByteArray(Charsets.UTF_8))
            output.flush()
        }
    }

    private fun readUri(uri: Uri): String {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("无法读取所选文件")
        return stream.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        }
    }

    fun clearExportResult() = _uiState.update { it.copy(exportResult = null) }
    fun clearImportResult() = _uiState.update { it.copy(importResult = null) }

    private data class SecurityAndThemePrefs(
        val darkMode: String,
        val lockEnabled: Boolean,
        val pinCode: String?,
        val biometricEnabled: Boolean,
        val autoLockTimeout: Int
    )

    private data class ExtraPrefs(
        val stealthPreset: StealthPreset,
        val screenSecure: Boolean,
        val widgetTitle: String,
        val customTags: List<String>
    )
}
