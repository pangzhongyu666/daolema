package com.daolema.app.ui.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.RecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val challengeRepo: ChallengeRepository,
    private val recordRepo: RecordRepository
) : ViewModel() {

    data class UiState(
        val activeChallenge: Challenge? = null,
        val pastChallenges: List<Challenge> = emptyList(),
        val currentStreakDays: Int = 0,
        val showCreateDialog: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            challengeRepo.getActiveFlow().collect { challenge ->
                _uiState.update { it.copy(activeChallenge = challenge) }
            }
        }
        viewModelScope.launch {
            challengeRepo.getAllFlow().collect { all ->
                val past = all.filter { challenge -> !challenge.isActive }
                _uiState.update { it.copy(pastChallenges = past) }
            }
        }
        loadStreak()
    }

    fun showCreateDialog() = _uiState.update { it.copy(showCreateDialog = true) }
    fun hideCreateDialog() = _uiState.update { it.copy(showCreateDialog = false) }

    fun createChallenge(targetDays: Int) {
        viewModelScope.launch {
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
            _uiState.value.activeChallenge?.let { challenge ->
                challengeRepo.update(
                    challenge.copy(
                        isActive = false,
                        endTime = System.currentTimeMillis(),
                        isCompleted = true
                    )
                )
            }
        }
    }

    fun abandonChallenge() {
        viewModelScope.launch {
            _uiState.value.activeChallenge?.let { challenge ->
                challengeRepo.update(
                    challenge.copy(
                        isActive = false,
                        endTime = System.currentTimeMillis(),
                        isCompleted = false
                    )
                )
            }
        }
    }

    private fun loadStreak() {
        viewModelScope.launch {
            // Observe proper streak flow to detect resets
            recordRepo.getRecentFlow(1).collect {
                // Trigger reload of streak days
                val days = recordRepo.getCurrentStreakDays()
                _uiState.update { it.copy(currentStreakDays = days) }

                // Check for failure
                val activeChallenge = _uiState.value.activeChallenge
                if (activeChallenge != null && days == 0) {
                    // Streak reset! Check if challenge started before this reset.
                    // If challenge startTime is significantly before now, and we are at 0, we failed.
                    // (Allow a grace period of few seconds if just created? No, create sets startTime to now.)
                    // If record timestamp > challenge.startTime, and streak is 0, it means we lapsed.
                    val latestRecord = recordRepo.getLatest()
                    if (latestRecord != null && latestRecord.timestamp > activeChallenge.startTime) {
                         abandonChallenge() // Or mark as failed explicitly
                    }
                }
            }
        }
    }
}
