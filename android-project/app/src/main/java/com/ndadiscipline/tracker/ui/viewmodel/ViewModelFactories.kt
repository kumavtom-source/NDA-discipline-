package com.ndadiscipline.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ndadiscipline.tracker.di.AppContainer

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    repository = container.disciplineRepository
                ) as T
            }

            modelClass.isAssignableFrom(InspectionViewModel::class.java) -> {
                InspectionViewModel(
                    repository = container.disciplineRepository
                ) as T
            }

            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> {
                CalendarViewModel(
                    repository = container.disciplineRepository,
                    preferencesRepository = container.preferencesRepository
                ) as T
            }

            modelClass.isAssignableFrom(ReportsViewModel::class.java) -> {
                ReportsViewModel(
                    repository = container.disciplineRepository,
                    csvExporter = container.csvExporter,
                    pdfExporter = container.pdfExporter
                ) as T
            }

            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    repository = container.disciplineRepository,
                    preferencesRepository = container.preferencesRepository,
                    reminderScheduler = container.reminderScheduler,
                    csvExporter = container.csvExporter,
                    pdfExporter = container.pdfExporter
                ) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
