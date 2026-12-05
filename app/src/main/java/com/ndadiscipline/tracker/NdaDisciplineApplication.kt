package com.ndadiscipline.tracker

import android.app.Application
import com.ndadiscipline.tracker.di.AppContainer
import com.ndadiscipline.tracker.notifications.NotificationHelper
import kotlinx.coroutines.launch

class NdaDisciplineApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createNotificationChannel(this)

        container.applicationScope.launch {
            container.disciplineRepository.ensureDefaultRulesSeeded()
            container.disciplineRepository.verifyDeviceClock()
            val reminderSettings = container.preferencesRepository.getReminderSettingsOnce()
            container.reminderScheduler.syncSchedules(reminderSettings)
        }
    }
}
