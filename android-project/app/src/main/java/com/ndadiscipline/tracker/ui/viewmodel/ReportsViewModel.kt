package com.ndadiscipline.tracker.ui.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.domain.export.CsvReportExporter
import com.ndadiscipline.tracker.domain.export.PdfReportExporter
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.PeriodReportSummary
import com.ndadiscipline.tracker.domain.model.ReportPeriod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class ExportEvent(
    val shareIntent: Intent,
    val message: String
)

class ReportsViewModel(
    private val repository: DisciplineRepository,
    private val csvExporter: CsvReportExporter,
    private val pdfExporter: PdfReportExporter
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(ReportPeriod.WEEKLY)
    val selectedPeriod: StateFlow<ReportPeriod> = _selectedPeriod.asStateFlow()

    private val _exportEvent = MutableStateFlow<ExportEvent?>(null)
    val exportEvent: StateFlow<ExportEvent?> = _exportEvent.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val reportSummary: StateFlow<PeriodReportSummary?> = _selectedPeriod
        .flatMapLatest { period ->
            repository.observePeriodReport(period)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun selectPeriod(period: ReportPeriod) {
        _selectedPeriod.value = period
    }

    fun observeDailyReport(epochDay: Long): Flow<DailyInspectionDetail?> =
        repository.observeInspectionForDate(LocalDate.ofEpochDay(epochDay))

    fun exportCurrentPeriodPdf() {
        val summary = reportSummary.value ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val file = pdfExporter.exportPeriodPdf(summary)
                    pdfExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportEvent.value = ExportEvent(
                    shareIntent = intent,
                    message = "${summary.period.label} PDF report ready."
                )
            }.onFailure { err ->
                _errorMessage.value = "Failed to export PDF: ${err.message}"
            }
        }
    }

    fun exportCurrentPeriodCsv() {
        val summary = reportSummary.value ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val file = csvExporter.exportPeriodCsv(summary)
                    csvExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportEvent.value = ExportEvent(
                    shareIntent = intent,
                    message = "${summary.period.label} CSV report ready."
                )
            }.onFailure { err ->
                _errorMessage.value = "Failed to export CSV: ${err.message}"
            }
        }
    }

    fun exportDailyPdf(detail: DailyInspectionDetail) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val file = pdfExporter.exportDailyPdf(detail)
                    pdfExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportEvent.value = ExportEvent(
                    shareIntent = intent,
                    message = "Daily inspection PDF ready."
                )
            }.onFailure { err ->
                _errorMessage.value = "Failed to export daily PDF: ${err.message}"
            }
        }
    }

    fun exportDailyCsv(detail: DailyInspectionDetail) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val file = csvExporter.exportDailyCsv(detail)
                    csvExporter.createShareIntent(file)
                }
            }.onSuccess { intent ->
                _exportEvent.value = ExportEvent(
                    shareIntent = intent,
                    message = "Daily inspection CSV ready."
                )
            }.onFailure { err ->
                _errorMessage.value = "Failed to export daily CSV: ${err.message}"
            }
        }
    }

    fun consumeExportEvent() {
        _exportEvent.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
