package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WeekDateInfo(
    val dayIndex: Int,
    val dayName: String,
    val dateStr: String,
    val displayDate: String
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: QuranRepository

    val daysArabic = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
    val monthsArabic = listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")

    // Navigation and screen views
    private val _activeTab = MutableStateFlow("main_page") // main_page, edit_page, calendar_page
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Week days calculation (Saturday to Friday)
    private val _currentWeekDates = MutableStateFlow<List<WeekDateInfo>>(emptyList())
    val currentWeekDates: StateFlow<List<WeekDateInfo>> = _currentWeekDates.asStateFlow()

    // Selected active day index (0 = Sat, 6 = Fri)
    private val _selectedDayIndex = MutableStateFlow(0)
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

    // Calendar active month/year state
    private val _calendarDate = MutableStateFlow(Calendar.getInstance())
    val calendarDate: StateFlow<Calendar> = _calendarDate.asStateFlow()

    // Selected calendar date string for preview
    private val _selectedCalendarDateStr = MutableStateFlow<String?>(null)
    val selectedCalendarDateStr: StateFlow<String?> = _selectedCalendarDateStr.asStateFlow()

    // Core data streams from Room
    val baseSchedule: StateFlow<List<BaseSchedule>>
    val allHistory: StateFlow<List<HistoryTracking>>

    init {
        val database = QuranDatabase.getDatabase(application)
        repository = QuranRepository(database.quranDao())

        baseSchedule = repository.baseSchedule.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allHistory = repository.allHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed default days if first run
        viewModelScope.launch {
            repository.baseSchedule.collect { list ->
                if (list.isEmpty()) {
                    val defaultList = daysArabic.mapIndexed { index, name ->
                        BaseSchedule(
                            dayIndex = index,
                            dayName = name,
                            isRest = false,
                            isConfigured = false,
                            memSurah = "",
                            memRange = "",
                            nearSurah = "",
                            nearRange = "",
                            farSurah = "",
                            farRange = ""
                        )
                    }
                    repository.insertBaseSchedule(defaultList)
                }
            }
        }

        // Initialize week dates
        calculateWeekDates()
        selectToday()
    }

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    private fun calculateWeekDates() {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        
        // Saturday is day index 7 in standard Calendar, Sunday is 1, etc.
        val daysToSubtract = when (dayOfWeek) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
        
        calendar.add(Calendar.DAY_OF_YEAR, -daysToSubtract)
        val weekDates = mutableListOf<WeekDateInfo>()
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        
        val tempCalendar = calendar.clone() as Calendar
        for (i in 0 until 7) {
            val date = tempCalendar.time
            val dNum = tempCalendar.get(Calendar.DAY_OF_MONTH)
            val mNum = tempCalendar.get(Calendar.MONTH)
            
            weekDates.add(
                WeekDateInfo(
                    dayIndex = i,
                    dayName = daysArabic[i],
                    dateStr = sdfKey.format(date),
                    displayDate = "$dNum ${monthsArabic[mNum]}"
                )
            )
            tempCalendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        _currentWeekDates.value = weekDates
    }

    private fun selectToday() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = sdf.format(Date())
        val index = _currentWeekDates.value.indexOfFirst { it.dateStr == todayStr }
        _selectedDayIndex.value = if (index != -1) index else 0
    }

    fun selectDay(index: Int) {
        _selectedDayIndex.value = index
    }

    // Toggle tasks on current day
    fun toggleTask(type: String, completed: Boolean) {
        val activeIndex = _selectedDayIndex.value
        val activeDayInfo = _currentWeekDates.value.getOrNull(activeIndex) ?: return
        val base = baseSchedule.value.getOrNull(activeIndex) ?: return

        viewModelScope.launch {
            val existing = repository.getHistoryForDate(activeDayInfo.dateStr)
            val updated = if (existing != null) {
                when (type) {
                    "mem" -> existing.copy(memDone = completed)
                    "near" -> existing.copy(nearDone = completed)
                    "far" -> existing.copy(farDone = completed)
                    else -> existing
                }
            } else {
                HistoryTracking(
                    dateStr = activeDayInfo.dateStr,
                    dayName = activeDayInfo.dayName,
                    dayIndex = activeIndex,
                    isRest = base.isRest,
                    isConfigured = base.isConfigured,
                    memSurah = base.memSurah,
                    memRange = base.memRange,
                    memDone = if (type == "mem") completed else false,
                    nearSurah = base.nearSurah,
                    nearRange = base.nearRange,
                    nearDone = if (type == "near") completed else false,
                    farSurah = base.farSurah,
                    farRange = base.farRange,
                    farDone = if (type == "far") completed else false
                )
            }
            repository.insertHistory(updated)
        }
    }

    // Toggle rest day
    fun toggleRestDay(isRest: Boolean) {
        val activeIndex = _selectedDayIndex.value
        val activeDayInfo = _currentWeekDates.value.getOrNull(activeIndex) ?: return
        val base = baseSchedule.value.getOrNull(activeIndex) ?: return

        viewModelScope.launch {
            // Update local weekly base config
            val updatedBase = base.copy(isRest = isRest, isConfigured = true)
            repository.insertBaseScheduleSingle(updatedBase)

            // Update specific historical date track
            val existing = repository.getHistoryForDate(activeDayInfo.dateStr)
            val updatedHistory = if (existing != null) {
                existing.copy(isRest = isRest, isConfigured = true)
            } else {
                HistoryTracking(
                    dateStr = activeDayInfo.dateStr,
                    dayName = activeDayInfo.dayName,
                    dayIndex = activeIndex,
                    isRest = isRest,
                    isConfigured = true,
                    memSurah = base.memSurah,
                    memRange = base.memRange,
                    memDone = false,
                    nearSurah = base.nearSurah,
                    nearRange = base.nearRange,
                    nearDone = false,
                    farSurah = base.farSurah,
                    farRange = base.farRange,
                    farDone = false
                )
            }
            repository.insertHistory(updatedHistory)
        }
    }

    // Save customized template plan for a weekday
    fun saveCustomPlan(
        dayIdx: Int,
        memSurah: String, memRange: String,
        nearSurah: String, nearRange: String,
        farSurah: String, farRange: String
    ) {
        viewModelScope.launch {
            val base = baseSchedule.value.getOrNull(dayIdx) ?: return@launch
            val updatedBase = base.copy(
                memSurah = memSurah,
                memRange = memRange,
                nearSurah = nearSurah,
                nearRange = nearRange,
                farSurah = farSurah,
                farRange = farRange,
                isConfigured = true,
                isRest = false
            )
            repository.insertBaseScheduleSingle(updatedBase)

            // Clear any specific date tracked on this weekday in the current week to let it regenerate
            _currentWeekDates.value.forEach { item ->
                val cal = Calendar.getInstance()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                cal.time = sdf.parse(item.dateStr) ?: Date()
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val mappedIdx = when (dayOfWeek) {
                    Calendar.SATURDAY -> 0
                    Calendar.SUNDAY -> 1
                    Calendar.MONDAY -> 2
                    Calendar.TUESDAY -> 3
                    Calendar.WEDNESDAY -> 4
                    Calendar.THURSDAY -> 5
                    Calendar.FRIDAY -> 6
                    else -> 0
                }
                if (mappedIdx == dayIdx) {
                    repository.deleteHistoryForDate(item.dateStr)
                }
            }
        }
    }

    // Reset/delete plan for a day
    fun deleteDayPlan(dayIdx: Int) {
        viewModelScope.launch {
            val base = baseSchedule.value.getOrNull(dayIdx) ?: return@launch
            val clearedBase = BaseSchedule(
                dayIndex = dayIdx,
                dayName = daysArabic[dayIdx],
                isRest = false,
                isConfigured = false,
                memSurah = "",
                memRange = "",
                nearSurah = "",
                nearRange = "",
                farSurah = "",
                farRange = ""
            )
            repository.insertBaseScheduleSingle(clearedBase)

            // Clear history for that active date of the week
            val activeDayInfo = _currentWeekDates.value.getOrNull(dayIdx)
            if (activeDayInfo != null) {
                repository.deleteHistoryForDate(activeDayInfo.dateStr)
            }
        }
    }

    // Calendar navigation
    fun changeMonth(direction: Int) {
        val current = _calendarDate.value.clone() as Calendar
        current.add(Calendar.MONTH, direction)
        _calendarDate.value = current
    }

    fun selectCalendarDayStr(dateStr: String) {
        _selectedCalendarDateStr.value = dateStr
    }
}
