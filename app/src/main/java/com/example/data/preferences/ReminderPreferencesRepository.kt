package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DailyReminderSettings
import com.example.data.model.TaiChiStyle
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tai_chi_reminder_prefs"
)

class ReminderPreferencesRepository(private val context: Context) {

    private object Keys {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val SKIP_IF_PRACTICED_TODAY = booleanPreferencesKey("skip_if_practiced_today")
        val CACHED_CURRENT_DAY = intPreferencesKey("cached_current_day")
        val CACHED_STYLE = stringPreferencesKey("cached_style")
        val LAST_PRACTICED_DAY_KEY = intPreferencesKey("last_practiced_day_key")
    }

    val reminderSettings: Flow<DailyReminderSettings> = context.reminderDataStore.data.map { prefs ->
        DailyReminderSettings(
            enabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            hour = (prefs[Keys.REMINDER_HOUR] ?: 8).coerceIn(0, 23),
            minute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            skipIfPracticedToday = prefs[Keys.SKIP_IF_PRACTICED_TODAY] ?: true,
        )
    }

    suspend fun getCurrentSettings(): DailyReminderSettings = reminderSettings.first()

    suspend fun saveReminderSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        skipIfPracticedToday: Boolean? = null,
    ) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
            if (skipIfPracticedToday != null) {
                prefs[Keys.SKIP_IF_PRACTICED_TODAY] = skipIfPracticedToday
            }
        }
    }

    suspend fun saveSkipIfPracticedToday(skip: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.SKIP_IF_PRACTICED_TODAY] = skip
        }
    }

    suspend fun cacheCurrentProgress(dayNumber: Int, style: TaiChiStyle) {
        val safeDay = dayNumber.coerceIn(1, 30)
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.CACHED_CURRENT_DAY] = safeDay
            prefs[Keys.CACHED_STYLE] = style.firestoreValue
        }
    }

    suspend fun getCachedCurrentDay(): Int {
        val prefs = context.reminderDataStore.data.first()
        return (prefs[Keys.CACHED_CURRENT_DAY] ?: 1).coerceIn(1, 30)
    }

    suspend fun getCachedStyle(): TaiChiStyle {
        val prefs = context.reminderDataStore.data.first()
        return TaiChiStyle.fromString(prefs[Keys.CACHED_STYLE])
    }

    suspend fun markPracticedToday() {
        val todayKey = currentCalendarDayKey()
        context.reminderDataStore.edit { prefs ->
            prefs[Keys.LAST_PRACTICED_DAY_KEY] = todayKey
        }
    }

    suspend fun hasPracticedToday(): Boolean {
        val prefs = context.reminderDataStore.data.first()
        return prefs[Keys.LAST_PRACTICED_DAY_KEY] == currentCalendarDayKey()
    }

    companion object {
        fun currentCalendarDayKey(calendar: Calendar = Calendar.getInstance()): Int {
            return calendar.get(Calendar.YEAR) * 366 + calendar.get(Calendar.DAY_OF_YEAR)
        }
    }
}
