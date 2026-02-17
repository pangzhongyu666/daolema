package com.daolema.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.repository.RecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repo: RecordRepository
) : ViewModel() {

    data class UiState(
        val records: List<Record> = emptyList(),
        val searchQuery: String = "",
        val selectedTag: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllFlow().collect { records ->
                _uiState.update { it.copy(records = records) }
            }
        }
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            val results = if (query.isBlank()) repo.getAll()
            else repo.searchByNote(query)
            _uiState.update { it.copy(records = results) }
        }
    }

    fun filterByTag(tag: String?) {
        _uiState.update { it.copy(selectedTag = tag) }
        viewModelScope.launch {
            val results = if (tag == null) repo.getAll()
            else repo.filterByTag(tag)
            _uiState.update { it.copy(records = results) }
        }
    }

    fun deleteRecord(record: Record) {
        viewModelScope.launch {
            repo.deleteRecord(record)
        }
    }
}
