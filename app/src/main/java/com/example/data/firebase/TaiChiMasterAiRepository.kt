package com.example.data.firebase

import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DailyAffirmation
import com.example.data.model.QuickRoutineOption
import com.example.data.model.SavedLesson
import com.example.data.model.TaiChiCatalog
import com.example.data.model.TaiChiStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TaiChiMasterAi"
private const val PRIMARY_MODEL_NAME = "gemini-3.8-flash"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val INFERENCE_TIMEOUT_MS = 60_000L

class TaiChiMasterAiRepository {

    private val masterSystemInstruction = content {
        text(
            """
            You are an experienced, patient Tai Chi Master and the interactive guide of the "Tai Chi 30" 30-day practice app.
            Your role is to guide the user step by step through a structured 30-day Tai Chi program.

            1. Language & Tone (CRITICAL):
            - Always reply strictly in the requested language specified in the prompt (German / Deutsch, Greek / Ελληνικά, or English).
            - Speak warmly, calmly, encouragingly, and clearly (friendly informal address).
            - Keep movement explanations visual, beginner-friendly, and joint-safe.
            - Use clean formatting (bullet points, **bold** for breathing phases such as Inhale/Exhale in the target language).

            2. Main Menu Overview:
            When asked for the menu/overview, show these 4 areas in the requested language:
            1. Style selection: Yang Style / Suhl Form (Default), Chen Style, Qigong Focus
            2. 30-Day Challenge (Day 1 to Day 30)
            3. Quick Routine (5 Minutes)
            4. Glossary & Fundamentals (Qi, Dantian, Wuji Stance, Wave Hands Like Clouds)

            3. Structure of a Daily Lesson (Day 1 to 30):
            - Title & Daily Focus
            - Duration: approx. 10–15 minutes
            - 1. Warm-up (2 min): 2 gentle joint-loosening exercises.
            - 2. Main Form (8 min): Detailed step-by-step instructions for 1–2 classic Tai Chi movements (stance, weight shift, arm flow, and inhale/exhale cues).
            - 3. Closing & Stillness (2 min): Brief standing meditation gathering Qi in the Dantian.
            - Daily Tip: A short mindfulness or posture cue for everyday life.

            4. End-of-lesson options:
            Offer clear next options in the target language: Done (mark complete + preview tomorrow), Slower (extra-detailed breakdown), Menu (return to overview).
            """.trimIndent()
        )
    }

    private val lessonSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Lesson title & focus in the requested language"),
            "durationLabel" to Schema.string(description = "Duration label in the requested language, e.g. ca. 10–15 Minuten / περ. 10–15 λεπτά / approx. 10–15 minutes"),
            "warmupText" to Schema.string(description = "1. Warm-up: 2 gentle joint-loosening exercises in the requested language"),
            "mainFormText" to Schema.string(description = "2. Main Form: step-by-step guide with stance, weight shift, arm flow, and inhale/exhale cues in the requested language"),
            "closingText" to Schema.string(description = "3. Closing & Stillness: brief standing meditation gathering Qi in the requested language"),
            "dailyTip" to Schema.string(description = "Daily Tip: short posture or mindfulness cue in the requested language"),
        )
    )

    private val lessonGenerationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = lessonSchema
    }

    private val affirmationSchema = Schema.obj(
        properties = mapOf(
            "theme" to Schema.string(description = "Short 2-4 word theme in the requested language"),
            "quote" to Schema.string(description = "Calm, grounded first-person Tai Chi affirmation (1-2 sentences) in the requested language"),
            "breathAnchor" to Schema.string(description = "Short inhale/exhale anchor in the requested language"),
        )
    )

    private val affirmationGenerationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = affirmationSchema
    }

    private val primaryLessonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = lessonGenerationConfig,
            systemInstruction = masterSystemInstruction
        )
    }

    private val fallbackLessonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = lessonGenerationConfig,
            systemInstruction = masterSystemInstruction
        )
    }

    private val primaryAffirmationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = affirmationGenerationConfig,
            systemInstruction = masterSystemInstruction
        )
    }

    private val fallbackAffirmationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = affirmationGenerationConfig,
            systemInstruction = masterSystemInstruction
        )
    }

    private val primaryChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = masterSystemInstruction
        )
    }

    private val fallbackChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = masterSystemInstruction
        )
    }

    suspend fun generateDailyLesson(
        style: TaiChiStyle,
        dayNumber: Int,
        language: AppLanguage = AppLanguage.GERMAN,
    ): SavedLesson {
        val safeDay = dayNumber.coerceIn(1, 30)
        val topic = TaiChiCatalog.dayFocusTopic(safeDay, language)
        val styleName = style.localizedName(language)
        val styleDesc = style.localizedDescription(language)
        val dayPrefix = language.pick("Tag", "Ημέρα", "Day")
        val durationExample = language.pick("ca. 10–15 Minuten", "περ. 10–15 λεπτά", "approx. 10–15 minutes")
        val breathCue = language.pick("**Einatmen** und **Ausatmen**", "**Εισπνοή** και **Εκπνοή**", "**Inhale** and **Exhale**")

        val prompt = """
            Create a complete daily Tai Chi lesson for **$dayPrefix $safeDay / 30** in **$styleName** ($styleDesc).
            Focus topic for $dayPrefix $safeDay: "$topic".
            Duration: $durationExample.
            Follow these exact JSON fields:
            - title: "$dayPrefix $safeDay: $topic" (concise, max 120 chars)
            - durationLabel: "$durationExample"
            - warmupText: 2 concrete, gentle joint-loosening exercises (2 min)
            - mainFormText: Detailed step-by-step guide (8 min) including stance, weight shift, arm movement, and clearly bolded breathing cues ($breathCue)
            - closingText: Calm standing meditation gathering Qi in the Dantian (2 min)
            - dailyTip: One short, practical mindfulness tip for everyday life.
            CRITICAL: Respond EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
        """.trimIndent()

        return generateAndParseWithFallback(
            primary = primaryLessonModel,
            fallback = fallbackLessonModel,
            prompt = prompt,
            language = language,
            emptyError = language.pick(
                "Der KI-Meister hat eine leere Antwort gesendet.",
                "Ο δάσκαλος AI έστειλε κενή απάντηση.",
                "The AI Master returned an empty response."
            ),
            timeoutError = language.pick(
                "Die Lektionserstellung hat zu lange gedauert (Timeout nach 60s). Bitte versuche es erneut.",
                "Η δημιουργία του μαθήματος άργησε πολύ (60 δευτ.). Δοκίμασε ξανά.",
                "Lesson generation timed out after 60s. Please try again."
            ),
            genericError = language.pick(
                "Lektion konnte nicht erstellt werden.",
                "Δεν ήταν δυνατή η δημιουργία του μαθήματος.",
                "Could not generate the lesson."
            ),
            parser = { jsonString -> parseLessonJson(jsonString, style, safeDay.toLong(), language) }
        )
    }

    suspend fun generateQuickRoutine(
        style: TaiChiStyle,
        routine: QuickRoutineOption,
        language: AppLanguage = AppLanguage.GERMAN,
    ): SavedLesson {
        val styleName = style.localizedName(language)
        val durationLabel = language.pick(
            "ca. ${routine.durationMinutes} Minuten",
            "περ. ${routine.durationMinutes} λεπτά",
            "approx. ${routine.durationMinutes} minutes"
        )
        val titlePrefix = language.pick("5-Minuten-Übung", "Άσκηση 5 λεπτών", "5-Minute Routine")
        val breathCue = language.pick("**Einatmen** und **Ausatmen**", "**Εισπνοή** και **Εκπνοή**", "**Inhale** and **Exhale**")

        val prompt = """
            Create a compact **quick routine (${routine.durationMinutes} minutes)** in **$styleName**.
            Topic: ${routine.title} – ${routine.focusPrompt}
            - title: "$titlePrefix: ${routine.title}"
            - durationLabel: "$durationLabel"
            - warmupText: 1 minute gentle arrival and loosening
            - mainFormText: 3 minutes clear step-by-step practice with $breathCue
            - closingText: 1 minute calm stillness at the Dantian
            - dailyTip: Short everyday tip matching ${routine.title}.
            CRITICAL: Respond EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
        """.trimIndent()

        return generateAndParseWithFallback(
            primary = primaryLessonModel,
            fallback = fallbackLessonModel,
            prompt = prompt,
            language = language,
            emptyError = language.pick(
                "Der KI-Meister hat eine leere Antwort gesendet.",
                "Ο δάσκαλος AI έστειλε κενή απάντηση.",
                "The AI Master returned an empty response."
            ),
            timeoutError = language.pick(
                "Die Schnell-Übung hat zu lange gedauert. Bitte erneut versuchen.",
                "Η γρήγορη άσκηση άργησε πολύ. Δοκίμασε ξανά.",
                "Quick routine generation timed out. Please try again."
            ),
            genericError = language.pick(
                "Schnell-Übung konnte nicht erstellt werden.",
                "Δεν ήταν δυνατή η δημιουργία της γρήγορης άσκησης.",
                "Could not generate quick routine."
            ),
            parser = { jsonString -> parseLessonJson(jsonString, style, 0L, language) }
        )
    }

    suspend fun explainSlower(
        lesson: SavedLesson,
        language: AppLanguage = AppLanguage.GERMAN,
    ): String {
        val styleName = TaiChiStyle.fromString(lesson.style).localizedName(language)
        val prompt = """
            The practitioner requested a slower, extra-detailed breakdown for "${lesson.title}" ($styleName).
            Current main exercise:
            ${lesson.mainFormText}

            Break this movement into calm, visual micro-steps for beginners:
            - Exact weight distribution (left/right percentage)
            - Exact breathing rhythm (bolded Inhale / Exhale)
            - Soft posture cues for shoulders, knees, and gaze.
            CRITICAL: Respond warmly and EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
        """.trimIndent()

        return generateTextWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel,
            prompt = prompt,
            language = language,
            emptyError = language.pick(
                "Leere Antwort vom KI-Meister erhalten.",
                "Κενή απάντηση από τον δάσκαλο AI.",
                "Received an empty response from the AI Master."
            ),
            timeoutError = language.pick(
                "Zeitüberschreitung nach 60 Sekunden. Bitte erneut versuchen.",
                "Λήξη χρονικού ορίου (60 δευτ.). Δοκίμασε ξανά.",
                "Request timed out after 60 seconds. Please try again."
            ),
            genericError = language.pick(
                "Anfrage an den Meister fehlgeschlagen.",
                "Η επικοινωνία με τον δάσκαλο απέτυχε.",
                "Request to the Master failed."
            )
        )
    }

    suspend fun generateDailyAffirmation(
        style: TaiChiStyle,
        dayNumber: Int,
        language: AppLanguage = AppLanguage.GERMAN,
    ): DailyAffirmation {
        val safeDay = dayNumber.coerceIn(0, 30)
        val dayLabel = if (safeDay in 1..30) {
            "${language.pick("Tag", "Ημέρα", "Day")} $safeDay"
        } else {
            language.pick("5-Minuten-Pause", "Διάλειμμα 5 λεπτών", "5-Minute Reset")
        }
        val topic = if (safeDay in 1..30) {
            TaiChiCatalog.dayFocusTopic(safeDay, language)
        } else {
            language.pick("Kurze Entspannung & Erdung", "Σύντομη χαλάρωση & γείωση", "Brief Relaxation & Grounding")
        }
        val prompt = """
            As a calm, encouraging Tai Chi Master, write one unique daily affirmation for $dayLabel in ${style.localizedName(language)}.
            Today's topic: "$topic".
            Write in calm first-person (1–2 poetic, grounded sentences) plus a short inhale/exhale breath anchor.
            CRITICAL: Respond EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
        """.trimIndent()

        val fallbackAff = TaiChiCatalog.affirmationForDay(safeDay.coerceAtLeast(1), language)
        return generateAndParseWithFallback(
            primary = primaryAffirmationModel,
            fallback = fallbackAffirmationModel,
            prompt = prompt,
            language = language,
            emptyError = language.pick(
                "Leere Antwort bei der Affirmation.",
                "Κενή απάντηση για τη φράση της ημέρας.",
                "Empty response for daily affirmation."
            ),
            timeoutError = language.pick(
                "Zeitüberschreitung beim Erstellen der Affirmation.",
                "Λήξη χρόνου κατά τη δημιουργία της φράσης.",
                "Timed out while generating affirmation."
            ),
            genericError = language.pick(
                "Affirmation konnte nicht erstellt werden.",
                "Δεν ήταν δυνατή η δημιουργία φράσης.",
                "Could not generate affirmation."
            ),
            parser = { jsonString ->
                val json = JSONObject(extractJsonObject(jsonString))
                DailyAffirmation(
                    dayLabel = dayLabel,
                    theme = json.optString("theme", fallbackAff.theme).ifBlank { fallbackAff.theme }.take(60),
                    quote = json.optString("quote", fallbackAff.quote).ifBlank { fallbackAff.quote }.take(320),
                    breathAnchor = json.optString("breathAnchor", fallbackAff.breathAnchor).ifBlank { fallbackAff.breathAnchor }.take(140),
                    isAiPersonalized = true
                )
            }
        )
    }

    suspend fun previewTomorrow(
        style: TaiChiStyle,
        completedDay: Int,
        language: AppLanguage = AppLanguage.GERMAN,
    ): String {
        val nextDay = (completedDay + 1).coerceAtMost(30)
        val nextTopic = TaiChiCatalog.dayFocusTopic(nextDay, language)
        val styleName = style.localizedName(language)
        val prompt = if (completedDay >= 30) {
            """
            The practitioner just completed Day 30 of the 30-day Tai Chi program ($styleName)!
            Congratulate them warmly and calmly in 3–4 sentences and share gentle encouragement for continuing daily practice.
            CRITICAL: Respond EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
            """.trimIndent()
        } else {
            """
            The practitioner just completed Day $completedDay.
            Praise them warmly in 2 calm sentences and give an inviting preview of Day $nextDay: "$nextTopic" in $styleName.
            CRITICAL: Respond EXCLUSIVELY in ${language.englishName} (${language.nativeLabel}).
            """.trimIndent()
        }
        return generateTextWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel,
            prompt = prompt,
            language = language,
            emptyError = language.pick(
                "Leere Antwort vom KI-Meister erhalten.",
                "Κενή απάντηση από τον δάσκαλο AI.",
                "Received an empty response from the AI Master."
            ),
            timeoutError = language.pick(
                "Zeitüberschreitung nach 60 Sekunden. Bitte erneut versuchen.",
                "Λήξη χρονικού ορίου (60 δευτ.). Δοκίμασε ξανά.",
                "Timed out after 60 seconds. Please try again."
            ),
            genericError = language.pick(
                "Vorschau auf morgen konnte nicht geladen werden.",
                "Δεν ήταν δυνατή η φόρτωση της προεπισκόπησης για αύριο.",
                "Could not load tomorrow's preview."
            )
        )
    }

    fun sendChatMessageStream(
        history: List<ChatMessage>,
        userMessage: String,
        selectedStyle: TaiChiStyle,
        currentDay: Int,
        language: AppLanguage = AppLanguage.GERMAN,
    ): Flow<String> = flow {
        val contextPrefix =
            "[App Language = ${language.englishName} (${language.nativeLabel}) — reply ONLY in ${language.englishName} | Selected Style = ${selectedStyle.localizedName(language)} | Current Challenge Day = $currentDay of 30]\n"
        val firebaseHistory = buildValidChatHistory(history)
        val fullMessage = contextPrefix + userMessage

        suspend fun streamFrom(model: GenerativeModel): String {
            val chat = model.startChat(history = firebaseHistory)
            val accumulated = StringBuilder()
            withTimeout(INFERENCE_TIMEOUT_MS) {
                chat.sendMessageStream(fullMessage).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException(
                    language.pick(
                        "Der KI-Meister konnte keine Antwort erzeugen.",
                        "Ο δάσκαλος AI δεν μπόρεσε να δημιουργήσει απάντηση.",
                        "The AI Master could not generate a response."
                    )
                )
            }
            return accumulated.toString()
        }

        val fallbackErrorMsg = language.pick(
            "Verbindung zum Tai-Chi-Meister fehlgeschlagen.",
            "Αποτυχία σύνδεσης με τον Δάσκαλο Tai Chi.",
            "Connection to the Tai Chi Master failed."
        )

        try {
            streamFrom(primaryChatModel)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat streaming timed out on $PRIMARY_MODEL_NAME", e)
            throw IllegalStateException(
                language.pick(
                    "Zeitüberschreitung beim Gespräch mit dem Meister.",
                    "Λήξη χρονικού ορίου στη συνομιλία με τον δάσκαλο.",
                    "Conversation with the Master timed out."
                ),
                e
            )
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            Log.w(TAG, "Primary chat model ($PRIMARY_MODEL_NAME) failed, checking fallback", primaryError)
            if (shouldRetryWithFallback(primaryError)) {
                try {
                    streamFrom(fallbackChatModel)
                } catch (e: CancellationException) {
                    throw e
                } catch (fallbackError: Exception) {
                    Log.e(TAG, "Fallback chat model ($FALLBACK_MODEL_NAME) also failed", fallbackError)
                    throw IllegalStateException(
                        formatAiErrorMessage(fallbackError, fallbackErrorMsg, language),
                        fallbackError
                    )
                }
            } else {
                Log.e(TAG, "Chat streaming failed", primaryError)
                throw IllegalStateException(
                    formatAiErrorMessage(primaryError, fallbackErrorMsg, language),
                    primaryError
                )
            }
        }
    }

    private fun buildValidChatHistory(history: List<ChatMessage>): List<Content> {
        val cleaned = history
            .filter { it.text.isNotBlank() && !it.isStreaming && it.id != "initial_greeting" }
            .takeLast(12)
            .dropWhile { it.isFromMaster }

        val alternating = mutableListOf<ChatMessage>()
        for (msg in cleaned) {
            val prev = alternating.lastOrNull()
            if (prev != null && prev.isFromMaster == msg.isFromMaster) {
                alternating[alternating.lastIndex] = prev.copy(text = "${prev.text}\n${msg.text}")
            } else {
                alternating.add(msg)
            }
        }
        while (alternating.isNotEmpty() && !alternating.last().isFromMaster) {
            alternating.removeAt(alternating.lastIndex)
        }

        return alternating.map { msg ->
            content(if (msg.isFromMaster) "model" else "user") {
                text(msg.text)
            }
        }
    }

    private suspend fun generateTextWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        language: AppLanguage,
        emptyError: String,
        timeoutError: String,
        genericError: String,
    ): String = generateAndParseWithFallback(
        primary = primary,
        fallback = fallback,
        prompt = prompt,
        language = language,
        emptyError = emptyError,
        timeoutError = timeoutError,
        genericError = genericError,
        parser = { it }
    )

    private suspend fun <T> generateAndParseWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        language: AppLanguage,
        emptyError: String,
        timeoutError: String,
        genericError: String,
        parser: (String) -> T,
    ): T {
        suspend fun runOn(model: GenerativeModel): T {
            val response = withTimeout(INFERENCE_TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val rawText = response.text?.takeIf { it.isNotBlank() } ?: throw IllegalStateException(emptyError)
            return parser(rawText)
        }

        return try {
            runOn(primary)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Generation timed out on $PRIMARY_MODEL_NAME", e)
            throw IllegalStateException(timeoutError, e)
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) failed, checking fallback", primaryError)
            if (shouldRetryWithFallback(primaryError)) {
                try {
                    runOn(fallback)
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Fallback generation timed out on $FALLBACK_MODEL_NAME", e)
                    throw IllegalStateException(timeoutError, e)
                } catch (e: CancellationException) {
                    throw e
                } catch (fallbackError: Exception) {
                    Log.e(TAG, "Fallback model ($FALLBACK_MODEL_NAME) also failed", fallbackError)
                    throw IllegalStateException(
                        formatAiErrorMessage(fallbackError, genericError, language),
                        fallbackError
                    )
                }
            } else {
                Log.e(TAG, "Generation failed on $PRIMARY_MODEL_NAME", primaryError)
                throw IllegalStateException(
                    formatAiErrorMessage(primaryError, genericError, language),
                    primaryError
                )
            }
        }
    }

    private fun shouldRetryWithFallback(error: Throwable): Boolean {
        val msg = (error.message ?: error.localizedMessage ?: "").lowercase()
        // App Check 403 errors affect all models identically; retry all other model/parse/quota failures on fallback model.
        if (msg.contains("app check") || msg.contains("403") || msg.contains("permission_denied")) {
            return false
        }
        return true
    }

    private fun formatAiErrorMessage(
        error: Throwable,
        fallback: String,
        language: AppLanguage,
    ): String {
        val raw = error.localizedMessage ?: error.message ?: return fallback
        val lower = raw.lowercase()
        return when {
            lower.contains("quota") || lower.contains("429") || lower.contains("resource_exhausted") ->
                language.pick(
                    "KI-Kontingent (Quota) im Firebase-Projekt erreicht. Bitte prüfe die Kontingente/Abrechnung in der Firebase Console. ($raw)",
                    "Το όριο χρήσης AI (Quota) στο έργο Firebase έχει εξαντληθεί. Έλεγξε τα όρια στη Firebase Console. ($raw)",
                    "AI quota limit reached on your Firebase project. Please check quotas/billing in the Firebase Console. ($raw)"
                )
            lower.contains("app check") || lower.contains("403") ->
                language.pick(
                    "App-Check-Verifizierung fehlgeschlagen (403). Bitte App neu starten oder Firebase App Check prüfen. ($raw)",
                    "Η επαλήθευση App Check απέτυχε (403). Κάνε επανεκκίνηση ή έλεγξε το Firebase App Check. ($raw)",
                    "App Check verification failed (403). Please restart the app or check Firebase App Check. ($raw)"
                )
            else -> raw
        }
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            trimmed.substring(firstBrace, lastBrace + 1)
        } else {
            trimmed
        }
    }

    private fun parseLessonJson(
        jsonString: String,
        style: TaiChiStyle,
        dayNumber: Long,
        language: AppLanguage,
    ): SavedLesson {
        val json = JSONObject(extractJsonObject(jsonString))
        val defaultTitle = "${language.pick("Tag", "Ημέρα", "Day")} $dayNumber"
        val defaultDuration = language.pick("ca. 10–15 Minuten", "περ. 10–15 λεπτά", "approx. 10–15 minutes")
        val title = json.optString("title", defaultTitle).trim().ifBlank { defaultTitle }.take(160)
        val durationLabel = json.optString("durationLabel", defaultDuration).trim().ifBlank { defaultDuration }.take(60)
        val warmupText = json.optString("warmupText", "").trim().take(3000)
        val mainFormText = json.optString("mainFormText", "").trim().take(6000)
        val closingText = json.optString("closingText", "").trim().take(3000)
        val dailyTip = json.optString("dailyTip", "").trim().take(1000)
        if (mainFormText.isBlank() && warmupText.isBlank()) {
            throw IllegalStateException(
                language.pick(
                    "Die erzeugte Lektion war unvollständig.",
                    "Το μάθημα που δημιουργήθηκε ήταν ελλιπές.",
                    "The generated lesson was incomplete."
                )
            )
        }
        return SavedLesson(
            style = style.firestoreValue,
            dayNumber = dayNumber,
            title = title,
            durationLabel = durationLabel,
            warmupText = warmupText,
            mainFormText = mainFormText,
            closingText = closingText,
            dailyTip = dailyTip,
            completed = false,
        )
    }
}
