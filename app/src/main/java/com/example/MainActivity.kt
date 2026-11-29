package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.firebase.configureAppCheck
import com.example.notifications.TaiChiReminderScheduler
import com.example.ui.TaiChiAppRoot
import com.example.ui.theme.TaiChiTheme

class MainActivity : ComponentActivity() {
    private var openDailyLessonFromNotification by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase AI operations
        configureAppCheck(this, intent)
        TaiChiReminderScheduler.ensureNotificationChannel(this)
        openDailyLessonFromNotification =
            intent?.getBooleanExtra(TaiChiReminderScheduler.EXTRA_OPEN_DAILY_LESSON, false) == true

        enableEdgeToEdge()
        setContent {
            TaiChiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TaiChiAppRoot(
                        openDailyLessonFromNotification = openDailyLessonFromNotification,
                        onConsumeNotificationNavigation = {
                            openDailyLessonFromNotification = false
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!intent.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN").isNullOrEmpty()) {
            configureAppCheck(this, intent)
        }
        if (intent.getBooleanExtra(TaiChiReminderScheduler.EXTRA_OPEN_DAILY_LESSON, false)) {
            openDailyLessonFromNotification = true
        }
    }
}
