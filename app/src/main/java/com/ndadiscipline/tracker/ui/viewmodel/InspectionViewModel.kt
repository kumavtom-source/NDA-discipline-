package com.ndadiscipline.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.data.repository.InspectionSubmitResult
import com.ndadiscipline.tracker.domain.model.ClockIntegrityStatus
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.DisciplineRule
import com.ndadiscipline.tracker.domain.model.RuleEvaluation
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.util.ComputedScoreResult
import com.ndadiscipline.tracker.domain.util.ScoreCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class InspectionUiState(
    val date: LocalDate = LocalDate.now(),
    val activeRules: List<DisciplineRule> = emptyList(),
    val submittedInspection: DailyInspectionDetail? = null,
    val draftStatuses: Map<Long, RuleStatus> = emptyMap(),
    val notes: String = "",
    val improvementPoints: String = "",
    val isEditingLocked: Boolean = false,
    val correctionReason: String = "",
    val selectedCategory: DisciplineCategory? = null,
    val clockStatus: ClockIntegrityStatus = ClockIntegrityStatus(isTampered = false),
    val feedbackMessage: String? = null,
    val lastSubmittedEpochDay: Long? = null,
    val isSubmitting: Boolean = false
) {
    val isLockedReadOnly: Boolean
        get() = submittedInspection != null && !isEditingLocked

    fun currentEvaluations(): List<RuleEvaluation> {
        if (isLockedReadOnly && submittedInspection != null) {
            return submittedInspection.entries
        }
        return activeRules.map { rule ->
            // CRITICAL: Never automatically tick any rule — default is always INCOMPLETE.
            val status = draftStatuses[rule.id] ?: RuleStatus.INCOMPLETE
            RuleEvaluation(
                ruleId = rule.id,
                ruleTitle = rule.title,
                category = rule.category,
                status = status
            )
        }
    }

    fun liveScore(): ComputedScoreResult = ScoreCalculator.calculate(currentEvaluations())
}

class InspectionViewModel(
    private val repository: DisciplineRepository
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    private val _uiState = MutableStateFlow(InspectionUiState(date = today))
    val uiState: StateFlow<InspectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultRulesSeeded()
            val clock = repository.verifyDeviceClock()
            _uiState.update { it.copy(clockStatus = clock) }

            combine(
                repository.observeActiveRules(),
                repository.observeInspectionForDate(today)
            ) { rules, existingInspection ->
                Pair(rules, existingInspection)
            }.collect { (rules, existingInspection) ->
                _uiState.update { current ->
                    // Ensure all active rules exist in draft map with INCOMPLETE default
                    val mergedDrafts = current.draftStatuses.toMutableMap()
                    rules.forEach { rule ->
                        if (!mergedDrafts.containsKey(rule.id)) {
                            mergedDrafts[rule.id] = RuleStatus.INCOMPLETE
                        }
                    }

                    current.copy(
                        activeRules = rules,
                        submittedInspection = existingInspection,
                        draftStatuses = if (existingInspection == null || current.isEditingLocked) {
                            mergedDrafts
                        } else {
                            existingInspection.entries.associate { it.ruleId to it.status }
                        },
                        notes = if (existingInspection != null && !current.isEditingLocked) {
                            existingInspection.notes
                        } else {
                            current.notes
                        },
                        improvementPoints = if (existingInspection != null && !current.isEditingLocked) {
                            existingInspection.improvementPoints
                        } else {
                            current.improvementPoints
                        }
                    )
                }
            }
        }
    }

    fun selectCategoryFilter(category: DisciplineCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleRuleCompleted(ruleId: Long) {
        if (_uiState.value.isLockedReadOnly) return
        _uiState.update { state ->
            val current = state.draftStatuses[ruleId] ?: RuleStatus.INCOMPLETE
            val next = if (current == RuleStatus.COMPLETED) {
                RuleStatus.INCOMPLETE
            } else {
                RuleStatus.COMPLETED
            }
            state.copy(draftStatuses = state.draftStatuses + (ruleId to next))
        }
    }

    fun toggleRuleNotApplicable(ruleId: Long) {
        if (_uiState.value.isLockedReadOnly) return
        _uiState.update { state ->
            val current = state.draftStatuses[ruleId] ?: RuleStatus.INCOMPLETE
            val next = if (current == RuleStatus.NOT_APPLICABLE) {
                RuleStatus.INCOMPLETE
            } else {
                RuleStatus.NOT_APPLICABLE
            }
            state.copy(draftStatuses = state.draftStatuses + (ruleId to next))
        }
    }

    fun updateNotes(value: String) {
        if (_uiState.value.isLockedReadOnly) return
        _uiState.update { it.copy(notes = value) }
    }

    fun updateImprovementPoints(value: String) {
        if (_uiState.value.isLockedReadOnly) return
        _uiState.update { it.copy(improvementPoints = value) }
    }

    fun updateCorrectionReason(value: String) {
        _uiState.update { it.copy(correctionReason = value) }
    }

    fun beginEditingLockedInspection() {
        val existing = _uiState.value.submittedInspection ?: return
        val statusMap = _uiState.value.activeRules.associate { rule ->
            val recorded = existing.entries.firstOrNull { it.ruleId == rule.id }?.status
            rule.id to (recorded ?: RuleStatus.INCOMPLETE)
        }
        _uiState.update {
            it.copy(
                isEditingLocked = true,
                draftStatuses = statusMap,
                notes = existing.notes,
                improvementPoints = existing.improvementPoints,
                correctionReason = "",
                feedbackMessage = null
            )
        }
    }

    fun cancelEditingLockedInspection() {
        val existing = _uiState.value.submittedInspection
        _uiState.update {
            it.copy(
                isEditingLocked = false,
                correctionReason = "",
                notes = existing?.notes ?: "",
                improvementPoints = existing?.improvementPoints ?: "",
                feedbackMessage = null
            )
        }
    }

    fun addCustomRule(category: DisciplineCategory, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.addCustomRule(category = category, title = clean)
            _uiState.update { it.copy(feedbackMessage = "Custom rule added to ${category.displayName}.") }
        }
    }

    fun submitOrSaveCorrection() {
        val current = _uiState.value
        if (current.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }

            val evaluations = current.currentEvaluations()
            val result = if (current.submittedInspection == null) {
                repository.submitDailyInspection(
                    date = today,
                    evaluations = evaluations,
                    notes = current.notes,
                    improvementPoints = current.improvementPoints
                )
            } else {
                repository.editLockedInspection(
                    date = today,
                    updatedEvaluations = evaluations,
                    notes = current.notes,
                    improvementPoints = current.improvementPoints,
                    correctionReason = current.correctionReason
                )
            }

            when (result) {
                is InspectionSubmitResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isEditingLocked = false,
                            correctionReason = "",
                            lastSubmittedEpochDay = today.toEpochDay(),
                            feedbackMessage = "Inspection saved and locked."
                        )
                    }
                }

                is InspectionSubmitResult.Blocked -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = result.reason
                        )
                    }
                }
            }
        }
    }

    fun consumeNavigationSignal() {
        _uiState.update { it.copy(lastSubmittedEpochDay = null) }
    }

    fun clearFeedbackMessage() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
