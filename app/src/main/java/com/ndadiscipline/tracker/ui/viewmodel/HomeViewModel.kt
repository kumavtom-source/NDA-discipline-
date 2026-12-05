package com.ndadiscipline.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.domain.model.ClockIntegrityStatus
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.ScoreAssessment
import com.ndadiscipline.tracker.domain.model.StreakSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val todayInspection: DailyInspectionDetail? = null,
    val totalActiveRules: Int = 0,
    val streakSummary: StreakSummary = StreakSummary(0, 0, 0),
    val clockStatus: ClockIntegrityStatus = ClockIntegrityStatus(isTampered = false),
    val isLoading: Boolean = true
) {
    val todayScore: Double
        get() = todayInspection?.score ?: 0.0

    val todayCompletedRules: Int
        get() = todayInspection?.completedCount ?: 0

    val todayApplicableRules: Int
        get() = todayInspection?.applicableCount ?: totalActiveRules

    val todayAssessment: ScoreAssessment
        get() = todayInspection?.assessment ?: ScoreAssessment.NOT_GRADED

    val dailyProgressFraction: Float
        get() = if (todayInspection != null && todayApplicableRules > 0) {
            (todayCompletedRules.toFloat() / todayApplicableRules.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

class HomeViewModel(
    private val repository: DisciplineRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val clockStatusFlow = MutableStateFlow(ClockIntegrityStatus(isTampered = false))

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeInspectionForDate(today),
        repository.observeActiveRules(),
        repository.observeStreakSummary(),
        clockStatusFlow
    ) { todayInspection, activeRules, streakSummary, clockStatus ->
        HomeUiState(
            today = today,
            todayInspection = todayInspection,
            totalActiveRules = activeRules.size,
            streakSummary = streakSummary,
            clockStatus = clockStatus,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        refreshClockIntegrity()
    }

    fun refreshClockIntegrity() {
        viewModelScope.launch {
            repository.ensureDefaultRulesSeeded()
            clockStatusFlow.value = repository.verifyDeviceClock()
        }
    }
}
