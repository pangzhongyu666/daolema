package com.daolema.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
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
    private val predictRiskUseCase: PredictRiskUseCase,
    private val prefs: AppPreferences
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
        val showDetailSheet: Boolean = false,
        val customTags: List<String> = emptyList(),
        val quickRecordedToast: Boolean = false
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
        viewModelScope.launch {
            prefs.customTags.collect { tags ->
                _uiState.update { it.copy(customTags = tags) }
            }
        }
        // 记录在任何页面变动时（如补记、删除、导入），同步刷新周期计数与风险预测。
        viewModelScope.launch {
            recordRepo.getAllFlow().collect {
                refreshCountsAndRisk()
            }
        }
    }

    private suspend fun refreshCountsAndRisk() {
        val today = recordRepo.countToday()
        val week = recordRepo.countThisWeek()
        val month = recordRepo.countThisMonth()
        val risk = predictRiskUseCase()
        _uiState.update {
            it.copy(
                todayCount = today,
                weekCount = week,
                monthCount = month,
                risk = risk
            )
        }
    }

    fun quickRecord() {
        viewModelScope.launch {
            recordRepo.addRecord(Record(timestamp = System.currentTimeMillis()))
            val previousDays = recordRepo.getPreviousStreak()
            val newAchievements = checkAchievementsUseCase()
            val relapseMsg = if (previousDays > 0) generateRelapseMessage(previousDays) else null
            _uiState.update {
                it.copy(
                    newAchievements = newAchievements,
                    relapseMessage = relapseMsg,
                    quickRecordedToast = true
                )
            }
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
            val previousDays = recordRepo.getPreviousStreak()
            val newAchievements = checkAchievementsUseCase()
            val relapseMsg = if (previousDays > 0) generateRelapseMessage(previousDays) else null
            _uiState.update {
                it.copy(
                    newAchievements = newAchievements,
                    relapseMessage = relapseMsg,
                    showDetailSheet = false
                )
            }
        }
    }

    fun showDetailSheet() = _uiState.update { it.copy(showDetailSheet = true) }
    fun hideDetailSheet() = _uiState.update { it.copy(showDetailSheet = false) }
    fun consumeQuickRecordedToast() = _uiState.update { it.copy(quickRecordedToast = false) }

    /** 逐个关闭成就弹窗，确保连续解锁多个成就都能依次展示。 */
    fun dismissAchievement() = _uiState.update { state ->
        state.copy(newAchievements = state.newAchievements.drop(1))
    }

    fun dismissRelapse() = _uiState.update { it.copy(relapseMessage = null) }

    private fun generateRelapseMessage(previousDays: Int): String {
        return "上一段你坚持了 $previousDays 天，这已经是很棒的积累。\n记录下来，调整呼吸，重新开始就好。"
    }
}
