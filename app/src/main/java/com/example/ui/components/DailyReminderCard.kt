package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.data.model.DailyReminderSettings
import com.example.data.model.LocalAppLanguage
import com.example.data.model.TaiChiCatalog
import com.example.data.model.TaiChiStyle
import com.example.data.model.tr
import com.example.notifications.TaiChiReminderScheduler

private data class TimePreset(val hour: Int, val minute: Int) {
    val label: String get() = "%02d:%02d".format(hour, minute)
}

private val gentleTimePresets = listOf(
    TimePreset(7, 30),
    TimePreset(8, 0),
    TimePreset(12, 30),
    TimePreset(18, 30),
    TimePreset(20, 0),
)

private sealed interface PendingPermissionAction {
    data object EnableDefault : PendingPermissionAction
    data class SetTime(val hour: Int, val minute: Int) : PendingPermissionAction
    data object SendTest : PendingPermissionAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReminderCard(
    settings: DailyReminderSettings,
    currentDay: Int,
    activeStyle: TaiChiStyle,
    onToggleReminder: (Boolean) -> Unit,
    onSelectReminderTime: (Int, Int) -> Unit,
    onToggleSkipIfPracticedToday: (Boolean) -> Unit,
    onSendTestReminder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current

    val safeDay = currentDay.coerceIn(1, 30)
    val dayTopic = remember(safeDay, lang) {
        TaiChiCatalog.dayFocusTopic(safeDay, lang)
    }
    val nextTriggerSummary = remember(settings.hour, settings.minute, settings.enabled, lang) {
        TaiChiReminderScheduler.formatNextTriggerSummary(settings.hour, settings.minute, language = lang)
    }

    var notificationsAllowed by remember {
        mutableStateOf(TaiChiReminderScheduler.areNotificationsAllowed(context))
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingPermissionAction?>(null) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsAllowed = TaiChiReminderScheduler.areNotificationsAllowed(context)
                if (notificationsAllowed) {
                    permissionDeniedOnce = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsAllowed = isGranted && TaiChiReminderScheduler.areNotificationsAllowed(context)
        val action = pendingAction
        pendingAction = null
        if (notificationsAllowed) {
            permissionDeniedOnce = false
            when (action) {
                PendingPermissionAction.EnableDefault -> onToggleReminder(true)
                is PendingPermissionAction.SetTime -> onSelectReminderTime(action.hour, action.minute)
                PendingPermissionAction.SendTest -> onSendTestReminder()
                null -> Unit
            }
        } else {
            permissionDeniedOnce = true
        }
    }

    fun executeWithNotificationPermission(action: PendingPermissionAction) {
        if (TaiChiReminderScheduler.areNotificationsAllowed(context)) {
            notificationsAllowed = true
            when (action) {
                PendingPermissionAction.EnableDefault -> onToggleReminder(true)
                is PendingPermissionAction.SetTime -> onSelectReminderTime(action.hour, action.minute)
                PendingPermissionAction.SendTest -> onSendTestReminder()
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionDeniedOnce = true
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_reminder_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (settings.enabled) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (settings.enabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (settings.enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (settings.enabled) {
                                Icons.Filled.NotificationsActive
                            } else {
                                Icons.Outlined.NotificationsNone
                            },
                            contentDescription = tr("Tägliche Push-Benachrichtigung", "Καθημερινή ειδοποίηση", "Daily push notification"),
                            tint = if (settings.enabled) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Tägliche Push-Erinnerung", "Καθημερινή υπενθύμιση", "Daily Push Reminder"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (settings.enabled) {
                            lang.pick(
                                de = "Nächste Erinnerung: $nextTriggerSummary",
                                el = "Επόμενη υπενθύμιση: $nextTriggerSummary",
                                en = "Next reminder: $nextTriggerSummary",
                            )
                        } else {
                            lang.pick(
                                de = "Sanfte Einladung zu deiner Übung für Tag $safeDay",
                                el = "Απαλή πρόσκληση για την άσκηση της Ημέρας $safeDay",
                                en = "Gentle invitation for your Day $safeDay practice",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (settings.enabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            executeWithNotificationPermission(PendingPermissionAction.EnableDefault)
                        } else {
                            onToggleReminder(false)
                        }
                    },
                    modifier = Modifier.testTag("reminder_toggle_switch")
                )
            }

            // Live current-day notification preview banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = lang.pick(
                                de = "Sanfte Einladung · Tai-Chi Tag $safeDay",
                                el = "Απαλή πρόσκληση · Τάι Τσι Ημέρα $safeDay",
                                en = "Gentle invitation · Tai Chi Day $safeDay",
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$dayTopic · ${activeStyle.localizedName(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = lang.pick(
                                de = "Tippen öffnet direkt Tag $safeDay · inkl. 30-Min.-Schlummerfunktion",
                                el = "Το άγγιγμα ανοίγει την Ημέρα $safeDay · με αναβολή 30 λεπτών",
                                en = "Tap opens Day $safeDay directly · incl. 30-min snooze",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Chosen time display & picker trigger
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { showTimePicker = true }
                    .testTag("reminder_pick_time_button"),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr("Gewählte Uhrzeit", "Επιλεγμένη ώρα", "Selected time"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lang.pick(
                                    de = "${settings.formattedTime()} Uhr",
                                    el = settings.formattedTime(),
                                    en = settings.formattedTime(),
                                ),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(tr("Uhrzeit wählen", "Επιλογή ώρας", "Choose time"))
                    }
                }
            }

            // Quick time presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("Beliebte Tageszeiten", "Δημοφιλείς ώρες", "Popular times"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(gentleTimePresets, key = { it.label }) { preset ->
                        val isSelected = settings.hour == preset.hour && settings.minute == preset.minute
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                executeWithNotificationPermission(
                                    PendingPermissionAction.SetTime(preset.hour, preset.minute)
                                )
                            },
                            label = {
                                Text(
                                    if (lang == AppLanguage.GERMAN) "${preset.label} Uhr" else preset.label
                                )
                            },
                            modifier = Modifier.testTag("reminder_preset_${preset.hour}_${preset.minute}")
                        )
                    }
                }
            }

            // Smart gentle toggle: skip if already practiced today
            AnimatedVisibility(visible = settings.enabled) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    de = "Pausieren, wenn heute geübt",
                                    el = "Παύση αν εξασκήθηκες σήμερα",
                                    en = "Skip if already practiced today",
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tr(
                                    de = "Keine unnötige Mitteilung, wenn du deine Einheit heute schon beendet hast.",
                                    el = "Καμία περιττή ειδοποίηση αν έχεις ήδη ολοκληρώσει τη σημερινή σου άσκηση.",
                                    en = "No unnecessary alert once you have already finished today's session.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.skipIfPracticedToday,
                            onCheckedChange = onToggleSkipIfPracticedToday,
                            modifier = Modifier.testTag("reminder_skip_if_done_switch")
                        )
                    }
                }
            }

            // Permission notice when blocked/denied
            AnimatedVisibility(visible = !notificationsAllowed && (permissionDeniedOnce || settings.enabled)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(
                                    de = "Benachrichtigungen sind noch deaktiviert. Erlaube Mitteilungen, damit dich deine tägliche Erinnerung erreichen kann.",
                                    el = "Οι ειδοποιήσεις είναι απενεργοποιημένες. Επίτρεψέ τες για να λαμβάνεις την καθημερινή υπενθύμιση.",
                                    en = "Notifications are currently disabled. Allow notifications so your daily reminder can reach you.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(tr("Benachrichtigungen erlauben", "Ενεργοποίηση ειδοποιήσεων", "Allow notifications"))
                        }
                    }
                }
            }

            // Test notification button (always accessible so user can preview immediately)
            OutlinedButton(
                onClick = {
                    executeWithNotificationPermission(PendingPermissionAction.SendTest)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reminder_test_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    lang.pick(
                        de = "Sanfte Testerinnerung für Tag $safeDay senden",
                        el = "Αποστολή δοκιμαστικής υπενθύμισης (Ημέρα $safeDay)",
                        en = "Send gentle test reminder for Day $safeDay",
                    )
                )
            }
        }
    }

    if (showTimePicker) {
        ReminderTimePickerDialog(
            initialHour = settings.hour,
            initialMinute = settings.minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                showTimePicker = false
                executeWithNotificationPermission(PendingPermissionAction.SetTime(hour, minute))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("reminder_time_picker_dialog"),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = tr("Erinnerungszeit festlegen", "Ορισμός ώρας υπενθύμισης", "Set reminder time"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tr(
                        de = "Wähle eine ruhige, feste Uhrzeit für deine tägliche Tai-Chi-Einheit.",
                        el = "Διάλεξε μια ήρεμη, σταθερή ώρα για την καθημερινή σου άσκηση Τάι Τσι.",
                        en = "Choose a calm, regular time for your daily Tai Chi session.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TimePicker(state = timePickerState)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(tr("Abbrechen", "Ακύρωση", "Cancel"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reminder_time_confirm_button")
                    ) {
                        Text(tr("Übernehmen", "Αποθήκευση", "Apply"))
                    }
                }
            }
        }
    }
}
