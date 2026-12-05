package com.ndadiscipline.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ndadiscipline.tracker.NdaDisciplineApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderType = ReminderType.fromAction(intent.action) ?: return
        val app = context.applicationContext as? NdaDisciplineApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val settings = container.preferencesRepository.getReminderSettingsOnce()
                if (!settings.notificationsEnabled) return@launch

                val alreadySubmittedToday =
                    container.disciplineRepository.hasInspectionForDate(LocalDate.now())

                when (reminderType) {
                    ReminderType.MORNING -> {
                        if (settings.morningEnabled) {
                            NotificationHelper.showReminder(
                                context = context,
                                notificationId = NotificationHelper.NOTIFICATION_ID_MORNING,
                                title = "Morning Briefing: Daily Targets",
                                body = "Review your personal conduct, mental, academic, and physical standards for today."
                            )
                        }
                    }

                    ReminderType.EVENING -> {
                        if (settings.eveningEnabled && !alreadySubmittedToday) {
                            NotificationHelper.showReminder(
                                context = context,
                                notificationId = NotificationHelper.NOTIFICATION_ID_EVENING,
                                title = "Evening Discipline Inspection",
                                body = "Complete and submit today's inspection honestly before the day closes."
                            )
                        }
                    }

                    ReminderType.MISSED -> {
                        if (settings.missedEnabled && !alreadySubmittedToday) {
                            NotificationHelper.showReminder(
                                context = context,
                                notificationId = NotificationHelper.NOTIFICATION_ID_MISSED,
                                title = "Inspection Pending Today",
                                body = "Today's inspection has not been logged yet. Submit before midnight to protect your streak."
                            )
                        }
                    }
                }

                // Re-arm alarm for the next calendar day
                container.reminderScheduler.syncSchedules(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
