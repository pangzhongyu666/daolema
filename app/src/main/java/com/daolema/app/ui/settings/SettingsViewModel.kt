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
    private val exportDataUseCase: ExportDataUseCase,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) : ViewModel() {

    data class UiState(
        val isDynamicColor: Boolean = true,
        val darkMode: String = "system",
        val isDailySummaryEnabled: Boolean = true,
        val exportResult: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefs.isDynamicColor,
                prefs.darkMode,
                prefs.isDailySummaryEnabled
            ) { dynamic, dark, daily ->
                UiState(
                    isDynamicColor = dynamic,
                    darkMode = dark,
                    isDailySummaryEnabled = daily
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DYNAMIC_COLOR, enabled) }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DARK_MODE, mode) }
    }

    fun setDailySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.update(AppPreferences.IS_DAILY_SUMMARY_ENABLED, enabled) }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val csvData = exportDataUseCase.exportCsv()
                writeUri(uri, csvData)
                _uiState.update { it.copy(exportResult = "CSV 导出成功") }
            } catch (e: Exception) {
                _uiState.update { it.copy(exportResult = "导出失败: ${e.message}") }
            }
        }
    }

    fun exportJson(uri: Uri) {
        viewModelScope.launch {
            try {
                val jsonData = exportDataUseCase.exportJson()
                writeUri(uri, jsonData)
                _uiState.update { it.copy(exportResult = "JSON 导出成功") }
            } catch (e: Exception) {
                _uiState.update { it.copy(exportResult = "导出失败: ${e.message}") }
            }
        }
    }

    private fun writeUri(uri: Uri, data: String) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(data.toByteArray())
        }
    }

    fun clearExportResult() = _uiState.update { it.copy(exportResult = null) }
}
