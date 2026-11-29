package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AmbientAudioState
import com.example.data.model.AppLanguage
import com.example.data.model.DailyReminderSettings
import com.example.data.model.GlossaryTerm
import com.example.data.model.JournalEntry
import com.example.data.model.LocalAppLanguage
import com.example.data.model.MeditativeSoundscape
import com.example.data.model.QuickRoutineOption
import com.example.data.model.TaiChiCatalog
import com.example.data.model.TaiChiStyle
import com.example.data.model.UserProgress
import com.example.data.model.tr
import com.example.ui.components.Breathing478FocusDialog
import com.example.ui.components.ChallengeProgressDashboard
import com.example.ui.components.DailyQuoteWidgetCard
import com.example.ui.components.DailyReminderCard
import com.example.ui.components.LanguageSwitcherCard
import com.example.ui.components.MeditativeAudioCard
import com.example.ui.components.TaiChiMotionFocusDialog
import com.example.ui.components.TaiChiMotionVisualizerCard
import com.example.ui.components.TaiChiMovementAnimation
import com.example.ui.components.WeeklyMoodTrendCard

@Composable
fun HomeMenuScreen(
    progress: UserProgress,
    journalEntries: List<JournalEntry>,
    reminderSettings: DailyReminderSettings,
    audioState: AmbientAudioState,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectStyle: (TaiChiStyle) -> Unit,
    onStartDayLesson: (Int) -> Unit,
    onOpenChallengeGrid: () -> Unit,
    onOpenJournal: () -> Unit,
    onStartQuickRoutine: (QuickRoutineOption) -> Unit,
    onOpenGlossaryTerm: (GlossaryTerm) -> Unit,
    onOpenMasterChat: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onSelectReminderTime: (Int, Int) -> Unit,
    onToggleSkipReminderIfPracticedToday: (Boolean) -> Unit,
    onSendTestReminder: () -> Unit,
    onToggleAudio: () -> Unit,
    onSelectAudioTrack: (MeditativeSoundscape) -> Unit,
    onAudioVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val activeStyle = progress.styleEnum()
    val currentDay = progress.currentDay.toInt().coerceIn(1, 30)
    val completedCount = progress.completedDays.distinct().count { it in 1L..30L }
    val dayTopic = TaiChiCatalog.dayFocusTopic(currentDay, lang)
    val germanDayTopic = TaiChiCatalog.dayFocusTopics.getOrElse(currentDay - 1) { "Achtsamer Fluss" }
    val todayMovement = remember(currentDay, germanDayTopic) {
        TaiChiMovementAnimation.forLesson(currentDay, germanDayTopic)
    }
    val quickRoutines = remember(lang) { TaiChiCatalog.quickRoutines(lang) }
    val glossaryTerms = remember(lang) { TaiChiCatalog.glossaryTerms(lang) }

    var showBreathingToolDialog by remember { mutableStateOf(false) }
    var motionFocusMovement by remember { mutableStateOf<TaiChiMovementAnimation?>(null) }

    val activeFocusMotion = motionFocusMovement
    if (activeFocusMotion != null) {
        TaiChiMotionFocusDialog(
            initialMovement = activeFocusMotion,
            onDismiss = { motionFocusMovement = null }
        )
    } else if (showBreathingToolDialog) {
        Breathing478FocusDialog(onDismiss = { showBreathingToolDialog = false })
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Sanctuary Banner & Master Greeting
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(155.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_sanctuary),
                                contentDescription = tr(
                                    "Tai-Chi-Garten im Morgengrauen",
                                    "Κήπος Tai Chi την αυγή",
                                    "Tai Chi garden at dawn"
                                ),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.05f),
                                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_master_avatar),
                                        contentDescription = tr("Tai-Chi-Meister", "Δάσκαλος Tai Chi", "Tai Chi Master"),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column {
                                    Text(
                                        text = tr("Hauptmenü · Tai Chi 30", "Κύριο Μενού · Tai Chi 30", "Main Menu · Tai Chi 30"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = tr(
                                            "Willkommen im Übungsraum",
                                            "Καλώς ήρθες στον χώρο εξάσκησης",
                                            "Welcome to your practice space"
                                        ),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = tr(
                                    "In 30 ruhigen Tagen begleite ich dich Schritt für Schritt durch sanfte Bewegungen und bewusste Atmung. Wähle deinen Stil und beginne genau in deinem Tempo.",
                                    "Σε 30 ήρεμες ημέρες σε καθοδηγώ βήμα-βήμα μέσα από απαλές κινήσεις και συνειδητή αναπνοή. Επίλεξε το στυλ σου και ξεκίνα στον δικό σου ρυθμό.",
                                    "Over 30 calm days, I guide you step by step through gentle movements and mindful breathing. Choose your style and begin at your own pace."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenMasterChat,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("open_master_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("Meister fragen", "Ρώτα τον Δάσκαλο", "Ask Master"))
                                }
                                OutlinedButton(
                                    onClick = onOpenOnboarding,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_open_onboarding_button")
                                ) {
                                    Text(tr("Einführung", "Οδηγός", "Tutorial"))
                                }
                            }
                        }
                    }
                }
            }

            // Instant Language Switcher (Deutsch / Ελληνικά / English)
            item {
                LanguageSwitcherCard(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Prominent 30-Day Progress Dashboard right at the top of Home
            item {
                ChallengeProgressDashboard(
                    progress = progress,
                    onDayClick = onStartDayLesson,
                    showInteractiveGrid = false,
                    showWeekMilestones = true,
                    onStartCurrentDay = { onStartDayLesson(currentDay) },
                    onOpenFullDashboard = onOpenChallengeGrid,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Daily Tai Chi & Mindfulness Quote Dashboard Widget
            item {
                DailyQuoteWidgetCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Weekly Mood Trend Line Chart Dashboard Widget
            item {
                WeeklyMoodTrendCard(
                    entries = journalEntries,
                    onAddReflectionClick = onOpenJournal,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Interactive Tai Chi Exercise Animations Showcase
            item {
                TaiChiMotionVisualizerCard(
                    initialMovement = todayMovement,
                    allowMovementSwitching = true,
                    onOpenFocusDialog = { movement -> motionFocusMovement = movement },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 1. Stil-Auswahl
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        number = "1",
                        title = tr("Stil-Auswahl", "Επιλογή Στυλ", "Choose Your Style"),
                        subtitle = tr(
                            "Bestimme den Charakter deiner Übungen",
                            "Όρισε τον χαρακτήρα των ασκήσεών σου",
                            "Choose the character of your practice"
                        )
                    )
                    TaiChiStyle.entries.forEach { style ->
                        val isSelected = style == activeStyle
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSelectStyle(style) }
                                .testTag("style_card_${style.firestoreValue.lowercase()}"),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.SelfImprovement,
                                    contentDescription = if (isSelected) tr("Ausgewählt", "Επιλεγμένο", "Selected") else null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = style.localizedName(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = style.localizedSubtitle(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = style.localizedDescription(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. 30-Tage-Challenge starten / fortsetzen
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        number = "2",
                        title = tr(
                            "30-Tage-Challenge starten / fortsetzen",
                            "Πρόκληση 30 Ημερών",
                            "Start / Continue 30-Day Challenge"
                        ),
                        subtitle = tr(
                            "Tag 1 bis Tag 30 · ${activeStyle.localizedName(lang)}",
                            "Ημέρα 1 έως 30 · ${activeStyle.localizedName(lang)}",
                            "Day 1 to Day 30 · ${activeStyle.localizedName(lang)}"
                        )
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(
                                        "$completedCount von 30 Tagen geübt",
                                        "$completedCount από 30 ημέρες",
                                        "$completedCount of 30 days practiced"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tr(
                                        "${progress.totalPracticeMinutes} Min. gesamt",
                                        "${progress.totalPracticeMinutes} λεπτά σύνολο",
                                        "${progress.totalPracticeMinutes} min total"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (completedCount / 30f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            val completedSet = progress.completedDays.map { it.toInt() }.toSet()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..30).chunked(15).forEach { halfRow ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        halfRow.forEach { day ->
                                            val done = day in completedSet
                                            val isCurrent = day == currentDay
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(10.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            done -> MaterialTheme.colorScheme.primary
                                                            isCurrent -> MaterialTheme.colorScheme.tertiary
                                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = tr(
                                    "Nächste Einheit: Tag $currentDay",
                                    "Επόμενη συνεδρία: Ημέρα $currentDay",
                                    "Next session: Day $currentDay"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = dayTopic,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onStartDayLesson(currentDay) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("start_current_day_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (completedCount == 0) {
                                            tr("Tag $currentDay starten", "Έναρξη Ημέρας $currentDay", "Start Day $currentDay")
                                        } else {
                                            tr("Tag $currentDay fortsetzen", "Συνέχεια Ημέρας $currentDay", "Continue Day $currentDay")
                                        }
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenChallengeGrid,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("view_all_days_button")
                                ) {
                                    Text(tr("Dashboard", "Πίνακας", "Dashboard"))
                                }
                            }
                        }
                    }
                }
            }

            // Tägliche Erinnerung
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DailyReminderCard(
                        settings = reminderSettings,
                        currentDay = currentDay,
                        activeStyle = activeStyle,
                        onToggleReminder = onToggleReminder,
                        onSelectReminderTime = onSelectReminderTime,
                        onToggleSkipIfPracticedToday = onToggleSkipReminderIfPracticedToday,
                        onSendTestReminder = onSendTestReminder,
                    )
                }
            }

            // Meditative Hintergrundmusik
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MeditativeAudioCard(
                        state = audioState,
                        onTogglePlayback = onToggleAudio,
                        onSelectTrack = onSelectAudioTrack,
                        onVolumeChange = onAudioVolumeChange,
                    )
                }
            }

            // 3. Schnell-Übung (5 Minuten)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        number = "3",
                        title = tr("Schnell-Übung (5 Minuten)", "Γρήγορη Άσκηση (5 λεπτά)", "Quick Routine (5 Minutes)"),
                        subtitle = tr(
                            "Kurze Entspannung für zwischendurch",
                            "Σύντομη χαλάρωση οποιαδήποτε στιγμή",
                            "Short mindful reset anytime"
                        )
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_quick_breath),
                                contentDescription = tr(
                                    "Ruhiges Wasser und Bambus für 5-Minuten-Übungen",
                                    "Ήρεμο νερό και μπαμπού για 5λεπτες ασκήσεις",
                                    "Calm water and bamboo for 5-minute routines"
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                quickRoutines.forEach { routine ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { onStartQuickRoutine(routine) }
                                            .testTag("quick_routine_${routine.id}"),
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Timer,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = routine.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = routine.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = tr("Übung starten", "Έναρξη άσκησης", "Start routine"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { showBreathingToolDialog = true }
                                        .testTag("home_open_breathing_478_button"),
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Air,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr(
                                                    "4-7-8 Atem-Tool (Visuell)",
                                                    "Εργαλείο Αναπνοής 4-7-8",
                                                    "4-7-8 Breathing Tool (Visual)"
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = tr(
                                                    "4s Einatmen · 7s Halten · 8s Ausatmen im Kreis-Tempo",
                                                    "4δ Εισπνοή · 7δ Κράτημα · 8δ Εκπνοή σε ρυθμικό κύκλο",
                                                    "4s Inhale · 7s Hold · 8s Exhale visual pacer"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = tr(
                                                "4-7-8 Atem-Tool öffnen",
                                                "Άνοιγμα εργαλείου αναπνοής 4-7-8",
                                                "Open 4-7-8 Breathing Tool"
                                            ),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Glossar & Grundlagen
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeader(
                            number = "4",
                            title = tr("Glossar & Grundlagen", "Γλωσσάρι & Βασικές Αρχές", "Glossary & Fundamentals"),
                            subtitle = tr(
                                "Wichtige Begriffe ruhig erklärt",
                                "Βασικές έννοιες εξηγημένες απλά",
                                "Key Tai Chi principles explained calmly"
                            )
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(glossaryTerms, key = { it.id }) { term ->
                            SuggestionChip(
                                onClick = { onOpenGlossaryTerm(term) },
                                label = {
                                    Text(
                                        text = term.title,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Book,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.testTag("glossary_chip_${term.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    number: String,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
