package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.TaiChiCatalog
import com.example.data.model.TaiChiStyle
import java.util.Calendar

private const val TAG = "TaiChiReminderScheduler"

object TaiChiReminderScheduler {

    const val CHANNEL_ID = "tai_chi_daily_reminder"
    const val NOTIFICATION_ID = 3001
    const val ACTION_DAILY_REMINDER = "com.example.ACTION_DAILY_TAI_CHI_REMINDER"
    const val ACTION_SNOOZE_REMINDER = "com.example.ACTION_SNOOZE_TAI_CHI_REMINDER"
    const val ACTION_SNOOZE_TRIGGER = "com.example.ACTION_SNOOZE_TAI_CHI_TRIGGER"
    const val EXTRA_OPEN_DAILY_LESSON = "extra_open_daily_lesson"
    const val SNOOZE_MINUTES = 30

    private const val REMINDER_REQUEST_CODE = 3001
    private const val SNOOZE_ACTION_REQUEST_CODE = 3002
    private const val SNOOZE_ALARM_REQUEST_CODE = 3003
    private const val START_ACTION_REQUEST_CODE = 3004
    private const val JADE_ACCENT_ARGB = 0xFF2D5A4A.toInt()

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.reminder_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.reminder_channel_description)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun areNotificationsAllowed(context: Context): Boolean {
        val managerEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!managerEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return calendar.timeInMillis
    }

    fun formatNextTriggerSummary(
        hour: Int,
        minute: Int,
        language: AppLanguage = AppLanguage.GERMAN,
        nowMillis: Long = System.currentTimeMillis(),
    ): String {
        val nextMillis = computeNextTriggerMillis(hour, minute, nowMillis)
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nextCal = Calendar.getInstance().apply { timeInMillis = nextMillis }
        val isToday = nowCal.get(Calendar.YEAR) == nextCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == nextCal.get(Calendar.DAY_OF_YEAR)
        val formattedTime = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return if (isToday) {
            language.pick(
                "Heute um $formattedTime Uhr",
                "Σήμερα στις $formattedTime",
                "Today at $formattedTime"
            )
        } else {
            language.pick(
                "Morgen um $formattedTime Uhr",
                "Αύριο στις $formattedTime",
                "Tomorrow at $formattedTime"
            )
        }
    }

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int): Long {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext)
        val triggerAtMillis = computeNextTriggerMillis(hour, minute)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager == null) {
            Log.w(TAG, "AlarmManager unavailable")
            return triggerAtMillis
        }

        val pendingIntent = buildReceiverPendingIntent(
            context = appContext,
            action = ACTION_DAILY_REMINDER,
            requestCode = REMINDER_REQUEST_CODE,
        )
        alarmManager.cancel(pendingIntent)

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
        return triggerAtMillis
    }

    fun scheduleSnoozeReminder(context: Context, delayMinutes: Int = SNOOZE_MINUTES): Long {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext)
        val triggerAtMillis = System.currentTimeMillis() + delayMinutes.coerceAtLeast(1) * 60_000L
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return triggerAtMillis

        val pendingIntent = buildReceiverPendingIntent(
            context = appContext,
            action = ACTION_SNOOZE_TRIGGER,
            requestCode = SNOOZE_ALARM_REQUEST_CODE,
        )
        alarmManager.cancel(pendingIntent)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
        return triggerAtMillis
    }

    fun cancelDailyReminder(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(
            buildReceiverPendingIntent(appContext, ACTION_DAILY_REMINDER, REMINDER_REQUEST_CODE)
        )
        alarmManager.cancel(
            buildReceiverPendingIntent(appContext, ACTION_SNOOZE_TRIGGER, SNOOZE_ALARM_REQUEST_CODE)
        )
        dismissActiveReminderNotification(appContext)
    }

    fun dismissActiveReminderNotification(context: Context) {
        NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
    }

    fun showGentleReminderNotification(
        context: Context,
        currentDay: Int,
        style: TaiChiStyle = TaiChiStyle.YANG,
        language: AppLanguage = AppLanguage.GERMAN,
        isPreview: Boolean = false,
    ): Boolean {
        val appContext = context.applicationContext
        if (!areNotificationsAllowed(appContext)) {
            Log.w(TAG, "Notification permission not granted; skipping notification")
            return false
        }

        ensureNotificationChannel(appContext)

        val safeDay = currentDay.coerceIn(1, 30)
        val dayTopic = TaiChiCatalog.dayFocusTopic(safeDay, language)
        val styleName = style.localizedName(language)
        val affirmation = TaiChiCatalog.affirmationForDay(safeDay, language)

        val openLessonIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_DAILY_LESSON, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            REMINDER_REQUEST_CODE,
            openLessonIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val startActionPendingIntent = PendingIntent.getActivity(
            appContext,
            START_ACTION_REQUEST_CODE,
            openLessonIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozePendingIntent = buildReceiverPendingIntent(
            context = appContext,
            action = ACTION_SNOOZE_REMINDER,
            requestCode = SNOOZE_ACTION_REQUEST_CODE,
        )

        val title = if (isPreview) {
            language.pick(
                "Vorschau · Tag $safeDay wartet auf dich",
                "Προεπισκόπηση · Η Ημέρα $safeDay σε περιμένει",
                "Preview · Day $safeDay is waiting for you"
            )
        } else {
            language.pick(
                "Sanfte Einladung · Tai-Chi Tag $safeDay",
                "Απαλή υπενθύμιση · Tai Chi Ημέρα $safeDay",
                "Gentle Reminder · Tai Chi Day $safeDay"
            )
        }
        val shortBody = "$dayTopic · $styleName"
        val expandedBody = language.pick(
            "Nimm dir heute 10–15 ruhige Minuten für Tag $safeDay ($dayTopic · $styleName).\n„${affirmation.quote}“",
            "Αφιέρωσε σήμερα 10–15 ήρεμα λεπτά για την Ημέρα $safeDay ($dayTopic · $styleName).\n«${affirmation.quote}»",
            "Take 10–15 calm minutes today for Day $safeDay ($dayTopic · $styleName).\n“${affirmation.quote}”"
        )
        val subText = language.pick("Tag $safeDay von 30", "Ημέρα $safeDay από 30", "Day $safeDay of 30")
        val actionStart = language.pick("Jetzt üben", "Εξάσκηση τώρα", "Practice now")
        val actionSnooze = language.pick("In $SNOOZE_MINUTES Min.", "Σε $SNOOZE_MINUTES λεπτά", "In $SNOOZE_MINUTES min")

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_lotus)
            .setColor(JADE_ACCENT_ARGB)
            .setSubText(subText)
            .setContentTitle(title)
            .setContentText(shortBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_lotus,
                actionStart,
                startActionPendingIntent
            )
            .addAction(
                0,
                actionSnooze,
                snoozePendingIntent
            )
            .build()

        return try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
            true
        } catch (se: SecurityException) {
            Log.w(TAG, "SecurityException posting reminder notification", se)
            false
        }
    }

    private fun buildReceiverPendingIntent(
        context: Context,
        action: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
