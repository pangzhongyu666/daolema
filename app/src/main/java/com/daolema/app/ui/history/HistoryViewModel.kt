package com.daolema.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.usecase.CheckAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class SortOrder {
    NEWEST_FIRST,
    OLDEST_FIRST
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repo: RecordRepository,
    private val prefs: AppPreferences,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    data class UiState(
        val allRecords: List<Record> = emptyList(),
        val records: List<Record> = emptyList(),
        val searchQuery: String = "",
        val selectedMood: Int? = null,
        val sortOrder: SortOrder = SortOrder.NEWEST_FIRST,
        val startDate: Long? = null,
        val endDate: Long? = null,
        val scrollToTop: Boolean = false,
        val customTags: List<String> = AppPreferences.DEFAULT_TAGS,
        val editingRecord: Record? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadRecords()
        viewModelScope.launch {
            prefs.customTags.collect { tags ->
                _uiState.update { it.copy(customTags = tags) }
            }
        }
    }

    private fun loadRecords() {
        viewModelScope.launch {
            repo.getAllFlow().collect { records ->
                _uiState.update { applyFilters(it.copy(allRecords = records)) }
            }
        }
    }

    fun search(query: String) {
        _uiState.update { applyFilters(it.copy(searchQuery = query, scrollToTop = true)) }
    }

    fun setMoodFilter(mood: Int?) {
        _uiState.update { applyFilters(it.copy(selectedMood = mood, scrollToTop = true)) }
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.update { applyFilters(it.copy(sortOrder = order, scrollToTop = true)) }
    }

    fun setDateRange(start: Long?, end: Long?) {
        val (from, to) = when {
            start != null && end != null && start > end -> end to start
            else -> start to end
        }
        _uiState.update { applyFilters(it.copy(startDate = from, endDate = to, scrollToTop = true)) }
    }

    fun resetFilters() {
        _uiState.update {
            applyFilters(
                it.copy(
                    selectedMood = null,
                    sortOrder = SortOrder.NEWEST_FIRST,
                    startDate = null,
                    endDate = null,
                    searchQuery = "",
                    scrollToTop = true
                )
            )
        }
    }

    fun scrolledToTop() {
        _uiState.update { it.copy(scrollToTop = false) }
    }

    private fun applyFilters(state: UiState): UiState {
        var records = state.allRecords

        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.trim()
            records = records.filter {
                it.note?.contains(q, ignoreCase = true) == true ||
                    it.tags?.contains(q, ignoreCase = true) == true
            }
        }

        if (state.selectedMood != null) {
            records = records.filter { it.mood == state.selectedMood }
        }

        state.startDate?.let { start ->
            val startOfDay = Calendar.getInstance().apply {
                timeInMillis = start
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            records = records.filter { it.timestamp >= startOfDay }
        }

        state.endDate?.let { end ->
            val endOfDay = Calendar.getInstance().apply {
                timeInMillis = end
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
            records = records.filter { it.timestamp <= endOfDay }
        }

        records = when (state.sortOrder) {
            SortOrder.NEWEST_FIRST -> records.sortedByDescending { it.timestamp }
            SortOrder.OLDEST_FIRST -> records.sortedBy { it.timestamp }
        }

        return state.copy(records = records)
    }

    fun startEditRecord(record: Record) {
        _uiState.update { it.copy(editingRecord = record) }
    }

    fun dismissEditRecord() {
        _uiState.update { it.copy(editingRecord = null) }
    }

    fun updateRecord(
        original: Record,
        timestamp: Long,
        duration: Int?,
        mood: Int?,
        note: String?,
        tags: List<String>
    ) {
        viewModelScope.launch {
            repo.updateRecord(
                original.copy(
                    timestamp = timestamp,
                    duration = duration,
                    mood = mood,
                    note = note?.takeIf { it.isNotBlank() },
                    tags = tags.joinToString(",").takeIf { it.isNotBlank() }
                )
            )
            checkAchievementsUseCase()
            _uiState.update { it.copy(editingRecord = null) }
        }
    }

    fun addCustomTag(tag: String) {
        viewModelScope.launch { prefs.addCustomTag(tag) }
    }

    fun deleteRecord(record: Record) {
        viewModelScope.launch {
            repo.deleteRecord(record)
        }
    }
}
