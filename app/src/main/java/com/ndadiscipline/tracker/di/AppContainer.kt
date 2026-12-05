package com.ndadiscipline.tracker.di

import android.content.Context
import com.ndadiscipline.tracker.data.local.AppDatabase
import com.ndadiscipline.tracker.data.preferences.UserPreferencesRepository
import com.ndadiscipline.tracker.data.repository.DisciplineRepository
import com.ndadiscipline.tracker.domain.export.CsvReportExporter
import com.ndadiscipline.tracker.domain.export.PdfReportExporter
import com.ndadiscipline.tracker.domain.util.ClockIntegrityGuard
import com.ndadiscipline.tracker.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext, applicationScope)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val clockIntegrityGuard: ClockIntegrityGuard by lazy {
        ClockIntegrityGuard(preferencesRepository)
    }

    val disciplineRepository: DisciplineRepository by lazy {
        DisciplineRepository(
            ruleDao = database.ruleDao(),
            inspectionDao = database.inspectionDao(),
            preferencesRepository = preferencesRepository,
            clockIntegrityGuard = clockIntegrityGuard
        )
    }

    val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(appContext)
    }

    val csvExporter: CsvReportExporter by lazy {
        CsvReportExporter(appContext)
    }

    val pdfExporter: PdfReportExporter by lazy {
        PdfReportExporter(appContext)
    }
}
