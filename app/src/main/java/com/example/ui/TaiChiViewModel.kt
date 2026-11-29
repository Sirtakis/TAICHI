package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TaiChiAmbientAudioPlayer
import com.example.data.firebase.TaiChiMasterAiRepository
import com.example.data.local.LocalTaiChiRepository
import com.example.data.model.AmbientAudioState
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DailyAffirmationUiState
import com.example.data.model.DailyReminderSettings
import com.example.data.model.JournalEntry
import com.example.data.model.MeditativeSoundscape
import com.example.data.model.PracticeMood
import com.example.data.model.QuickRoutineOption
import com.example.data.model.SavedLesson
import com.example.data.model.TaiChiCatalog
import com.example.data.model.TaiChiStyle
import com.example.data.model.UiState
import com.example.data.model.UserProgress
import com.example.data.preferences.AudioPreferencesRepository
import com.example.data.preferences.LanguagePreferencesRepository
import com.example.data.preferences.OnboardingPreferencesRepository
import com.example.data.preferences.ReminderPreferencesRepository
import com.example.notifications.TaiChiReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "TaiChiViewModel"

class TaiChiViewModel(
    private val appContext: Context,
    private val repository: LocalTaiChiRepository,
    private val aiRepository: TaiChiMasterAiRepository,
    private val reminderRepository: ReminderPreferencesRepository,
    private val audioRepository: AudioPreferencesRepository,
    private val onboardingRepository: OnboardingPreferencesRepository,
    private val languageRepository: LanguagePreferencesRepository,
) : ViewModel() {

    val appLanguage: StateFlow<AppLanguage> = languageRepository.appLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppLanguage.GERMAN
        )

    val progressState: StateFlow<UiState<UserProgress>> = repository.observeUserProgress()
        .onEach { progress ->
            reminderRepository.cacheCurrentProgress(
                dayNumber = progress.currentDay.toInt(),
                style = progress.styleEnum()
            )
        }
        .map<UserProgress, UiState<UserProgress>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing user progress", error)
            emit(UiState.Error(error.message ?: "Fortschritt konnte nicht geladen werden."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    val reminderSettings: StateFlow<DailyReminderSettings> = reminderRepository.reminderSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DailyReminderSettings()
        )

    val lessonsState: StateFlow<UiState<List<SavedLesson>>> = repository.observeLessons()
        .map<List<SavedLesson>, UiState<List<SavedLesson>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing saved lessons", error)
            emit(UiState.Error(error.message ?: "Lektionen konnten nicht geladen werden."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    val journalEntriesState: StateFlow<UiState<List<JournalEntry>>> = repository.observeJournalEntries()
        .map<List<JournalEntry>, UiState<List<JournalEntry>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing journal entries", error)
            emit(UiState.Error(error.message ?: "Tagebuch konnte nicht geladen werden."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    private val _manualOnboardingOpen = MutableStateFlow(false)

    val showOnboarding: StateFlow<Boolean?> = combine(
        onboardingRepository.isOnboardingCompleted,
        _manualOnboardingOpen
    ) { completed, manualOpen ->
        !completed || manualOpen
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = null
    )

    private val _activeLessonState = MutableStateFlow<UiState<SavedLesson>>(UiState.Loading)
    val activeLessonState: StateFlow<UiState<SavedLesson>> = _activeLessonState.asStateFlow()

    private val _activeLessonId = MutableStateFlow("")
    val activeLessonId: StateFlow<String> = _activeLessonId.asStateFlow()

    private val _slowerExplanationState = MutableStateFlow<UiState<String>?>(null)
    val slowerExplanationState: StateFlow<UiState<String>?> = _slowerExplanationState.asStateFlow()

    private val _tomorrowPreviewState = MutableStateFlow<UiState<String>?>(null)
    val tomorrowPreviewState: StateFlow<UiState<String>?> = _tomorrowPreviewState.asStateFlow()

    private val _dailyAffirmationState = MutableStateFlow<DailyAffirmationUiState?>(null)
    val dailyAffirmationState: StateFlow<DailyAffirmationUiState?> = _dailyAffirmationState.asStateFlow()

    private var activeDayForAffirmation: Int = 1
    private var activeStyleForAffirmation: TaiChiStyle = TaiChiStyle.YANG
    private var activeLessonRequest: ActiveLessonRequest? = null

    private sealed interface ActiveLessonRequest {
        data class Daily(val style: TaiChiStyle, val dayNumber: Int) : ActiveLessonRequest
        data class Quick(val style: TaiChiStyle, val routine: QuickRoutineOption) : ActiveLessonRequest
    }

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "initial_greeting",
                isFromMaster = true,
                text = TaiChiCatalog.initialMasterGreeting
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _ambientAudioState = MutableStateFlow(AmbientAudioState())
    val ambientAudioState: StateFlow<AmbientAudioState> = _ambientAudioState.asStateFlow()

    private val audioPlayer = TaiChiAmbientAudioPlayer(appContext)
    private var volumeSaveJob: Job? = null

    private var lessonJob: Job? = null
    private var chatJob: Job? = null

    init {
        TaiChiReminderScheduler.ensureNotificationChannel(appContext)
        viewModelScope.launch {
            appLanguage.collect { lang ->
                _chatMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == "initial_greeting") {
                            msg.copy(text = TaiChiCatalog.initialMasterGreeting(lang))
                        } else msg
                    }
                }
            }
        }
        audioPlayer.onExternalPauseListener = {
            _ambientAudioState.update { it.copy(isPlaying = false) }
        }
        viewModelScope.launch {
            val audioPrefs = audioRepository.getCurrentPreferences()
            audioPlayer.setTrack(audioPrefs.track)
            audioPlayer.setVolume(audioPrefs.volume)
            _ambientAudioState.update {
                it.copy(selectedTrack = audioPrefs.track, volume = audioPrefs.volume)
            }
        }
        viewModelScope.launch {
            val result = repository.ensureUserProgressInitialized()
            if (result.isFailure) {
                Log.w(TAG, "Could not initialize local user progress", result.exceptionOrNull())
            }
            val savedReminder = reminderRepository.getCurrentSettings()
            if (savedReminder.enabled) {
                TaiChiReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    hour = savedReminder.hour,
                    minute = savedReminder.minute
                )
            }
        }
    }

    fun toggleAmbientAudioPlayback() {
        val current = _ambientAudioState.value
        if (current.isPlaying) {
            audioPlayer.pause()
            _ambientAudioState.update { it.copy(isPlaying = false) }
        } else {
            audioPlayer.setTrack(current.selectedTrack)
            audioPlayer.setVolume(current.volume)
            val started = audioPlayer.start()
            _ambientAudioState.update { it.copy(isPlaying = started) }
            if (!started) {
                _snackbarMessage.value = "Audio-Fokus konnte nicht aktiviert werden."
            }
        }
    }

    fun selectAmbientTrack(track: MeditativeSoundscape) {
        audioPlayer.setTrack(track)
        _ambientAudioState.update { it.copy(selectedTrack = track) }
        viewModelScope.launch {
            audioRepository.saveTrack(track)
        }
    }

    fun setAmbientVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioPlayer.setVolume(clamped)
        _ambientAudioState.update { it.copy(volume = clamped) }
        volumeSaveJob?.cancel()
        volumeSaveJob = viewModelScope.launch {
            delay(250L)
            audioRepository.saveVolume(clamped)
        }
    }

    fun selectLanguage(language: AppLanguage) {
        if (language == appLanguage.value) return
        viewModelScope.launch {
            languageRepository.saveLanguage(language)
            _snackbarMessage.value = language.pick(
                "Sprache geändert: Deutsch",
                "Η γλώσσα άλλαξε: Ελληνικά",
                "Language switched: English"
            )
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        val lang = appLanguage.value
        viewModelScope.launch {
            val current = reminderRepository.getCurrentSettings()
            reminderRepository.saveReminderSettings(
                enabled = enabled,
                hour = current.hour,
                minute = current.minute
            )
            if (enabled) {
                TaiChiReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    hour = current.hour,
                    minute = current.minute
                )
                _snackbarMessage.value = lang.pick(
                    "Tägliche Erinnerung für ${current.formattedTime()} Uhr aktiviert.",
                    "Η καθημερινή υπενθύμιση ενεργοποιήθηκε για τις ${current.formattedTime()}.",
                    "Daily reminder enabled for ${current.formattedTime()}."
                )
            } else {
                TaiChiReminderScheduler.cancelDailyReminder(appContext)
                _snackbarMessage.value = lang.pick(
                    "Tägliche Erinnerung pausiert.",
                    "Η καθημερινή υπενθύμιση τέθηκε σε παύση.",
                    "Daily reminder paused."
                )
            }
        }
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val lang = appLanguage.value
        viewModelScope.launch {
            reminderRepository.saveReminderSettings(
                enabled = true,
                hour = safeHour,
                minute = safeMinute
            )
            TaiChiReminderScheduler.scheduleDailyReminder(
                context = appContext,
                hour = safeHour,
                minute = safeMinute
            )
            val formatted = "%02d:%02d".format(safeHour, safeMinute)
            _snackbarMessage.value = lang.pick(
                "Tägliche Erinnerung auf $formatted Uhr gesetzt.",
                "Η καθημερινή υπενθύμιση ορίστηκε για τις $formatted.",
                "Daily reminder set to $formatted."
            )
        }
    }

    fun setSkipReminderIfPracticedToday(skip: Boolean) {
        val lang = appLanguage.value
        viewModelScope.launch {
            reminderRepository.saveSkipIfPracticedToday(skip)
            _snackbarMessage.value = if (skip) {
                lang.pick(
                    "Erinnerung pausiert automatisch, sobald du heute geübt hast.",
                    "Η υπενθύμιση παραλείπεται αυτόματα αν έχεις ήδη εξασκηθεί σήμερα.",
                    "Reminder automatically pauses once you have practiced today."
                )
            } else {
                lang.pick(
                    "Erinnerung erscheint täglich unabhängig vom Übungsstatus.",
                    "Η υπενθύμιση θα εμφανίζεται καθημερινά ανεξάρτητα από την εξάσκηση.",
                    "Reminder will arrive daily regardless of completion status."
                )
            }
        }
    }

    fun sendTestReminder() {
        val lang = appLanguage.value
        val progress = (progressState.value as? UiState.Success)?.data
        val currentDay = (progress?.currentDay ?: 1L)
            .toInt()
            .coerceIn(1, 30)
        val activeStyle = progress?.styleEnum() ?: TaiChiStyle.YANG
        val posted = TaiChiReminderScheduler.showGentleReminderNotification(
            context = appContext,
            currentDay = currentDay,
            style = activeStyle,
            language = lang,
            isPreview = true
        )
        _snackbarMessage.value = if (posted) {
            lang.pick(
                "Sanfte Testerinnerung für Tag $currentDay gesendet.",
                "Στάλθηκε δοκιμαστική υπενθύμιση για την Ημέρα $currentDay.",
                "Gentle test reminder sent for Day $currentDay."
            )
        } else {
            lang.pick(
                "Bitte erlaube Benachrichtigungen in den App-Einstellungen.",
                "Παρακαλούμε επίτρεψε τις ειδοποιήσεις στις ρυθμίσεις της εφαρμογής.",
                "Please enable notifications in app settings."
            )
        }
    }

    fun selectStyle(style: TaiChiStyle) {
        val lang = appLanguage.value
        viewModelScope.launch {
            val result = repository.updateSelectedStyle(style)
            if (result.isSuccess) {
                _snackbarMessage.value = lang.pick(
                    "Stil gewechselt: ${style.localizedName(lang)}",
                    "Αλλαγή στυλ: ${style.localizedName(lang)}",
                    "Style switched: ${style.localizedName(lang)}"
                )
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: lang.pick(
                        "Stil konnte nicht gespeichert werden.",
                        "Δεν ήταν δυνατή η αποθήκευση του στυλ.",
                        "Could not save selected style."
                    )
            }
        }
    }

    fun completeOnboarding(selectedStyle: TaiChiStyle) {
        _manualOnboardingOpen.value = false
        viewModelScope.launch {
            repository.updateSelectedStyle(selectedStyle)
            onboardingRepository.setOnboardingCompleted(true)
        }
    }

    fun reopenOnboarding() {
        _manualOnboardingOpen.value = true
    }

    fun openDailyLesson(style: TaiChiStyle, dayNumber: Int, forceRegenerate: Boolean = false) {
        val safeDay = dayNumber.coerceIn(1, 30)
        activeLessonRequest = ActiveLessonRequest.Daily(style, safeDay)
        _slowerExplanationState.value = null
        _tomorrowPreviewState.value = null
        activeDayForAffirmation = safeDay
        activeStyleForAffirmation = style

        lessonJob?.cancel()
        lessonJob = viewModelScope.launch {
            val lang = languageRepository.getCurrentLanguage()
            val baseId = LocalTaiChiRepository.buildLessonId(style, safeDay.toLong())
            val lessonId = if (lang == AppLanguage.GERMAN) baseId else "${lang.code}_$baseId"
            _activeLessonId.value = lessonId
            _dailyAffirmationState.value = DailyAffirmationUiState(
                affirmation = TaiChiCatalog.affirmationForDay(safeDay, lang),
                isModalVisible = !forceRegenerate
            )

            val cached = repository.getLessonById(lessonId)
            if (cached != null && !forceRegenerate) {
                _activeLessonState.value = UiState.Success(cached)
                return@launch
            }

            _activeLessonState.value = UiState.Loading
            try {
                val generated = aiRepository.generateDailyLesson(style, safeDay, lang)
                    .copy(id = lessonId, completed = cached?.completed ?: false)
                _activeLessonState.value = UiState.Success(generated)
                val saveRes = repository.saveLesson(lessonId, generated)
                if (saveRes.isFailure) {
                    _snackbarMessage.value = lang.pick(
                        "Lektion angezeigt, aber Speicherung fehlgeschlagen.",
                        "Το μάθημα εμφανίστηκε, αλλά η αποθήκευση απέτυχε.",
                        "Lesson displayed, but saving locally failed."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate daily lesson day=$safeDay style=${style.firestoreValue} lang=${lang.code}", e)
                _activeLessonState.value = UiState.Error(
                    e.localizedMessage ?: lang.pick(
                        "Tageslektion konnte nicht erstellt werden.",
                        "Δεν ήταν δυνατή η δημιουργία του ημερήσιου μαθήματος.",
                        "Could not generate daily lesson."
                    )
                )
            }
        }
    }

    fun openQuickRoutine(style: TaiChiStyle, routine: QuickRoutineOption, forceRegenerate: Boolean = false) {
        activeLessonRequest = ActiveLessonRequest.Quick(style, routine)
        _slowerExplanationState.value = null
        _tomorrowPreviewState.value = null
        activeDayForAffirmation = 0
        activeStyleForAffirmation = style

        lessonJob?.cancel()
        lessonJob = viewModelScope.launch {
            val lang = languageRepository.getCurrentLanguage()
            val baseId = "${style.firestoreValue}_${routine.id}"
            val lessonId = if (lang == AppLanguage.GERMAN) baseId else "${lang.code}_$baseId"
            _activeLessonId.value = lessonId
            _dailyAffirmationState.value = DailyAffirmationUiState(
                affirmation = TaiChiCatalog.affirmationForQuickRoutine(routine, lang),
                isModalVisible = !forceRegenerate
            )

            val cached = repository.getLessonById(lessonId)
            if (cached != null && !forceRegenerate) {
                _activeLessonState.value = UiState.Success(cached)
                return@launch
            }

            _activeLessonState.value = UiState.Loading
            try {
                val generated = aiRepository.generateQuickRoutine(style, routine, lang)
                    .copy(id = lessonId)
                _activeLessonState.value = UiState.Success(generated)
                repository.saveLesson(lessonId, generated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate quick routine id=${routine.id} style=${style.firestoreValue} lang=${lang.code}", e)
                _activeLessonState.value = UiState.Error(
                    e.localizedMessage ?: lang.pick(
                        "Schnell-Übung konnte nicht geladen werden.",
                        "Δεν ήταν δυνατή η φόρτωση της γρήγορης άσκησης.",
                        "Could not load quick routine."
                    )
                )
            }
        }
    }

    fun retryActiveLesson(fallbackStyle: TaiChiStyle, fallbackDay: Int, forceRegenerate: Boolean = true) {
        when (val req = activeLessonRequest) {
            is ActiveLessonRequest.Daily -> openDailyLesson(req.style, req.dayNumber, forceRegenerate = forceRegenerate)
            is ActiveLessonRequest.Quick -> openQuickRoutine(req.style, req.routine, forceRegenerate = forceRegenerate)
            null -> openDailyLesson(fallbackStyle, fallbackDay, forceRegenerate = forceRegenerate)
        }
    }

    fun dismissAffirmationModal() {
        _dailyAffirmationState.update { it?.copy(isModalVisible = false) }
    }

    fun refreshDailyAffirmation() {
        val current = _dailyAffirmationState.value ?: return
        if (current.isRefreshing) return
        val lang = appLanguage.value
        viewModelScope.launch {
            _dailyAffirmationState.update { it?.copy(isRefreshing = true, refreshError = null) }
            try {
                val fresh = aiRepository.generateDailyAffirmation(
                    style = activeStyleForAffirmation,
                    dayNumber = activeDayForAffirmation,
                    language = lang,
                )
                _dailyAffirmationState.update {
                    it?.copy(
                        affirmation = fresh,
                        isRefreshing = false,
                        refreshError = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _dailyAffirmationState.update {
                    it?.copy(
                        isRefreshing = false,
                        refreshError = e.localizedMessage ?: lang.pick(
                            "Neue Affirmation konnte nicht geladen werden.",
                            "Δεν ήταν δυνατή η φόρτωση νέας φράσης.",
                            "Could not load a new affirmation."
                        )
                    )
                }
            }
        }
    }

    fun requestSlowerExplanation() {
        val currentLesson = (_activeLessonState.value as? UiState.Success)?.data ?: return
        val lang = appLanguage.value
        viewModelScope.launch {
            _slowerExplanationState.value = UiState.Loading
            try {
                val text = aiRepository.explainSlower(currentLesson, lang)
                _slowerExplanationState.value = UiState.Success(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _slowerExplanationState.value = UiState.Error(
                    e.localizedMessage ?: lang.pick(
                        "Vertiefung konnte nicht geladen werden.",
                        "Δεν ήταν δυνατή η φόρτωση της αναλυτικής εξήγησης.",
                        "Could not load slower breakdown."
                    )
                )
            }
        }
    }

    fun markActiveLessonDone() {
        val currentLesson = (_activeLessonState.value as? UiState.Success)?.data ?: return
        val lessonId = _activeLessonId.value
        val style = TaiChiStyle.fromString(currentLesson.style)
        val dayInt = currentLesson.dayNumber.toInt()
        val minutes = if (dayInt in 1..30) 12L else 5L
        val lang = appLanguage.value

        viewModelScope.launch {
            val res = repository.markDayCompleted(
                dayNumber = currentLesson.dayNumber,
                lessonId = lessonId,
                addedMinutes = minutes,
            )
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage
                    ?: lang.pick(
                        "Fortschritt konnte nicht gespeichert werden.",
                        "Δεν ήταν δυνατή η αποθήκευση της προόδου.",
                        "Could not save progress."
                    )
                return@launch
            }

            reminderRepository.markPracticedToday()
            TaiChiReminderScheduler.dismissActiveReminderNotification(appContext)
            _activeLessonState.value = UiState.Success(currentLesson.copy(completed = true))
            if (dayInt in 1..30) {
                _snackbarMessage.value = lang.pick(
                    "Tag $dayInt abgehakt! Wunderbar geübt.",
                    "Η Ημέρα $dayInt ολοκληρώθηκε! Εξαιρετική εξάσκηση.",
                    "Day $dayInt completed! Wonderful practice."
                )
                _tomorrowPreviewState.value = UiState.Loading
                try {
                    val preview = aiRepository.previewTomorrow(style, dayInt, lang)
                    _tomorrowPreviewState.value = UiState.Success(preview)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _tomorrowPreviewState.value = UiState.Error(
                        e.localizedMessage ?: lang.pick(
                            "Vorschau auf morgen konnte nicht geladen werden.",
                            "Δεν ήταν δυνατή η φόρτωση της προεπισκόπησης για αύριο.",
                            "Could not load tomorrow's preview."
                        )
                    )
                }
            } else {
                _snackbarMessage.value = lang.pick(
                    "5-Minuten-Übung abgeschlossen! +5 Min. gesammelt.",
                    "Η 5λεπτη άσκηση ολοκληρώθηκε! +5 λεπτά.",
                    "5-minute routine complete! +5 min added."
                )
            }
        }
    }

    fun saveJournalReflection(
        dayNumber: Int,
        lessonTitle: String,
        style: TaiChiStyle,
        mood: PracticeMood,
        mindfulnessLevel: Int,
        note: String,
    ) {
        val entry = JournalEntry(
            dayNumber = dayNumber,
            lessonTitle = lessonTitle.trim().take(160),
            style = style.firestoreValue,
            mood = mood,
            mindfulnessLevel = mindfulnessLevel.coerceIn(1, 5),
            note = note.trim().take(600),
            createdAtMillis = System.currentTimeMillis(),
        )
        val lang = appLanguage.value
        viewModelScope.launch {
            val result = repository.saveJournalEntry(entry)
            if (result.isSuccess) {
                _snackbarMessage.value = lang.pick(
                    "Reflexion im Tagebuch gespeichert.",
                    "Η σκέψη αποθηκεύτηκε στο ημερολόγιο.",
                    "Reflection saved to your journal."
                )
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: lang.pick(
                        "Tagebucheintrag konnte nicht gespeichert werden.",
                        "Δεν ήταν δυνατή η αποθήκευση της καταχώρησης.",
                        "Could not save journal entry."
                    )
            }
        }
    }

    fun deleteJournalEntry(entryId: Long) {
        val lang = appLanguage.value
        viewModelScope.launch {
            val result = repository.deleteJournalEntry(entryId)
            if (result.isSuccess) {
                _snackbarMessage.value = lang.pick(
                    "Tagebucheintrag entfernt.",
                    "Η καταχώρηση διαγράφηκε.",
                    "Journal entry deleted."
                )
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: lang.pick(
                        "Eintrag konnte nicht gelöscht werden.",
                        "Δεν ήταν δυνατή η διαγραφή της καταχώρησης.",
                        "Could not delete entry."
                    )
            }
        }
    }

    fun sendMasterMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _isChatStreaming.value) return

        val lang = appLanguage.value
        _chatError.value = null
        val progress = (progressState.value as? UiState.Success)?.data
        val activeStyle = progress?.styleEnum() ?: TaiChiStyle.YANG
        val currentDay = (progress?.currentDay ?: 1L).toInt().coerceIn(1, 30)

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isFromMaster = false,
            text = trimmed
        )
        val botId = UUID.randomUUID().toString()
        val placeholderBot = ChatMessage(
            id = botId,
            isFromMaster = true,
            text = "",
            isStreaming = true
        )

        val historySnapshot = _chatMessages.value
        _chatMessages.update { it + userMsg + placeholderBot }
        _isChatStreaming.value = true

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                aiRepository.sendChatMessageStream(
                    history = historySnapshot,
                    userMessage = trimmed,
                    selectedStyle = activeStyle,
                    currentDay = currentDay,
                    language = lang,
                ).collect { accumulated ->
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == botId) msg.copy(text = accumulated, isStreaming = true)
                            else msg
                        }
                    }
                }
                _chatMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == botId) msg.copy(isStreaming = false) else msg
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errMsg = e.localizedMessage ?: lang.pick(
                    "Verbindung zum KI-Meister fehlgeschlagen.",
                    "Αποτυχία σύνδεσης με τον Δάσκαλο AI.",
                    "Connection to AI Master failed."
                )
                _chatError.value = errMsg
                _chatMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { msg -> if (msg.id == botId) msg.copy(isStreaming = false) else msg }
                }
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearChatError() {
        _chatError.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
