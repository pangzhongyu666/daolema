package com.daolema.app.ui.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Goal
import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.GoalRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.GoalEvaluator
import com.daolema.app.domain.model.GoalProgress
import com.daolema.app.domain.model.GoalType
import com.daolema.app.domain.usecase.CheckAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val challengeRepo: ChallengeRepository,
    private val goalRepo: GoalRepository,
    private val recordRepo: RecordRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    data class UiState(
        val activeChallenge: Challenge? = null,
        val pastChallenges: List<Challenge> = emptyList(),
        val currentStreakDays: Int = 0,
        val showCreateDialog: Boolean = false,
        val goalProgressList: List<GoalProgress> = emptyList(),
        val showGoalDialog: Boolean = false,
        val editingGoalType: GoalType? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val latestGoals = MutableStateFlow<List<Goal>>(emptyList())

    init {
        viewModelScope.launch {
            challengeRepo.getActiveFlow().collect { challenge ->
                _uiState.update { it.copy(activeChallenge = challenge) }
            }
        }
        viewModelScope.launch {
            challengeRepo.getAllFlow().collect { all ->
                val past = all.filter { !it.isActive }
                _uiState.update { it.copy(pastChallenges = past) }
            }
        }
        viewModelScope.launch {
            goalRepo.getActiveGoals().collect { goals ->
                latestGoals.value = goals
                refreshGoalProgress()
            }
        }
        observeStreakAndValidateChallenge()
    }

    private suspend fun refreshGoalProgress() {
        val goals = latestGoals.value
        val weekCount = recordRepo.countThisWeek()
        val monthCount = recordRepo.countThisMonth()
        val streakDays = recordRepo.getCurrentStreakDays()
        val hasRecords = recordRepo.totalCount() > 0
        val evaluated = GoalEvaluator.evaluate(
            goals = goals,
            weekCount = weekCount,
            monthCount = monthCount,
            currentStreakDays = streakDays,
            hasRecords = hasRecords
        )
        _uiState.update { it.copy(goalProgressList = evaluated) }
    }

    fun showCreateDialog() = _uiState.update { it.copy(showCreateDialog = true) }
    fun hideCreateDialog() = _uiState.update { it.copy(showCreateDialog = false) }

    fun showGoalDialog(type: GoalType? = null) =
        _uiState.update { it.copy(showGoalDialog = true, editingGoalType = type) }

    fun hideGoalDialog() =
        _uiState.update { it.copy(showGoalDialog = false, editingGoalType = null) }

    fun saveGoal(type: GoalType, value: Int) {
        if (value !in type.range) return
        viewModelScope.launch {
            goalRepo.upsertActiveGoal(type.key, value)
            _uiState.update { it.copy(showGoalDialog = false, editingGoalType = null) }
        }
    }

    fun removeGoal(goalId: Long) {
        viewModelScope.launch {
            goalRepo.deactivate(goalId)
        }
    }

    fun createChallenge(targetDays: Int) {
        if (targetDays <= 0) return
        viewModelScope.launch {
            if (challengeRepo.getActive() != null) return@launch
            challengeRepo.insert(
                Challenge(
                    targetDays = targetDays,
                    startTime = System.currentTimeMillis(),
                    isActive = true
                )
            )
            _uiState.update { it.copy(showCreateDialog = false) }
        }
    }

    fun completeChallenge() {
        viewModelScope.launch {
            val challenge = challengeRepo.getActive() ?: return@launch
            challengeRepo.update(
                challenge.copy(
                    isActive = false,
                    endTime = System.currentTimeMillis(),
                    isCompleted = true
                )
            )
            checkAchievementsUseCase()
        }
    }

    fun abandonChallenge() {
        viewModelScope.launch {
            val challenge = challengeRepo.getActive() ?: return@launch
            challengeRepo.update(
                challenge.copy(
                    isActive = false,
                    endTime = System.currentTimeMillis(),
                    isCompleted = false
                )
            )
        }
    }

    private fun observeStreakAndValidateChallenge() {
        viewModelScope.launch {
            recordRepo.getAllFlow().collect { records ->
                val days = recordRepo.getCurrentStreakDays()
                _uiState.update { it.copy(currentStreakDays = days) }
                refreshGoalProgress()

                // 从数据库直接读取最新活跃挑战，避免与内存 UiState 产生竞态。
                val activeChallenge = challengeRepo.getActive()
                val latestRecord = records.firstOrNull()
                if (activeChallenge != null && latestRecord != null && latestRecord.timestamp > activeChallenge.startTime) {
                    challengeRepo.update(
                        activeChallenge.copy(
                            isActive = false,
                            endTime = latestRecord.timestamp,
                            isCompleted = false
                        )
                    )
                }
            }
        }
    }
}
