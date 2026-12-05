package com.ndadiscipline.tracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ndadiscipline.tracker.domain.model.AppThemeMode
import com.ndadiscipline.tracker.domain.model.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nda_discipline_preferences"
)

data class ClockAnchorState(
    val lastWallClockMillis: Long,
    val lastElapsedRealtimeMillis: Long,
    val highestObservedEpochDay: Long,
    val trackingStartEpochDay: Long
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MORNING_ENABLED = booleanPreferencesKey("morning_enabled")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val EVENING_ENABLED = booleanPreferencesKey("evening_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
        val MISSED_ENABLED = booleanPreferencesKey("missed_enabled")
        val MISSED_HOUR = intPreferencesKey("missed_hour")
        val MISSED_MINUTE = intPreferencesKey("missed_minute")

        // Anti-clock-tampering & streak anchors
        val LAST_WALL_CLOCK_MILLIS = longPreferencesKey("last_wall_clock_millis")
        val LAST_ELAPSED_REALTIME_MILLIS = longPreferencesKey("last_elapsed_realtime_millis")
        val HIGHEST_OBSERVED_EPOCH_DAY = longPreferencesKey("highest_observed_epoch_day")
        val TRACKING_START_EPOCH_DAY = longPreferencesKey("tracking_start_epoch_day")
        val RECORDED_LONGEST_STREAK = intPreferencesKey("recorded_longest_streak")
    }

    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        AppThemeMode.fromNameOrDefault(prefs[Keys.THEME_MODE] ?: AppThemeMode.TACTICAL_DARK.name)
    }

    val reminderSettings: Flow<ReminderSettings> = context.dataStore.data.map { prefs ->
        ReminderSettings(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            morningEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
            morningHour = prefs[Keys.MORNING_HOUR] ?: 6,
            morningMinute = prefs[Keys.MORNING_MINUTE] ?: 30,
            eveningEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
            eveningHour = prefs[Keys.EVENING_HOUR] ?: 21,
            eveningMinute = prefs[Keys.EVENING_MINUTE] ?: 0,
            missedEnabled = prefs[Keys.MISSED_ENABLED] ?: true,
            missedHour = prefs[Keys.MISSED_HOUR] ?: 22,
            missedMinute = prefs[Keys.MISSED_MINUTE] ?: 30
        )
    }

    val trackingStartEpochDay: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.TRACKING_START_EPOCH_DAY] ?: LocalDate.now().toEpochDay()
    }

    val recordedLongestStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECORDED_LONGEST_STREAK] ?: 0
    }

    suspend fun getReminderSettingsOnce(): ReminderSettings = reminderSettings.first()

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateReminderSettings(settings: ReminderSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.MORNING_ENABLED] = settings.morningEnabled
            prefs[Keys.MORNING_HOUR] = settings.morningHour
            prefs[Keys.MORNING_MINUTE] = settings.morningMinute
            prefs[Keys.EVENING_ENABLED] = settings.eveningEnabled
            prefs[Keys.EVENING_HOUR] = settings.eveningHour
            prefs[Keys.EVENING_MINUTE] = settings.eveningMinute
            prefs[Keys.MISSED_ENABLED] = settings.missedEnabled
            prefs[Keys.MISSED_HOUR] = settings.missedHour
            prefs[Keys.MISSED_MINUTE] = settings.missedMinute
        }
    }

    suspend fun getClockAnchorState(): ClockAnchorState? {
        val prefs = context.dataStore.data.first()
        val lastWall = prefs[Keys.LAST_WALL_CLOCK_MILLIS] ?: return null
        val lastElapsed = prefs[Keys.LAST_ELAPSED_REALTIME_MILLIS] ?: return null
        val highestDay = prefs[Keys.HIGHEST_OBSERVED_EPOCH_DAY] ?: return null
        val startDay = prefs[Keys.TRACKING_START_EPOCH_DAY] ?: highestDay
        return ClockAnchorState(
            lastWallClockMillis = lastWall,
            lastElapsedRealtimeMillis = lastElapsed,
            highestObservedEpochDay = highestDay,
            trackingStartEpochDay = startDay
        )
    }

    suspend fun saveClockAnchor(
        wallClockMillis: Long,
        elapsedRealtimeMillis: Long,
        epochDay: Long,
        initializeStartIfAbsent: Boolean = true
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_WALL_CLOCK_MILLIS] = wallClockMillis
            prefs[Keys.LAST_ELAPSED_REALTIME_MILLIS] = elapsedRealtimeMillis
            val existingHighest = prefs[Keys.HIGHEST_OBSERVED_EPOCH_DAY] ?: epochDay
            prefs[Keys.HIGHEST_OBSERVED_EPOCH_DAY] = maxOf(existingHighest, epochDay)
            if (initializeStartIfAbsent && prefs[Keys.TRACKING_START_EPOCH_DAY] == null) {
                prefs[Keys.TRACKING_START_EPOCH_DAY] = epochDay
            }
        }
    }

    suspend fun updateLongestStreakIfHigher(streak: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECORDED_LONGEST_STREAK] ?: 0
            if (streak > current) {
                prefs[Keys.RECORDED_LONGEST_STREAK] = streak
            }
        }
    }

    suspend fun resetAllTrackingAnchors(
        wallClockMillis: Long,
        elapsedRealtimeMillis: Long,
        todayEpochDay: Long
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_WALL_CLOCK_MILLIS] = wallClockMillis
            prefs[Keys.LAST_ELAPSED_REALTIME_MILLIS] = elapsedRealtimeMillis
            prefs[Keys.HIGHEST_OBSERVED_EPOCH_DAY] = todayEpochDay
            prefs[Keys.TRACKING_START_EPOCH_DAY] = todayEpochDay
            prefs[Keys.RECORDED_LONGEST_STREAK] = 0
        }
    }
}
