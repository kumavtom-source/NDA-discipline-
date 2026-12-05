package com.ndadiscipline.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ndadiscipline.tracker.NdaDisciplineApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val app = context.applicationContext as? NdaDisciplineApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val settings = container.preferencesRepository.getReminderSettingsOnce()
                container.reminderScheduler.syncSchedules(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
