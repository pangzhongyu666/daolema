package com.daolema.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.repository.AchievementRepository
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.StatsResult
import com.daolema.app.domain.usecase.GetStatsUseCase
import com.daolema.app.ui.stats.components.TrendPeriod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getStatsUseCase: GetStatsUseCase,
    private val achievementRepo: AchievementRepository,
    private val recordRepo: RecordRepository
) : ViewModel() {

    data class UiState(
        val stats: StatsResult? = null,
        val achievements: List<Achievement> = emptyList(),
        val allAchievementDefs: List<AchievementDef> = AchievementDef.entries,
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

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

    init {
        loadStats()
        loadTrendData()
        viewModelScope.launch {
            achievementRepo.getAllFlow().collect { achievements ->
                _uiState.update { it.copy(achievements = achievements) }
            }
        }
        viewModelScope.launch {
            recordRepo.getAllFlow().collect {
                loadStats()
                loadTrendData()
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val stats = getStatsUseCase(com.daolema.app.domain.model.StatsPeriod.ALL)
            _uiState.update { it.copy(stats = stats, isLoading = false) }
        }
    }

    fun loadCalendarData(start: Long, end: Long) {
        viewModelScope.launch {
            val dailyData = recordRepo.getDailyDistribution(start, end)
            val dataMap = dailyData.associate { it.date to it.count }
            _calendarData.value = dataMap
        }
    }

    fun loadRecordsForDate(timestamp: Long) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = timestamp
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis
            
            val records = recordRepo.getByRangeList(startOfDay, endOfDay)
            _recordsForSelectedDate.value = records
        }
    }

    fun addRecordForDate(record: Record) {
        viewModelScope.launch {
            recordRepo.addRecord(record)
            loadStats()
            loadTrendData()
            refreshCurrentMonthCalendar()
        }
    }

    private fun refreshCurrentMonthCalendar() {
        viewModelScope.launch {
            val now = Calendar.getInstance()
            val start = (now.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val end = (now.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            val dailyData = recordRepo.getDailyDistribution(start, end)
            val dataMap = dailyData.associate { it.date to it.count }
            _calendarData.value = dataMap
        }
    }

    private fun loadTrendData() {
        viewModelScope.launch {
            val now = Calendar.getInstance()
            
            // Daily data for current month
            val monthStart = (now.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val monthEnd = (now.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val dailyDist = recordRepo.getDailyDistribution(monthStart.timeInMillis, monthEnd.timeInMillis)
            _dailyTrendData.value = dailyDist.mapNotNull { 
                val day = it.date.split("-").lastOrNull()?.toIntOrNull()
                if (day != null) day to it.count else null
            }

            // Monthly data for current year
            val yearStart = (now.clone() as Calendar).apply {
                set(Calendar.MONTH, 0)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val yearEnd = (now.clone() as Calendar).apply {
                set(Calendar.MONTH, 11)
                set(Calendar.DAY_OF_MONTH, 31)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val monthlyDist = recordRepo.getDailyDistribution(yearStart.timeInMillis, yearEnd.timeInMillis)
            val monthNames = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
            val monthlyCounts = mutableMapOf<String, Int>()
            monthlyDist.forEach { 
                val parts = it.date.split("-")
                if (parts.size >= 2) {
                    val month = parts[1].toIntOrNull()?.minus(1) ?: return@forEach
                    if (month in 0..11) {
                        val monthName = monthNames[month]
                        monthlyCounts[monthName] = (monthlyCounts[monthName] ?: 0) + it.count
                    }
                }
            }
            _monthlyTrendData.value = monthNames.map { it to (monthlyCounts[it] ?: 0) }

            // Yearly data for last 10 years
            val allRecords = recordRepo.getAll()
            val yearlyCounts = mutableMapOf<Int, Int>()
            allRecords.forEach { record ->
                val cal = Calendar.getInstance().apply { timeInMillis = record.timestamp }
                val year = cal.get(Calendar.YEAR)
                yearlyCounts[year] = (yearlyCounts[year] ?: 0) + 1
            }
            val currentYear = now.get(Calendar.YEAR)
            _yearlyTrendData.value = (currentYear - 9..currentYear).map { year ->
                year to (yearlyCounts[year] ?: 0)
            }
        }
    }

    fun loadDailyTrendForMonth(year: Int, month: Int) {
        viewModelScope.launch {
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
    }

    fun loadMonthlyTrendForYear(year: Int) {
        viewModelScope.launch {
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
            val end = cal.timeInMillis
            
            val monthlyDist = recordRepo.getDailyDistribution(start, end)
            val monthNames = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
            val monthlyCounts = mutableMapOf<String, Int>()
            monthlyDist.forEach { 
                val parts = it.date.split("-")
                if (parts.size >= 2) {
                    val m = parts[1].toIntOrNull()?.minus(1) ?: return@forEach
                    if (m in 0..11) {
                        val monthName = monthNames[m]
                        monthlyCounts[monthName] = (monthlyCounts[monthName] ?: 0) + it.count
                    }
                }
            }
            _monthlyTrendData.value = monthNames.map { it to (monthlyCounts[it] ?: 0) }
        }
    }
}
