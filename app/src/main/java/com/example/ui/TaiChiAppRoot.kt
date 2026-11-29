package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.TaiChiMasterAiRepository
import com.example.data.local.LocalTaiChiRepository
import com.example.data.local.TaiChiDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.TaiChiStyle
import com.example.data.model.UiState
import com.example.data.model.UserProgress
import com.example.data.model.tr
import com.example.data.preferences.AudioPreferencesRepository
import com.example.data.preferences.LanguagePreferencesRepository
import com.example.data.preferences.OnboardingPreferencesRepository
import com.example.data.preferences.ReminderPreferencesRepository
import com.example.ui.components.CompactAudioMiniBar
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeMenuScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.MasterChatScreen
import com.example.ui.screens.OnboardingTutorialScreen

const val ROUTE_MENU = "menu"
const val ROUTE_CHALLENGE = "challenge"
const val ROUTE_MASTER = "master"
const val ROUTE_GLOSSARY = "glossary"
const val ROUTE_JOURNAL = "journal"
const val ROUTE_LESSON = "lesson"

private data class NavTab(
    val route: String,
    val labelDe: String,
    val labelEl: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    fun label(lang: AppLanguage): String = lang.pick(labelDe, labelEl, labelEn)
}

private val mainTabs = listOf(
    NavTab(ROUTE_MENU, "Menü", "Μενού", "Menu", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_menu"),
    NavTab(ROUTE_CHALLENGE, "Dashboard", "Πίνακας", "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_tab_challenge"),
    NavTab(ROUTE_JOURNAL, "Tagebuch", "Ημερολόγιο", "Journal", Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_tab_journal"),
    NavTab(ROUTE_MASTER, "Meister", "Δάσκαλος", "Master", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_master"),
    NavTab(ROUTE_GLOSSARY, "Glossar", "Γλωσσάρι", "Glossary", Icons.Filled.Book, Icons.Outlined.Book, "nav_tab_glossary"),
)

@Composable
fun TaiChiAppRoot(
    openDailyLessonFromNotification: Boolean = false,
    onConsumeNotificationNavigation: () -> Unit = {},
) {
    val viewModel: TaiChiViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val database = TaiChiDatabase.getInstance(app.applicationContext)
                TaiChiViewModel(
                    appContext = app.applicationContext,
                    repository = LocalTaiChiRepository(database.taiChiDao()),
                    aiRepository = TaiChiMasterAiRepository(),
                    reminderRepository = ReminderPreferencesRepository(app.applicationContext),
                    audioRepository = AudioPreferencesRepository(app.applicationContext),
                    onboardingRepository = OnboardingPreferencesRepository(app.applicationContext),
                    languageRepository = LanguagePreferencesRepository(app.applicationContext),
                )
            }
        }
    )

    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val journalEntriesState by viewModel.journalEntriesState.collectAsStateWithLifecycle()
    val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()
    val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle()
    val ambientAudioState by viewModel.ambientAudioState.collectAsStateWithLifecycle()
    val activeLessonState by viewModel.activeLessonState.collectAsStateWithLifecycle()
    val slowerState by viewModel.slowerExplanationState.collectAsStateWithLifecycle()
    val tomorrowPreviewState by viewModel.tomorrowPreviewState.collectAsStateWithLifecycle()
    val dailyAffirmationState by viewModel.dailyAffirmationState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var highlightedGlossaryTermId by remember { mutableStateOf<String?>(null) }
    var pendingOpenLessonAfterOnboarding by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_MENU
    val showNavigationChrome = currentRoute != ROUTE_LESSON

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
        if (showOnboarding == null || (showOnboarding == true && progressState is UiState.Loading)) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@CompositionLocalProvider
        }

        if (showOnboarding == true && progressState is UiState.Success) {
            val onboardingProgress = (progressState as UiState.Success<UserProgress>).data
            val onboardingStyle = onboardingProgress.styleEnum()
            val onboardingDay = onboardingProgress.currentDay.toInt().coerceIn(1, 30)
            OnboardingTutorialScreen(
                initialStyle = onboardingStyle,
                currentDay = onboardingDay,
                selectedLanguage = appLanguage,
                onSelectLanguage = { viewModel.selectLanguage(it) },
                onSelectStyle = { viewModel.selectStyle(it) },
                onFinishToMenu = { chosenStyle ->
                    viewModel.completeOnboarding(chosenStyle)
                },
                onFinishAndStartLesson = { chosenStyle ->
                    viewModel.completeOnboarding(chosenStyle)
                    viewModel.openDailyLesson(chosenStyle, onboardingDay)
                    pendingOpenLessonAfterOnboarding = true
                }
            )
            return@CompositionLocalProvider
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showNavigationChrome) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (ambientAudioState.isPlaying) {
                                CompactAudioMiniBar(
                                    state = ambientAudioState,
                                    onTogglePlayback = { viewModel.toggleAmbientAudioPlayback() },
                                    onVolumeChange = { viewModel.setAmbientVolume(it) },
                                    modifier = if (useRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier
                                )
                            }
                            if (!useRail) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ) {
                                    mainTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        val tabLabel = tab.label(appLanguage)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tabLabel
                                                )
                                            },
                                            label = { Text(tabLabel) },
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (showNavigationChrome) Modifier.statusBarsPadding() else Modifier)
                ) {
                    if (showNavigationChrome && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val tabLabel = tab.label(appLanguage)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = { Text(tabLabel) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (val pState = progressState) {
                            UiState.Loading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            }

                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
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
                                                    "Fortschritt konnte nicht geladen werden",
                                                    "Δεν ήταν δυνατή η φόρτωση της προόδου",
                                                    "Could not load progress"
                                                ),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            Text(
                                                text = pState.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }

                            is UiState.Success -> {
                                val progress: UserProgress = pState.data
                                val activeStyle: TaiChiStyle = progress.styleEnum()
                                val currentDay: Int = progress.currentDay.toInt().coerceIn(1, 30)
                                val journalEntries = (journalEntriesState as? UiState.Success)?.data.orEmpty()

                                LaunchedEffect(openDailyLessonFromNotification, currentDay, activeStyle) {
                                    if (openDailyLessonFromNotification) {
                                        viewModel.openDailyLesson(activeStyle, currentDay)
                                        navController.navigate(ROUTE_LESSON) {
                                            launchSingleTop = true
                                        }
                                        onConsumeNotificationNavigation()
                                    }
                                }

                                LaunchedEffect(pendingOpenLessonAfterOnboarding) {
                                    if (pendingOpenLessonAfterOnboarding) {
                                        navController.navigate(ROUTE_LESSON) {
                                            launchSingleTop = true
                                        }
                                        pendingOpenLessonAfterOnboarding = false
                                    }
                                }

                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_MENU,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    composable(ROUTE_MENU) {
                                        HomeMenuScreen(
                                            progress = progress,
                                            journalEntries = journalEntries,
                                            reminderSettings = reminderSettings,
                                            audioState = ambientAudioState,
                                            selectedLanguage = appLanguage,
                                            onSelectLanguage = { viewModel.selectLanguage(it) },
                                            onSelectStyle = { viewModel.selectStyle(it) },
                                            onStartDayLesson = { day ->
                                                viewModel.openDailyLesson(activeStyle, day)
                                                navController.navigate(ROUTE_LESSON)
                                            },
                                            onOpenChallengeGrid = { navigateToTab(ROUTE_CHALLENGE) },
                                            onOpenJournal = { navigateToTab(ROUTE_JOURNAL) },
                                            onStartQuickRoutine = { routine ->
                                                viewModel.openQuickRoutine(activeStyle, routine)
                                                navController.navigate(ROUTE_LESSON)
                                            },
                                            onOpenGlossaryTerm = { term ->
                                                highlightedGlossaryTermId = term.id
                                                navigateToTab(ROUTE_GLOSSARY)
                                            },
                                            onOpenMasterChat = { navigateToTab(ROUTE_MASTER) },
                                            onOpenOnboarding = { viewModel.reopenOnboarding() },
                                            onToggleReminder = { viewModel.setReminderEnabled(it) },
                                            onSelectReminderTime = { hour, minute ->
                                                viewModel.updateReminderTime(hour, minute)
                                            },
                                            onToggleSkipReminderIfPracticedToday = {
                                                viewModel.setSkipReminderIfPracticedToday(it)
                                            },
                                            onSendTestReminder = { viewModel.sendTestReminder() },
                                            onToggleAudio = { viewModel.toggleAmbientAudioPlayback() },
                                            onSelectAudioTrack = { viewModel.selectAmbientTrack(it) },
                                            onAudioVolumeChange = { viewModel.setAmbientVolume(it) },
                                        )
                                    }

                                    composable(ROUTE_CHALLENGE) {
                                        ChallengeScreen(
                                            progress = progress,
                                            journalEntries = journalEntries,
                                            reminderSettings = reminderSettings,
                                            selectedLanguage = appLanguage,
                                            onSelectLanguage = { viewModel.selectLanguage(it) },
                                            onSelectDay = { day ->
                                                viewModel.openDailyLesson(activeStyle, day)
                                                navController.navigate(ROUTE_LESSON)
                                            },
                                            onOpenJournal = { navigateToTab(ROUTE_JOURNAL) },
                                            onToggleReminder = { viewModel.setReminderEnabled(it) },
                                            onSelectReminderTime = { hour, minute ->
                                                viewModel.updateReminderTime(hour, minute)
                                            },
                                            onToggleSkipReminderIfPracticedToday = {
                                                viewModel.setSkipReminderIfPracticedToday(it)
                                            },
                                            onSendTestReminder = { viewModel.sendTestReminder() },
                                        )
                                    }

                                    composable(ROUTE_MASTER) {
                                        MasterChatScreen(
                                            messages = chatMessages,
                                            isStreaming = isChatStreaming,
                                            chatError = chatError,
                                            selectedStyle = activeStyle,
                                            currentDay = currentDay,
                                            onSendMessage = { viewModel.sendMasterMessage(it) }
                                        )
                                    }

                                    composable(ROUTE_GLOSSARY) {
                                        GlossaryScreen(
                                            highlightedTermId = highlightedGlossaryTermId,
                                            onAskMasterAboutTerm = { term ->
                                                val prompt = appLanguage.pick(
                                                    "Erkläre mir bitte „${term.title}“ mit einem einfachen Bild für Anfänger.",
                                                    "Εξήγησέ μου σε παρακαλώ το «${term.title}» με μια απλή εικόνα για αρχάριους.",
                                                    "Please explain \"${term.title}\" with a simple, beginner-friendly image."
                                                )
                                                viewModel.sendMasterMessage(prompt)
                                                navigateToTab(ROUTE_MASTER)
                                            }
                                        )
                                    }

                                    composable(ROUTE_JOURNAL) {
                                        JournalScreen(
                                            journalEntriesState = journalEntriesState,
                                            currentDay = currentDay,
                                            activeStyle = activeStyle,
                                            onSaveEntry = { day, title, style, mood, level, note ->
                                                viewModel.saveJournalReflection(
                                                    dayNumber = day,
                                                    lessonTitle = title,
                                                    style = style,
                                                    mood = mood,
                                                    mindfulnessLevel = level,
                                                    note = note,
                                                )
                                            },
                                            onDeleteEntry = { entryId ->
                                                viewModel.deleteJournalEntry(entryId)
                                            }
                                        )
                                    }

                                    composable(ROUTE_LESSON) {
                                        LessonScreen(
                                            lessonState = activeLessonState,
                                            affirmationState = dailyAffirmationState,
                                            audioState = ambientAudioState,
                                            slowerState = slowerState,
                                            tomorrowPreviewState = tomorrowPreviewState,
                                            onToggleAudio = { viewModel.toggleAmbientAudioPlayback() },
                                            onSelectAudioTrack = { viewModel.selectAmbientTrack(it) },
                                            onAudioVolumeChange = { viewModel.setAmbientVolume(it) },
                                            onDismissAffirmation = { viewModel.dismissAffirmationModal() },
                                            onRefreshAffirmation = { viewModel.refreshDailyAffirmation() },
                                            onBackToMenu = {
                                                navController.popBackStack()
                                            },
                                            onRetryGenerate = {
                                                viewModel.retryActiveLesson(
                                                    fallbackStyle = activeStyle,
                                                    fallbackDay = currentDay,
                                                    forceRegenerate = true
                                                )
                                            },
                                            onMarkDone = { viewModel.markActiveLessonDone() },
                                            onExplainSlower = { viewModel.requestSlowerExplanation() },
                                            onOpenNextDay = { nextDay ->
                                                viewModel.openDailyLesson(activeStyle, nextDay)
                                            },
                                            onSaveJournalReflection = { day, title, style, mood, level, note ->
                                                viewModel.saveJournalReflection(
                                                    dayNumber = day,
                                                    lessonTitle = title,
                                                    style = style,
                                                    mood = mood,
                                                    mindfulnessLevel = level,
                                                    note = note,
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
