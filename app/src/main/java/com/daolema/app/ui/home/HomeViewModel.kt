package com.daolema.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.domain.model.StreakState
import com.daolema.app.domain.usecase.CheckAchievementsUseCase
import com.daolema.app.domain.usecase.ObserveStreakUseCase
import com.daolema.app.domain.usecase.PredictRiskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeStreakUseCase: ObserveStreakUseCase,
    private val recordRepo: RecordRepository,
    private val challengeRepo: ChallengeRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val predictRiskUseCase: PredictRiskUseCase
) : ViewModel() {

    data class UiState(
        val streak: StreakState = StreakState(0, 0, 0, 0, 0L, false, 0, 0),
        val todayCount: Int = 0,
        val weekCount: Int = 0,
        val monthCount: Int = 0,
        val recentRecords: List<Record> = emptyList(),
        val risk: RiskPrediction? = null,
        val newAchievements: List<AchievementDef> = emptyList(),
        val relapseMessage: String? = null,
        val activeChallenge: Challenge? = null,
        val showDetailSheet: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeStreakUseCase().collect { streak ->
                _uiState.update { it.copy(streak = streak) }
            }
        }
        viewModelScope.launch {
            challengeRepo.getActiveFlow().collect { challenge ->
                _uiState.update { it.copy(activeChallenge = challenge) }
            }
        }
        viewModelScope.launch {
            recordRepo.getRecentFlow(5).collect { recent ->
                _uiState.update { it.copy(recentRecords = recent) }
            }
        }
        loadStats() // Keeps loading counts, but recent records are now real-time
        loadRisk()
    }

    // ... (rest of methods)

    private fun loadStats() {
        viewModelScope.launch {
            val today = recordRepo.countToday()
            val week = recordRepo.countThisWeek()
            val month = recordRepo.countThisMonth()
            // Recent records handled by Flow now
            _uiState.update {
                it.copy(todayCount = today, weekCount = week, monthCount = month)
            }
        }
    }

    fun quickRecord() {
        viewModelScope.launch {
            recordRepo.addRecord(Record(timestamp = System.currentTimeMillis()))
            val newAchievements = checkAchievementsUseCase()
            _uiState.update { it.copy(newAchievements = newAchievements) }
            loadStats()
        }
    }

    fun recordWithDetails(timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) {
        viewModelScope.launch {
            recordRepo.addRecord(
                Record(
                    timestamp = timestamp,
                    duration = duration,
                    mood = mood,
                    note = note?.takeIf { it.isNotBlank() },
                    tags = tags.joinToString(",").takeIf { it.isNotBlank() }
                )
            )
            val newAchievements = checkAchievementsUseCase()
            val previousDays = _uiState.value.streak.previousDays
            val relapseMsg = if (previousDays > 0) generateRelapseMessage(previousDays) else null
            _uiState.update {
                it.copy(
                    newAchievements = newAchievements,
                    relapseMessage = relapseMsg,
                    showDetailSheet = false
                )
            }
            loadStats()
        }
    }

    fun showDetailSheet() = _uiState.update { it.copy(showDetailSheet = true) }
    fun hideDetailSheet() = _uiState.update { it.copy(showDetailSheet = false) }
    fun dismissAchievement() = _uiState.update { it.copy(newAchievements = emptyList()) }
    fun dismissRelapse() = _uiState.update { it.copy(relapseMessage = null) }


    private fun loadRisk() {
        viewModelScope.launch {
            val risk = predictRiskUseCase()
            _uiState.update { it.copy(risk = risk) }
        }
    }

    private fun generateRelapseMessage(previousDays: Int): String {
        return "不要灰心！你上次坚持了 $previousDays 天。\n每次重新开始都是新的机会 💪"
    }
}
