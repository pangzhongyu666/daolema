package com.daolema.app.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Goal
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.data.repository.ChallengeRepository
import com.daolema.app.data.repository.GoalRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.DailyLotteryEngine
import com.daolema.app.domain.engine.LotteryOdds
import com.daolema.app.domain.engine.SavedDailyLottery
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.GoalEvaluator
import com.daolema.app.domain.model.GoalProgress
import com.daolema.app.domain.model.GoalType
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.domain.model.StreakState
import com.daolema.app.domain.usecase.CheckAchievementsUseCase
import com.daolema.app.domain.usecase.ObserveStreakUseCase
import com.daolema.app.domain.usecase.PredictRiskUseCase
import com.daolema.app.security.StealthPreset
import com.daolema.app.widget.ZenWidgetSync
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeStreakUseCase: ObserveStreakUseCase,
    private val recordRepo: RecordRepository,
    private val challengeRepo: ChallengeRepository,
    private val goalRepo: GoalRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val predictRiskUseCase: PredictRiskUseCase,
    private val prefs: AppPreferences,
    @ApplicationContext private val context: Context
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
        val goalProgressList: List<GoalProgress> = emptyList(),
        val visualMode: String = "ring",
        val totalRootDays: Int = 0,
        val homeTitle: String = "导了吗",
        val isStealthMode: Boolean = false,
        val showLotteryDialog: Boolean = false,
        val lotteryOdds: LotteryOdds = LotteryOdds(DailyLotteryEngine.MAX_CHANCE, 0, 0, null, false, false),
        val todayLotteryResult: SavedDailyLottery? = null,
        val showDetailSheet: Boolean = false,
        val editingRecord: Record? = null,
        val customTags: List<String> = emptyList(),
        val quickRecordedToast: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val latestGoals = MutableStateFlow<List<Goal>>(emptyList())
    private val latestRecords = MutableStateFlow<List<Record>>(emptyList())
    private val latestActiveChallenge = MutableStateFlow<Challenge?>(null)
    private val latestSavedLottery = MutableStateFlow<SavedDailyLottery?>(null)

    init {
        viewModelScope.launch {
            observeStreakUseCase().collect { streak ->
                _uiState.update { it.copy(streak = streak) }
            }
        }
        viewModelScope.launch {
            challengeRepo.getActiveFlow().collect { challenge ->
                latestActiveChallenge.value = challenge
                _uiState.update { it.copy(activeChallenge = challenge) }
                recomputeLotteryState()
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
        viewModelScope.launch {
            prefs.homeVisualMode.collect { mode ->
                _uiState.update { it.copy(visualMode = mode) }
            }
        }
        viewModelScope.launch {
            prefs.stealthPreset.collect { presetKey ->
                val preset = StealthPreset.fromKey(presetKey)
                _uiState.update {
                    it.copy(
                        homeTitle = preset.displayTitle,
                        isStealthMode = preset.isDisguised
                    )
                }
            }
        }
        viewModelScope.launch {
            prefs.savedDailyLottery.collect { saved ->
                latestSavedLottery.value = saved
                recomputeLotteryState()
            }
        }
        viewModelScope.launch {
            goalRepo.getActiveGoals().collect { goals ->
                latestGoals.value = goals
                refreshGoalProgress()
            }
        }
        // 记录在任何页面变动时（如补记、编辑、删除、导入），同步刷新周期计数、风险预测、竹根天数、节律目标、抽签概率与小组件。
        viewModelScope.launch {
            recordRepo.getAllFlow().collect { allRecords ->
                latestRecords.value = allRecords
                refreshCountsAndRisk(allRecords)
                ZenWidgetSync.syncFromRecords(context, prefs, allRecords)
            }
        }
    }

    private suspend fun refreshCountsAndRisk(allRecords: List<Record>) {
        val today = recordRepo.countToday()
        val week = recordRepo.countThisWeek()
        val month = recordRepo.countThisMonth()
        val risk = predictRiskUseCase()
        val currentStreakDays = recordRepo.getCurrentStreakDays()
        val pastStreakDays = recordRepo.getAllStreaks().sumOf { it.daysCount }
        val totalRootDays = (pastStreakDays + currentStreakDays).coerceAtLeast(0)
        val evaluatedGoals = GoalEvaluator.evaluate(
            goals = latestGoals.value,
            weekCount = week,
            monthCount = month,
            currentStreakDays = currentStreakDays,
            hasRecords = allRecords.isNotEmpty()
        )
        _uiState.update {
            it.copy(
                todayCount = today,
                weekCount = week,
                monthCount = month,
                risk = risk,
                totalRootDays = totalRootDays,
                goalProgressList = evaluatedGoals
            )
        }
        recomputeLotteryState(evaluatedGoals)
    }

    private suspend fun refreshGoalProgress() {
        val week = recordRepo.countThisWeek()
        val month = recordRepo.countThisMonth()
        val currentStreakDays = recordRepo.getCurrentStreakDays()
        val hasRecords = recordRepo.totalCount() > 0
        val evaluatedGoals = GoalEvaluator.evaluate(
            goals = latestGoals.value,
            weekCount = week,
            monthCount = month,
            currentStreakDays = currentStreakDays,
            hasRecords = hasRecords
        )
        _uiState.update { it.copy(goalProgressList = evaluatedGoals) }
        recomputeLotteryState(evaluatedGoals)
    }

    private fun recomputeLotteryState(goals: List<GoalProgress> = _uiState.value.goalProgressList) {
        val todayKey = LocalDate.now().toString()
        val todaySaved = latestSavedLottery.value?.takeIf { it.dateKey == todayKey }
        val limitReached = goals.any { g ->
            (g.type == GoalType.WEEKLY_LIMIT || g.type == GoalType.MONTHLY_LIMIT) &&
                g.currentValue >= g.targetValue
        }
        val odds = DailyLotteryEngine.calculateOdds(
            records = latestRecords.value,
            hasActiveChallenge = latestActiveChallenge.value != null,
            hasReachedOrExceededLimit = limitReached
        )
        _uiState.update {
            it.copy(
                lotteryOdds = odds,
                todayLotteryResult = todaySaved
            )
        }
    }

    fun showLotteryDialog() {
        recomputeLotteryState()
        _uiState.update { it.copy(showLotteryDialog = true) }
    }

    fun hideLotteryDialog() = _uiState.update { it.copy(showLotteryDialog = false) }

    fun drawDailyLottery(): SavedDailyLottery {
        val todayKey = LocalDate.now().toString()
        _uiState.value.todayLotteryResult?.takeIf { it.dateKey == todayKey }?.let { return it }
        recomputeLotteryState()
        val result = DailyLotteryEngine.draw(_uiState.value.lotteryOdds)
        viewModelScope.launch {
            prefs.saveDailyLottery(result)
            _uiState.update { it.copy(todayLotteryResult = result) }
        }
        return result
    }

    fun toggleVisualMode() {
        val next = if (_uiState.value.visualMode == "bamboo") "ring" else "bamboo"
        viewModelScope.launch {
            prefs.update(AppPreferences.HOME_VISUAL_MODE, next)
        }
    }

    fun addCustomTag(tag: String) {
        viewModelScope.launch { prefs.addCustomTag(tag) }
    }

    fun startEditRecord(record: Record) = _uiState.update { it.copy(editingRecord = record) }
    fun dismissEditRecord() = _uiState.update { it.copy(editingRecord = null) }

    fun updateRecord(
        original: Record,
        timestamp: Long,
        duration: Int?,
        mood: Int?,
        note: String?,
        tags: List<String>
    ) {
        viewModelScope.launch {
            recordRepo.updateRecord(
                original.copy(
                    timestamp = timestamp,
                    duration = duration,
                    mood = mood,
                    note = note?.takeIf { it.isNotBlank() },
                    tags = tags.joinToString(",").takeIf { it.isNotBlank() }
                )
            )
            val newAchievements = checkAchievementsUseCase()
            _uiState.update {
                it.copy(
                    editingRecord = null,
                    newAchievements = newAchievements
                )
            }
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
        return "上一段你坚持了 $previousDays 天，这已是很好的积累。\n调整呼吸，重新出发就好。"
    }
}
