package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AmbientAudioState
import com.example.data.model.DailyAffirmationUiState
import com.example.data.model.LocalAppLanguage
import com.example.data.model.MeditativeSoundscape
import com.example.data.model.PracticeMood
import com.example.data.model.SavedLesson
import com.example.data.model.TaiChiStyle
import com.example.data.model.UiState
import com.example.data.model.tr
import com.example.ui.components.Breathing478Card
import com.example.ui.components.Breathing478FocusDialog
import com.example.ui.components.GuidedExerciseBreathTimerCard
import com.example.ui.components.JournalReflectionDialog
import com.example.ui.components.MeditativeAudioCard
import com.example.ui.components.RichFormattedText
import com.example.ui.components.TaiChiMotionFocusDialog
import com.example.ui.components.TaiChiMotionVisualizerCard
import com.example.ui.components.TaiChiMovementAnimation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lessonState: UiState<SavedLesson>,
    affirmationState: DailyAffirmationUiState?,
    audioState: AmbientAudioState,
    slowerState: UiState<String>?,
    tomorrowPreviewState: UiState<String>?,
    onToggleAudio: () -> Unit,
    onSelectAudioTrack: (MeditativeSoundscape) -> Unit,
    onAudioVolumeChange: (Float) -> Unit,
    onDismissAffirmation: () -> Unit,
    onRefreshAffirmation: () -> Unit,
    onBackToMenu: () -> Unit,
    onRetryGenerate: () -> Unit,
    onMarkDone: () -> Unit,
    onExplainSlower: () -> Unit,
    onOpenNextDay: (Int) -> Unit,
    onSaveJournalReflection: (dayNumber: Int, lessonTitle: String, style: TaiChiStyle, mood: PracticeMood, mindfulnessLevel: Int, note: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    var showBreathingFocusDialog by remember { mutableStateOf(false) }
    var showReflectionDialog by remember { mutableStateOf(false) }
    var motionFocusMovement by remember { mutableStateOf<TaiChiMovementAnimation?>(null) }

    BackHandler {
        when {
            motionFocusMovement != null -> motionFocusMovement = null
            showReflectionDialog -> showReflectionDialog = false
            showBreathingFocusDialog -> showBreathingFocusDialog = false
            affirmationState?.isModalVisible == true -> onDismissAffirmation()
            else -> onBackToMenu()
        }
    }

    val activeFocusMotion = motionFocusMovement
    if (activeFocusMotion != null) {
        TaiChiMotionFocusDialog(
            initialMovement = activeFocusMotion,
            onDismiss = { motionFocusMovement = null }
        )
    } else if (showReflectionDialog && lessonState is UiState.Success) {
        val activeLesson = lessonState.data
        val activeStyle = TaiChiStyle.fromString(activeLesson.style)
        JournalReflectionDialog(
            dayNumber = activeLesson.dayNumber.toInt(),
            lessonTitle = activeLesson.title,
            style = activeStyle,
            isPostPractice = true,
            onSave = { mood, level, note ->
                onSaveJournalReflection(
                    activeLesson.dayNumber.toInt(),
                    activeLesson.title,
                    activeStyle,
                    mood,
                    level,
                    note
                )
                showReflectionDialog = false
            },
            onDismiss = { showReflectionDialog = false }
        )
    } else if (showBreathingFocusDialog) {
        Breathing478FocusDialog(onDismiss = { showBreathingFocusDialog = false })
    } else if (affirmationState?.isModalVisible == true) {
        DailyAffirmationDialog(
            state = affirmationState,
            onRefresh = onRefreshAffirmation,
            onDismiss = onDismissAffirmation,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when (lessonState) {
                        is UiState.Success -> if (lessonState.data.dayNumber > 0) {
                            lang.pick(
                                de = "Tag ${lessonState.data.dayNumber} · Lektion",
                                el = "Ημέρα ${lessonState.data.dayNumber} · Μάθημα",
                                en = "Day ${lessonState.data.dayNumber} · Lesson",
                            )
                        } else {
                            tr("5-Minuten-Übung", "Άσκηση 5 λεπτών", "5-Minute Practice")
                        }
                        else -> tr("Tai-Chi-Lektion", "Μάθημα Τάι Τσι", "Tai Chi Lesson")
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToMenu,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Zurück zum Menü", "Επιστροφή στο μενού", "Back to menu")
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier.testTag("lesson_audio_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) {
                                Icons.Filled.GraphicEq
                            } else {
                                Icons.Outlined.MusicNote
                            },
                            contentDescription = if (audioState.isPlaying) {
                                tr("Hintergrundmusik pausieren", "Παύση μουσικής", "Pause background music")
                            } else {
                                tr("Hintergrundmusik abspielen", "Αναπαραγωγή μουσικής", "Play background music")
                            },
                            tint = if (audioState.isPlaying) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    IconButton(
                        onClick = { showBreathingFocusDialog = true },
                        modifier = Modifier.testTag("lesson_breathing_focus_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Air,
                            contentDescription = tr("4-7-8 Atem-Tool öffnen", "Άνοιγμα εργαλείου αναπνοής 4-7-8", "Open 4-7-8 breathing tool"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (lessonState is UiState.Success && lessonState.data.dayNumber > 0) {
                        IconButton(
                            onClick = onRetryGenerate,
                            modifier = Modifier.testTag("lesson_regenerate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = tr("Lektion neu formulieren", "Ανανέωση μαθήματος", "Regenerate lesson")
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (lessonState) {
                UiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(44.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = tr(
                                de = "Dein Tai-Chi-Meister bereitet die Lektion vor…",
                                el = "Ο Δάσκαλος Τάι Τσι ετοιμάζει το μάθημά σου…",
                                en = "Your Tai Chi Master is preparing the lesson…",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr(
                                de = "Atme einmal tief ein und aus, während alles bereitgestellt wird.",
                                el = "Πάρε μια βαθιά, ήρεμη αναπνοή όσο ετοιμάζεται το μάθημα.",
                                en = "Take one calm, deep breath while everything is being prepared.",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is UiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 520.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = tr(
                                        de = "Lektion konnte nicht geladen werden",
                                        el = "Δεν ήταν δυνατή η φόρτωση του μαθήματος",
                                        en = "Could not load lesson",
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = lessonState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = onRetryGenerate) {
                                        Text(tr("Erneut versuchen", "Δοκιμή ξανά", "Try again"))
                                    }
                                    OutlinedButton(onClick = onBackToMenu) {
                                        Text(tr("Zum Menü", "Στο μενού", "Back to menu"))
                                    }
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    LessonContentBody(
                        lesson = lessonState.data,
                        affirmationState = affirmationState,
                        audioState = audioState,
                        slowerState = slowerState,
                        tomorrowPreviewState = tomorrowPreviewState,
                        onToggleAudio = onToggleAudio,
                        onSelectAudioTrack = onSelectAudioTrack,
                        onAudioVolumeChange = onAudioVolumeChange,
                        onOpenBreathingFocus = { showBreathingFocusDialog = true },
                        onOpenMotionFocus = { movement -> motionFocusMovement = movement },
                        onOpenReflectionDialog = { showReflectionDialog = true },
                        onRefreshAffirmation = onRefreshAffirmation,
                        onMarkDone = {
                            onMarkDone()
                            showReflectionDialog = true
                        },
                        onExplainSlower = onExplainSlower,
                        onBackToMenu = onBackToMenu,
                        onOpenNextDay = onOpenNextDay,
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonContentBody(
    lesson: SavedLesson,
    affirmationState: DailyAffirmationUiState?,
    audioState: AmbientAudioState,
    slowerState: UiState<String>?,
    tomorrowPreviewState: UiState<String>?,
    onToggleAudio: () -> Unit,
    onSelectAudioTrack: (MeditativeSoundscape) -> Unit,
    onAudioVolumeChange: (Float) -> Unit,
    onOpenBreathingFocus: () -> Unit,
    onOpenMotionFocus: (TaiChiMovementAnimation) -> Unit,
    onOpenReflectionDialog: () -> Unit,
    onRefreshAffirmation: () -> Unit,
    onMarkDone: () -> Unit,
    onExplainSlower: () -> Unit,
    onBackToMenu: () -> Unit,
    onOpenNextDay: (Int) -> Unit,
) {
    val lang = LocalAppLanguage.current
    val style = TaiChiStyle.fromString(lesson.style)
    val initialSeconds = if (lesson.dayNumber > 0) 12 * 60 else 5 * 60
    val matchedMovement = remember(lesson.dayNumber, lesson.title) {
        TaiChiMovementAnimation.forLesson(lesson.dayNumber.toInt(), lesson.title)
    }
    var activeMovement by remember(matchedMovement) { mutableStateOf(matchedMovement) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (affirmationState != null) {
            item {
                DailyAffirmationBannerCard(
                    state = affirmationState,
                    onRefresh = onRefreshAffirmation,
                )
            }
        }
        // Header Card: Titel & Fokus + Dauer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = style.localizedName(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = lang.pick(
                                    de = "Dauer: ${lesson.durationLabel}",
                                    el = "Διάρκεια: ${lesson.durationLabel}",
                                    en = "Duration: ${lesson.durationLabel}",
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (lesson.completed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = tr("Abgeschlossen", "Ολοκληρώθηκε", "Completed"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr("Bereits abgeschlossen", "Έχει ήδη ολοκληρωθεί", "Already completed"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Animated Tai Chi Exercise Visualization matched to this lesson
        item {
            TaiChiMotionVisualizerCard(
                initialMovement = matchedMovement,
                allowMovementSwitching = true,
                onMovementChanged = { activeMovement = it },
                onOpenFocusDialog = onOpenMotionFocus
            )
        }

        // Guided Breathing Timer synchronized with the active exercise rhythm
        item {
            GuidedExerciseBreathTimerCard(
                totalSessionSeconds = initialSeconds,
                movement = activeMovement
            )
        }

        // Interactive 4-7-8 Breathing Visualizer
        item {
            Breathing478Card(onOpenFocusDialog = onOpenBreathingFocus)
        }

        // Meditative Background Music & Volume Control
        item {
            MeditativeAudioCard(
                state = audioState,
                onTogglePlayback = onToggleAudio,
                onSelectTrack = onSelectAudioTrack,
                onVolumeChange = onAudioVolumeChange,
            )
        }

        // 1. Aufwärmen (2 Min.)
        item {
            LessonPhaseCard(
                badge = tr("1. Aufwärmen (2 Min.)", "1. Προθέρμανση (2 λεπτά)", "1. Warm-up (2 min)"),
                title = tr("Gelenke weich lockern", "Απαλό χαλάρωμα αρθρώσεων", "Gently loosen joints"),
                body = lesson.warmupText,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            )
        }

        // 2. Hauptübung / Form-Teil (8 Min.)
        item {
            LessonPhaseCard(
                badge = if (lesson.dayNumber > 0) {
                    tr("2. Hauptübung / Form-Teil (8 Min.)", "2. Κύρια άσκηση / Φόρμα (8 λεπτά)", "2. Main Practice / Form (8 min)")
                } else {
                    tr("2. Hauptübung (3 Min.)", "2. Κύρια άσκηση (3 λεπτά)", "2. Main Practice (3 min)")
                },
                title = tr("Schritt für Schritt im Atemfluss", "Βήμα-βήμα στη ροή της αναπνοής", "Step by step with your breath"),
                body = lesson.mainFormText,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                highlighted = true
            )
        }

        // 3. Abschluss & Stille (2 Min.)
        item {
            LessonPhaseCard(
                badge = if (lesson.dayNumber > 0) {
                    tr("3. Abschluss & Stille (2 Min.)", "3. Κλείσιμο & Σιωπή (2 λεπτά)", "3. Closing & Stillness (2 min)")
                } else {
                    tr("3. Abschluss & Stille (1 Min.)", "3. Κλείσιμο & Σιωπή (1 λεπτό)", "3. Closing & Stillness (1 min)")
                },
                title = tr("Qi im Dantian sammeln", "Συγκέντρωση Τσι στο Νταντιάν", "Gather Qi in the Dantian"),
                body = lesson.closingText,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        }

        // Tages-Tipp
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr("Tages-Tipp für den Alltag", "Συμβουλή ημέρας για την καθημερινότητα", "Daily tip for everyday life"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        RichFormattedText(
                            markdownText = lesson.dailyTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Slower Explanation Response (when user taps "Langsamer")
        if (slowerState != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("Noch ruhiger & genauer erklärt", "Ακόμη πιο αργά & αναλυτικά", "Explained even slower & clearer"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        when (slowerState) {
                            UiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = tr(
                                            de = "Der Meister zerlegt die Bewegung in Mikro-Schritte…",
                                            el = "Ο Δάσκαλος αναλύει την κίνηση σε μικρά βήματα…",
                                            en = "The Master is breaking the movement into micro-steps…",
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    text = slowerState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is UiState.Success -> {
                                RichFormattedText(
                                    markdownText = slowerState.data,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tomorrow Preview (when user taps "Fertig")
        if (tomorrowPreviewState != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr("Vorschau auf morgen", "Προεπισκόπηση για αύριο", "Preview of tomorrow"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        when (tomorrowPreviewState) {
                            UiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text(
                                        tr("Vorschau wird geladen…", "Φόρτωση προεπισκόπησης…", "Loading preview…"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    text = tomorrowPreviewState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is UiState.Success -> {
                                RichFormattedText(
                                    markdownText = tomorrowPreviewState.data,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                val nextDay = (lesson.dayNumber.toInt() + 1).coerceAtMost(30)
                                if (lesson.dayNumber in 1L..29L) {
                                    Button(
                                        onClick = { onOpenNextDay(nextDay) },
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            lang.pick(
                                                de = "Tag $nextDay schon ansehen",
                                                el = "Προβολή Ημέρας $nextDay",
                                                en = "Preview Day $nextDay",
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Interaktive Steuerung am Ende jeder Lektion
        item {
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
                    Text(
                        text = tr("Wie möchtest du fortfahren?", "Πώς θα ήθελες να συνεχίσεις;", "How would you like to continue?"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = onMarkDone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lesson_done_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lesson.dayNumber > 0) {
                                tr(
                                    de = "Fertig · Tag abhaken & reflektieren",
                                    el = "Ολοκλήρωση · Σήμανση ημέρας & στοχασμός",
                                    en = "Done · Complete day & reflect",
                                )
                            } else {
                                tr(
                                    de = "Fertig · Übung abschließen",
                                    el = "Ολοκλήρωση άσκησης",
                                    en = "Done · Finish practice",
                                )
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenReflectionDialog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lesson_open_journal_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr("Gedanken im Tagebuch festhalten", "Καταγραφή σκέψεων στο ημερολόγιο", "Record thoughts in journal"))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExplainSlower,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lesson_slower_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SlowMotionVideo,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Langsamer", "Πιο αργά", "Slower"))
                        }
                        FilledTonalButton(
                            onClick = onBackToMenu,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lesson_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Menü", "Μενού", "Menu"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonPhaseCard(
    badge: String,
    title: String,
    body: String,
    containerColor: androidx.compose.ui.graphics.Color,
    highlighted: Boolean = false,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            RichFormattedText(
                markdownText = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DailyAffirmationDialog(
    state: DailyAffirmationUiState,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    val affirmation = state.affirmation
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("daily_affirmation_dialog"),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(64.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_master_avatar),
                        contentDescription = tr("Tai-Chi-Meister", "Δάσκαλος Τάι Τσι", "Tai Chi Master"),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Text(
                    text = "${affirmation.dayLabel} · ${tr("Tägliche Affirmation", "Καθημερινή επιβεβαίωση", "Daily Affirmation")}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (affirmation.isAiPersonalized) {
                                Icons.Outlined.AutoAwesome
                            } else {
                                Icons.Outlined.Spa
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = affirmation.theme,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Text(
                    text = lang.pick("„${affirmation.quote}“", "«${affirmation.quote}»", "“${affirmation.quote}”"),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = affirmation.breathAnchor,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                AnimatedVisibility(visible = state.refreshError != null) {
                    Text(
                        text = state.refreshError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("affirmation_begin_button")
                    ) {
                        Text(tr("In Ruhe beginnen", "Ήρεμη έναρξη", "Begin calmly"))
                    }

                    OutlinedButton(
                        onClick = onRefresh,
                        enabled = !state.isRefreshing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("affirmation_refresh_button")
                    ) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                tr(
                                    de = "Meister formuliert neue Worte…",
                                    el = "Ο Δάσκαλος ετοιμάζει νέα λόγια…",
                                    en = "Master is crafting new words…",
                                )
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr("Neue Affirmation", "Νέα επιβεβαίωση", "New affirmation"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyAffirmationBannerCard(
    state: DailyAffirmationUiState,
    onRefresh: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    val affirmation = state.affirmation
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_affirmation_banner"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (affirmation.isAiPersonalized) {
                            Icons.Outlined.AutoAwesome
                        } else {
                            Icons.Outlined.Spa
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${tr("Heutige Affirmation", "Σημερινή επιβεβαίωση", "Today's Affirmation")} · ${affirmation.theme}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !state.isRefreshing,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("lesson_affirmation_refresh_button")
                ) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = tr("Neue Affirmation laden", "Φόρτωση νέας επιβεβαίωσης", "Load new affirmation"),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Text(
                text = lang.pick("„${affirmation.quote}“", "«${affirmation.quote}»", "“${affirmation.quote}”"),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = affirmation.breathAnchor,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = state.refreshError != null) {
                Text(
                    text = state.refreshError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
