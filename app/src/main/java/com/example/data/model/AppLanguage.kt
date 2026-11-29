package com.example.data.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val shortCode: String,
    val nativeLabel: String,
    val englishName: String,
) {
    GERMAN(
        code = "de",
        shortCode = "DE",
        nativeLabel = "Deutsch",
        englishName = "German",
    ),
    GREEK(
        code = "el",
        shortCode = "EL",
        nativeLabel = "Ελληνικά",
        englishName = "Greek",
    ),
    ENGLISH(
        code = "en",
        shortCode = "EN",
        nativeLabel = "English",
        englishName = "English",
    );

    fun pick(de: String, el: String, en: String): String = when (this) {
        GERMAN -> de
        GREEK -> el
        ENGLISH -> en
    }

    fun javaLocale(): Locale = when (this) {
        GERMAN -> Locale.GERMAN
        GREEK -> Locale("el", "GR")
        ENGLISH -> Locale.ENGLISH
    }

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: GERMAN
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.GERMAN }

@Composable
fun tr(de: String, el: String, en: String): String {
    return LocalAppLanguage.current.pick(de = de, el = el, en = en)
}
