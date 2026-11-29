package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.preferences.ReminderPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val TAG = "BootCompletedReceiver"

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val supportedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
        if (action !in supportedActions) {
            return
        }

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = ReminderPreferencesRepository(appContext).getCurrentSettings()
                if (settings.enabled) {
                    TaiChiReminderScheduler.scheduleDailyReminder(
                        context = appContext,
                        hour = settings.hour,
                        minute = settings.minute
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to reschedule reminder on boot/update", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
