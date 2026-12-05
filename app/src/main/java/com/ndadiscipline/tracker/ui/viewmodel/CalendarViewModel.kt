package com.ndadiscipline.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndadiscipline.tracker.data.preferences.UserPreferencesRepository
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.StreakSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

enum class CalendarDayState {
    COMPLETED,
    MISSED,
    FUTURE,
    TODAY_PENDING,
    BEFORE_TRACKING
}

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val trackingStartDate: LocalDate = LocalDate.now(),
    val inspectionsByDate: Map<LocalDate, DailyInspectionDetail> = emptyMap(),
    val streakSummary: StreakSummary = StreakSummary(0, 0, 0)
) {
    val selectedInspection: DailyInspectionDetail?
        get() = inspectionsByDate[selectedDate]

    fun stateForDate(date: LocalDate): CalendarDayState {
        return when {
            inspectionsByDate.containsKey(date) -> CalendarDayState.COMPLETED
            date.isAfter(today) -> CalendarDayState.FUTURE
            date == today -> CalendarDayState.TODAY_PENDING
            date.isBefore(trackingStartDate) -> CalendarDayState.BEFORE_TRACKING
            else -> CalendarDayState.MISSED
        }
    }
}

class CalendarViewModel(
    repository: DisciplineRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val displayedMonthFlow = MutableStateFlow(YearMonth.now())
    private val selectedDateFlow = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<CalendarUiState> = combine(
        displayedMonthFlow,
        selectedDateFlow,
        repository.observeAllInspections(),
        repository.observeStreakSummary(),
        preferencesRepository.trackingStartEpochDay
    ) { month, selectedDate, allInspections, streak, startEpochDay ->
        CalendarUiState(
            displayedMonth = month,
            selectedDate = selectedDate,
            today = LocalDate.now(),
            trackingStartDate = LocalDate.ofEpochDay(startEpochDay),
            inspectionsByDate = allInspections.associateBy { it.date },
            streakSummary = streak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun previousMonth() {
        displayedMonthFlow.value = displayedMonthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        displayedMonthFlow.value = displayedMonthFlow.value.plusMonths(1)
    }

    fun jumpToToday() {
        val now = LocalDate.now()
        displayedMonthFlow.value = YearMonth.from(now)
        selectedDateFlow.value = now
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }
}
