package com.ndadiscipline.tracker.ui.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndadiscipline.tracker.data.preferences.UserPreferencesRepository
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.domain.export.CsvReportExporter
import com.ndadiscipline.tracker.domain.export.PdfReportExporter
import com.ndadiscipline.tracker.domain.model.AppThemeMode
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.DisciplineRule
import com.ndadiscipline.tracker.domain.model.ReminderSettings
import com.ndadiscipline.tracker.domain.model.ReportPeriod
import com.ndadiscipline.tracker.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val activeRules: List<DisciplineRule> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.TACTICAL_DARK,
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val totalInspections: Int = 0
)

class SettingsViewModel(
    private val repository: DisciplineRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val reminderScheduler: ReminderScheduler,
    private val csvExporter: CsvReportExporter,
    private val pdfExporter: PdfReportExporter
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeActiveRules(),
        preferencesRepository.themeMode,
        preferencesRepository.reminderSettings,
        repository.observeStreakSummary()
    ) { rules, theme, reminders, streak ->
        SettingsUiState(
            activeRules = rules,
            themeMode = theme,
            reminderSettings = reminders,
            totalInspections = streak.totalInspections
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _exportIntent = MutableStateFlow<Intent?>(null)
    val exportIntent: StateFlow<Intent?> = _exportIntent.asStateFlow()

    fun addCustomRule(category: DisciplineCategory, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.addCustomRule(category, clean)
            _statusMessage.value = "Rule added to ${category.displayName}."
        }
    }

    fun editRule(ruleId: Long, category: DisciplineCategory, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.updateRule(ruleId, category, clean)
            _statusMessage.value = "Rule updated."
        }
    }

    fun deleteRule(ruleId: Long) {
        viewModelScope.launch {
            repository.deleteRule(ruleId)
            _statusMessage.value = "Rule removed from future inspections."
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun updateReminderSettings(updated: ReminderSettings) {
        viewModelScope.launch {
            preferencesRepository.updateReminderSettings(updated)
            reminderScheduler.syncSchedules(updated)
            _statusMessage.value = if (updated.notificationsEnabled) {
                "Reminder schedule updated."
            } else {
                "All reminders disabled."
            }
        }
    }

    fun exportAllDataCsv() {
        viewModelScope.launch {
            runCatching {
                val inspections = repository.observeAllInspections().first()
                withContext(Dispatchers.IO) {
                    val file = csvExporter.exportAllHistoryCsv(inspections)
                    csvExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportIntent.value = intent
            }.onFailure { err ->
                _statusMessage.value = "CSV export failed: ${err.message}"
            }
        }
    }

    fun exportMonthlySummaryPdf() {
        viewModelScope.launch {
            runCatching {
                val summary = repository.observePeriodReport(ReportPeriod.MONTHLY).first()
                withContext(Dispatchers.IO) {
                    val file = pdfExporter.exportPeriodPdf(summary)
                    pdfExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportIntent.value = intent
            }.onFailure { err ->
                _statusMessage.value = "PDF export failed: ${err.message}"
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _statusMessage.value = "All inspection records cleared and default 34 rules restored."
        }
    }

    fun consumeExportIntent() {
        _exportIntent.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
