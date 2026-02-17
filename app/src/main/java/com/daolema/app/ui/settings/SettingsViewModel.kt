package com.daolema.app.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.domain.usecase.ExportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: AppPreferences,
    private val exportDataUseCase: ExportDataUseCase
) : ViewModel() {

    data class UiState(
        val isAppLockEnabled: Boolean = false,
        val isStealthMode: Boolean = false,
        val isDynamicColor: Boolean = true,
        val darkMode: String = "system",
        val isDailySummaryEnabled: Boolean = true,
        val isGoalWarningEnabled: Boolean = true,
        val isRiskAlertEnabled: Boolean = true,
        val exportResult: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefs.isAppLockEnabled,
                prefs.isStealthMode,
                prefs.isDynamicColor,
                prefs.darkMode,
                prefs.isDailySummaryEnabled
            ) { appLock, stealth, dynamic, dark, daily ->
                _uiState.value.copy(
                    isAppLockEnabled = appLock,
                    isStealthMode = stealth,
                    isDynamicColor = dynamic,
                    darkMode = dark,
                    isDailySummaryEnabled = daily
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun setAppLock(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_APP_LOCK_ENABLED, enabled) }
    }

    fun setStealthMode(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_STEALTH_MODE, enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DYNAMIC_COLOR, enabled) }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DARK_MODE, mode) }
    }

    fun exportCsv(): String {
        var result = ""
        viewModelScope.launch {
            result = exportDataUseCase.exportCsv()
            _uiState.update { it.copy(exportResult = "CSV 导出成功 (${result.lines().size - 1} 条记录)") }
        }
        return result
    }

    fun exportJson(): String {
        var result = ""
        viewModelScope.launch {
            result = exportDataUseCase.exportJson()
            _uiState.update { it.copy(exportResult = "JSON 导出成功") }
        }
        return result
    }

    fun clearExportResult() = _uiState.update { it.copy(exportResult = null) }
}
