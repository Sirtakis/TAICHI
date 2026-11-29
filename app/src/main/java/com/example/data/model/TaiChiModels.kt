package com.example.data.model

enum class TaiChiStyle(
    val firestoreValue: String,
    val displayName: String,
    val subtitle: String,
    val description: String,
) {
    YANG(
        firestoreValue = "YANG",
        displayName = "Yang-Stil / Suhl-Form",
        subtitle = "Standard · Sanft & fließend",
        description = "Ideal für Einsteiger und tiefe Entspannung mit weiten, gleichmäßigen Bewegungen."
    ),
    CHEN(
        firestoreValue = "CHEN",
        displayName = "Chen-Stil",
        subtitle = "Dynamisch & verwurzelt",
        description = "Kraftvoller mit tieferen Ständen, spürbarer Erdung und Spiralbewegungen."
    ),
    QIGONG(
        firestoreValue = "QIGONG",
        displayName = "Qigong-Fokus",
        subtitle = "Atem & Energiefluss",
        description = "Reine Atem-, Stand- und Fließübungen, um das Qi ruhig zu sammeln und zu lenken."
    );

    fun localizedName(lang: AppLanguage): String = when (this) {
        YANG -> lang.pick("Yang-Stil / Suhl-Form", "Στυλ Yang / Φόρμα Suhl", "Yang Style / Suhl Form")
        CHEN -> lang.pick("Chen-Stil", "Στυλ Chen", "Chen Style")
        QIGONG -> lang.pick("Qigong-Fokus", "Εστίαση Qigong", "Qigong Focus")
    }

    fun localizedSubtitle(lang: AppLanguage): String = when (this) {
        YANG -> lang.pick("Standard · Sanft & fließend", "Προεπιλογή · Απαλό & ρευστό", "Standard · Gentle & flowing")
        CHEN -> lang.pick("Dynamisch & verwurzelt", "Δυναμικό & γειωμένο", "Dynamic & rooted")
        QIGONG -> lang.pick("Atem & Energiefluss", "Αναπνοή & ροή ενέργειας", "Breath & energy flow")
    }

    fun localizedDescription(lang: AppLanguage): String = when (this) {
        YANG -> lang.pick(
            "Ideal für Einsteiger und tiefe Entspannung mit weiten, gleichmäßigen Bewegungen.",
            "Ιδανικό για αρχάριους και βαθιά χαλάρωση με ανοιχτές, αρμονικές κινήσεις.",
            "Ideal for beginners and deep relaxation with wide, steady, flowing movements."
        )
        CHEN -> lang.pick(
            "Kraftvoller mit tieferen Ständen, spürbarer Erdung und Spiralbewegungen.",
            "Πιο δυναμικό με βαθύτερες στάσεις, αισθητή γείωση και σπειροειδείς κινήσεις.",
            "More dynamic with deeper stances, palpable grounding, and silk-reeling spirals."
        )
        QIGONG -> lang.pick(
            "Reine Atem-, Stand- und Fließübungen, um das Qi ruhig zu sammeln und zu lenken.",
            "Καθαρές ασκήσεις αναπνοής, στάσης και ροής για ήρεμη συγκέντρωση του Qi.",
            "Pure breathing, standing, and flowing exercises to calmly gather and guide your Qi."
        )
    }

    companion object {
        fun fromString(raw: String?): TaiChiStyle =
            entries.firstOrNull { it.firestoreValue == raw || it.name == raw } ?: YANG
    }
}

data class UserProgress(
    val id: String = "local",
    val selectedStyle: String = TaiChiStyle.YANG.firestoreValue,
    val currentDay: Long = 1L,
    val completedDays: List<Long> = emptyList(),
    val totalPracticeMinutes: Long = 0L,
) {
    fun styleEnum(): TaiChiStyle = TaiChiStyle.fromString(selectedStyle)
}

data class SavedLesson(
    val id: String = "",
    val style: String = TaiChiStyle.YANG.firestoreValue,
    val dayNumber: Long = 1L,
    val title: String = "",
    val durationLabel: String = "ca. 10–15 Minuten",
    val warmupText: String = "",
    val mainFormText: String = "",
    val closingText: String = "",
    val dailyTip: String = "",
    val completed: Boolean = false,
)

data class QuickRoutineOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val focusPrompt: String,
    val durationMinutes: Int = 5,
)

data class GlossaryTerm(
    val id: String,
    val title: String,
    val pinyinOrTag: String,
    val shortSummary: String,
    val detailedExplanation: String,
)

data class ChatMessage(
    val id: String,
    val isFromMaster: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
)

data class DailyAffirmation(
    val dayLabel: String,
    val theme: String,
    val quote: String,
    val breathAnchor: String,
    val isAiPersonalized: Boolean = false,
)

data class DailyAffirmationUiState(
    val affirmation: DailyAffirmation,
    val isModalVisible: Boolean = true,
    val isRefreshing: Boolean = false,
    val refreshError: String? = null,
)

data class DailyReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 8,
    val minute: Int = 0,
    val skipIfPracticedToday: Boolean = true,
) {
    fun formattedTime(): String = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
}

enum class MeditativeSoundscape(
    val id: String,
    val title: String,
    val subtitle: String,
) {
    BAMBOO_GARDEN(
        id = "bamboo_garden",
        title = "Bambusgarten",
        subtitle = "Sanfte Pentatonik & warmer Klangteppich"
    ),
    SINGING_BOWL(
        id = "singing_bowl",
        title = "Klangschale",
        subtitle = "Tiefe tibetische Harmonie & Stille"
    ),
    MOUNTAIN_STREAM(
        id = "mountain_stream",
        title = "Bergbach",
        subtitle = "Ruhiges Fließen & sanfter Wind"
    );

    fun localizedTitle(lang: AppLanguage): String = when (this) {
        BAMBOO_GARDEN -> lang.pick("Bambusgarten", "Κήπος Μπαμπού", "Bamboo Garden")
        SINGING_BOWL -> lang.pick("Klangschale", "Θιβετιανό Μπολ", "Singing Bowl")
        MOUNTAIN_STREAM -> lang.pick("Bergbach", "Ορεινό Ρυάκι", "Mountain Stream")
    }

    fun localizedSubtitle(lang: AppLanguage): String = when (this) {
        BAMBOO_GARDEN -> lang.pick(
            "Sanfte Pentatonik & warmer Klangteppich",
            "Απαλή πεντατονική & ζεστός ήχος",
            "Gentle pentatonic & warm ambient pad"
        )
        SINGING_BOWL -> lang.pick(
            "Tiefe tibetische Harmonie & Stille",
            "Βαθιά θιβετιανή αρμονία & ηρεμία",
            "Deep Tibetan resonance & stillness"
        )
        MOUNTAIN_STREAM -> lang.pick(
            "Ruhiges Fließen & sanfter Wind",
            "Ήρεμη ροή νερού & απαλός άνεμος",
            "Calm flowing water & gentle breeze"
        )
    }

    companion object {
        fun fromId(raw: String?): MeditativeSoundscape =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: BAMBOO_GARDEN
    }
}

data class AmbientAudioState(
    val selectedTrack: MeditativeSoundscape = MeditativeSoundscape.BAMBOO_GARDEN,
    val isPlaying: Boolean = false,
    val volume: Float = 0.55f,
)

enum class PracticeMood(
    val id: String,
    val label: String,
    val description: String,
) {
    PEACEFUL(
        id = "peaceful",
        label = "Ruhig & geerdet",
        description = "Gelassen und im inneren Gleichgewicht"
    ),
    ENERGIZED(
        id = "energized",
        label = "Klar & belebt",
        description = "Frisch, wach und voller sanfter Energie"
    ),
    RELAXED(
        id = "relaxed",
        label = "Entspannt",
        description = "Schultern weich, Atem tief und frei"
    ),
    THOUGHTFUL(
        id = "thoughtful",
        label = "Nachdenklich",
        description = "Ruhig beobachtend und achtsam"
    ),
    TIRED(
        id = "tired",
        label = "Erschöpft, aber da",
        description = "Sanft geübt trotz müder Gedanken"
    );

    fun localizedLabel(lang: AppLanguage): String = when (this) {
        PEACEFUL -> lang.pick("Ruhig & geerdet", "Ήρεμος & γειωμένος", "Calm & grounded")
        ENERGIZED -> lang.pick("Klar & belebt", "Διαυγής & ανανεωμένος", "Clear & energized")
        RELAXED -> lang.pick("Entspannt", "Χαλαρός", "Relaxed")
        THOUGHTFUL -> lang.pick("Nachdenklich", "Στοχαστικός", "Thoughtful")
        TIRED -> lang.pick("Erschöpft, aber da", "Κουρασμένος, αλλά παρών", "Tired, yet present")
    }

    fun localizedDescription(lang: AppLanguage): String = when (this) {
        PEACEFUL -> lang.pick(
            "Gelassen und im inneren Gleichgewicht",
            "Γαλήνιος και σε εσωτερική ισορροπία",
            "Serene and resting in inner balance"
        )
        ENERGIZED -> lang.pick(
            "Frisch, wach und voller sanfter Energie",
            "Φρέσκος, ξύπνιος και γεμάτος απαλή ενέργεια",
            "Fresh, alert, and filled with gentle energy"
        )
        RELAXED -> lang.pick(
            "Schultern weich, Atem tief und frei",
            "Μαλακοί ώμοι, βαθιά και ελεύθερη αναπνοή",
            "Soft shoulders, deep and effortless breath"
        )
        THOUGHTFUL -> lang.pick(
            "Ruhig beobachtend und achtsam",
            "Ήρεμη παρατήρηση και ενσυνειδητότητα",
            "Quietly observing with mindful awareness"
        )
        TIRED -> lang.pick(
            "Sanft geübt trotz müder Gedanken",
            "Απαλή εξάσκηση παρά την κούραση",
            "Practiced gently despite feeling tired"
        )
    }

    companion object {
        fun fromId(raw: String?): PracticeMood =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: PEACEFUL
    }
}

data class JournalEntry(
    val id: Long = 0L,
    val dayNumber: Int = 1,
    val lessonTitle: String = "",
    val style: String = TaiChiStyle.YANG.firestoreValue,
    val mood: PracticeMood = PracticeMood.PEACEFUL,
    val mindfulnessLevel: Int = 4,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
