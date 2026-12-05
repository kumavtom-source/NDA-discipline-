package com.ndadiscipline.tracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.ndadiscipline.tracker.domain.model.ReminderSettings
import java.util.Calendar

enum class ReminderType(val requestCode: Int, val actionName: String) {
    MORNING(2001, "com.ndadiscipline.tracker.ACTION_MORNING_REMINDER"),
    EVENING(2002, "com.ndadiscipline.tracker.ACTION_EVENING_REMINDER"),
    MISSED(2003, "com.ndadiscipline.tracker.ACTION_MISSED_REMINDER");

    companion object {
        fun fromAction(action: String?): ReminderType? =
            entries.firstOrNull { it.actionName == action }
    }
}

class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun syncSchedules(settings: ReminderSettings) {
        if (!settings.notificationsEnabled) {
            cancelAll()
            return
        }

        if (settings.morningEnabled) {
            scheduleDaily(ReminderType.MORNING, settings.morningHour, settings.morningMinute)
        } else {
            cancel(ReminderType.MORNING)
        }

        if (settings.eveningEnabled) {
            scheduleDaily(ReminderType.EVENING, settings.eveningHour, settings.eveningMinute)
        } else {
            cancel(ReminderType.EVENING)
        }

        if (settings.missedEnabled) {
            scheduleDaily(ReminderType.MISSED, settings.missedHour, settings.missedMinute)
        } else {
            cancel(ReminderType.MISSED)
        }
    }

    fun scheduleDaily(type: ReminderType, hour: Int, minute: Int) {
        val triggerAtMillis = computeNextTriggerMillis(hour, minute)
        val pendingIntent = buildPendingIntent(type)

        // setAndAllowWhileIdle works reliably on Android 8–15 without requiring restricted
        // SCHEDULE_EXACT_ALARM permission; ReminderReceiver re-schedules the next day's alarm.
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancel(type: ReminderType) {
        alarmManager.cancel(buildPendingIntent(type))
    }

    fun cancelAll() {
        ReminderType.entries.forEach { cancel(it) }
    }

    private fun buildPendingIntent(type: ReminderType): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = type.actionName
        }
        return PendingIntent.getBroadcast(
            context,
            type.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeNextTriggerMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }
}
