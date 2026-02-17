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
            val days = recordRepo.getCurrentStreakDays()
            _uiState.update { it.copy(currentStreakDays = days) }
        }
    }
}
