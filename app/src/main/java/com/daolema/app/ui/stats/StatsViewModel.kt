package com.daolema.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.repository.AchievementRepository
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import com.daolema.app.domain.usecase.GetStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getStatsUseCase: GetStatsUseCase,
    private val achievementRepo: AchievementRepository
) : ViewModel() {

    data class UiState(
        val selectedPeriod: StatsPeriod = StatsPeriod.MONTH,
        val stats: StatsResult? = null,
        val achievements: List<Achievement> = emptyList(),
        val allAchievementDefs: List<AchievementDef> = AchievementDef.entries,
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadStats()
        viewModelScope.launch {
            achievementRepo.getAllFlow().collect { achievements ->
                _uiState.update { it.copy(achievements = achievements) }
            }
        }
    }

    fun setPeriod(period: StatsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val stats = getStatsUseCase(_uiState.value.selectedPeriod)
            _uiState.update { it.copy(stats = stats, isLoading = false) }
        }
    }
}
