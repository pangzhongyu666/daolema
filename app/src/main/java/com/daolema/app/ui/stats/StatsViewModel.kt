package com.daolema.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.data.repository.AchievementRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import com.daolema.app.domain.usecase.CheckAchievementsUseCase
import com.daolema.app.domain.usecase.GetStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getStatsUseCase: GetStatsUseCase,
    private val achievementRepo: AchievementRepository,
    private val recordRepo: RecordRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val prefs: AppPreferences
) : ViewModel() {

    data class UiState(
        val stats: StatsResult? = null,
        val achievements: List<Achievement> = emptyList(),
        val allAchievementDefs: List<AchievementDef> = AchievementDef.entries,
        val customTags: List<String> = AppPreferences.DEFAULT_TAGS,
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // 将日历当前月份与选中日期提升到 ViewModel：
    // 切换 Tab 或底部导航再返回时，UI 显示的月份与 calendarData 始终严格一致。
    private val _calendarMonth = MutableStateFlow(startOfMonth(Calendar.getInstance()))
    val calendarMonth: StateFlow<Calendar> = _calendarMonth.asStateFlow()

    private val _selectedCalendarDate = MutableStateFlow<Calendar?>(null)
    val selectedCalendarDate: StateFlow<Calendar?> = _selectedCalendarDate.asStateFlow()

    private val _calendarData = MutableStateFlow<Map<String, Int>>(emptyMap())
    val calendarData: StateFlow<Map<String, Int>> = _calendarData.asStateFlow()

    private val _recordsForSelectedDate = MutableStateFlow<List<Record>>(emptyList())
    val recordsForSelectedDate: StateFlow<List<Record>> = _recordsForSelectedDate.asStateFlow()

    private val _dailyTrendData = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val dailyTrendData: StateFlow<List<Pair<Int, Int>>> = _dailyTrendData.asStateFlow()

    private val _monthlyTrendData = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val monthlyTrendData: StateFlow<List<Pair<String, Int>>> = _monthlyTrendData.asStateFlow()

    private val _yearlyTrendData = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val yearlyTrendData: StateFlow<List<Pair<Int, Int>>> = _yearlyTrendData.asStateFlow()

    private val _dailyTrendMonth = MutableStateFlow(startOfMonth(Calendar.getInstance()))
    val dailyTrendMonth: StateFlow<Calendar> = _dailyTrendMonth.asStateFlow()

    private val _monthlyTrendYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val monthlyTrendYear: StateFlow<Int> = _monthlyTrendYear.asStateFlow()

    init {
        viewModelScope.launch {
            achievementRepo.getAllFlow().collect { achievements ->
                _uiState.update { it.copy(achievements = achievements) }
            }
        }
        viewModelScope.launch {
            prefs.customTags.collect { tags ->
                _uiState.update { it.copy(customTags = tags) }
            }
        }
        viewModelScope.launch {
            recordRepo.getAllFlow().collect {
                refreshAllStats()
            }
        }
    }

    private suspend fun refreshAllStats() {
        _uiState.update { it.copy(isLoading = true) }
        val stats = getStatsUseCase(StatsPeriod.ALL)
        _uiState.update { it.copy(stats = stats, isLoading = false) }
        val (calStart, calEnd) = monthBoundsOf(_calendarMonth.value)
        loadCalendarDataInternal(calStart, calEnd)
        _selectedCalendarDate.value?.let { loadRecordsForDateInternal(it.timeInMillis) }
        val trendMonth = _dailyTrendMonth.value
        loadDailyTrendInternal(trendMonth.get(Calendar.YEAR), trendMonth.get(Calendar.MONTH))
        loadMonthlyTrendInternal(_monthlyTrendYear.value)
        loadYearlyTrendInternal()
    }

    fun selectCalendarMonth(month: Calendar) {
        val normalized = startOfMonth(month)
        _calendarMonth.value = normalized
        viewModelScope.launch {
            val (start, end) = monthBoundsOf(normalized)
            loadCalendarDataInternal(start, end)
        }
    }

    fun selectCalendarDate(date: Calendar) {
        val copy = date.clone() as Calendar
        _selectedCalendarDate.value = copy
        viewModelScope.launch {
            loadRecordsForDateInternal(copy.timeInMillis)
        }
    }

    private suspend fun loadCalendarDataInternal(start: Long, end: Long) {
        val dailyData = recordRepo.getDailyDistribution(start, end)
        _calendarData.value = dailyData.associate { it.date to it.count }
    }

    private suspend fun loadRecordsForDateInternal(timestamp: Long) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis - 1L
        _recordsForSelectedDate.value = recordRepo.getByRangeList(startOfDay, endOfDay)
    }

    fun addRecordForDate(record: Record) {
        viewModelScope.launch {
            recordRepo.addRecord(record)
            checkAchievementsUseCase()
            val cal = Calendar.getInstance().apply { timeInMillis = record.timestamp }
            val normalizedMonth = startOfMonth(cal)
            _calendarMonth.value = normalizedMonth
            _selectedCalendarDate.value = cal
            val (start, end) = monthBoundsOf(normalizedMonth)
            loadCalendarDataInternal(start, end)
            loadRecordsForDateInternal(record.timestamp)
        }
    }

    fun loadDailyTrendForMonth(year: Int, month: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        _dailyTrendMonth.value = cal
        viewModelScope.launch {
            loadDailyTrendInternal(year, month)
        }
    }

    private suspend fun loadDailyTrendInternal(year: Int, month: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        cal.add(Calendar.MILLISECOND, -1)
        val end = cal.timeInMillis

        val dailyDist = recordRepo.getDailyDistribution(start, end)
        _dailyTrendData.value = dailyDist.mapNotNull {
            val day = it.date.split("-").lastOrNull()?.toIntOrNull()
            if (day != null) day to it.count else null
        }
    }

    fun loadMonthlyTrendForYear(year: Int) {
        _monthlyTrendYear.value = year
        viewModelScope.launch {
            loadMonthlyTrendInternal(year)
        }
    }

    private suspend fun loadMonthlyTrendInternal(year: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, 0)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.set(Calendar.MONTH, 11)
        cal.set(Calendar.DAY_OF_MONTH, 31)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis

        val monthlyDist = recordRepo.getDailyDistribution(start, end)
        val monthNames = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
        val monthlyCounts = mutableMapOf<String, Int>()
        monthlyDist.forEach {
            val parts = it.date.split("-")
            if (parts.size >= 2) {
                val m = parts[1].toIntOrNull()?.minus(1) ?: return@forEach
                if (m in 0..11) {
                    val name = monthNames[m]
                    monthlyCounts[name] = (monthlyCounts[name] ?: 0) + it.count
                }
            }
        }
        _monthlyTrendData.value = monthNames.map { it to (monthlyCounts[it] ?: 0) }
    }

    private suspend fun loadYearlyTrendInternal() {
        val allRecords = recordRepo.getAll()
        val yearlyCounts = mutableMapOf<Int, Int>()
        val cal = Calendar.getInstance()
        allRecords.forEach { record ->
            cal.timeInMillis = record.timestamp
            val year = cal.get(Calendar.YEAR)
            yearlyCounts[year] = (yearlyCounts[year] ?: 0) + 1
        }
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        _yearlyTrendData.value = (currentYear - 9..currentYear).map { year ->
            year to (yearlyCounts[year] ?: 0)
        }
    }

    private fun startOfMonth(cal: Calendar): Calendar = (cal.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private fun monthBoundsOf(month: Calendar): Pair<Long, Long> {
        val start = startOfMonth(month).timeInMillis
        val end = (month.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        return start to end
    }
}
