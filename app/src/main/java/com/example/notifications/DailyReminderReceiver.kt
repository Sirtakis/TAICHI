package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.TaiChiDatabase
import com.example.data.model.TaiChiStyle
import com.example.data.preferences.LanguagePreferencesRepository
import com.example.data.preferences.ReminderPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val TAG = "DailyReminderReceiver"

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val action = intent?.action ?: TaiChiReminderScheduler.ACTION_DAILY_REMINDER

        if (action == TaiChiReminderScheduler.ACTION_SNOOZE_REMINDER) {
            TaiChiReminderScheduler.dismissActiveReminderNotification(appContext)
            TaiChiReminderScheduler.scheduleSnoozeReminder(
                context = appContext,
                delayMinutes = TaiChiReminderScheduler.SNOOZE_MINUTES
            )
            return
        }

        val isSnoozeTrigger = action == TaiChiReminderScheduler.ACTION_SNOOZE_TRIGGER
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = ReminderPreferencesRepository(appContext)
                val settings = repo.getCurrentSettings()
                if (settings.enabled || isSnoozeTrigger) {
                    val language = LanguagePreferencesRepository(appContext).getCurrentLanguage()
                    val dbProgress = runCatching {
                        TaiChiDatabase.getInstance(appContext).taiChiDao().getUserProgressOnce()
                    }.getOrNull()

                    val currentDay = (dbProgress?.currentDay?.toInt() ?: repo.getCachedCurrentDay())
                        .coerceIn(1, 30)
                    val style = dbProgress?.selectedStyle?.let { TaiChiStyle.fromString(it) }
                        ?: repo.getCachedStyle()

                    val alreadyPracticedToday = repo.hasPracticedToday()
                    val shouldNotify = isSnoozeTrigger || !settings.skipIfPracticedToday || !alreadyPracticedToday

                    if (shouldNotify) {
                        TaiChiReminderScheduler.showGentleReminderNotification(
                            context = appContext,
                            currentDay = currentDay,
                            style = style,
                            language = language,
                            isPreview = false
                        )
                    }

                    if (!isSnoozeTrigger && settings.enabled) {
                        TaiChiReminderScheduler.scheduleDailyReminder(
                            context = appContext,
                            hour = settings.hour,
                            minute = settings.minute
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to process daily reminder broadcast", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
