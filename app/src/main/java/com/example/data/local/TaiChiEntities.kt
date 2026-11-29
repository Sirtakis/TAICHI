package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.JournalEntry
import com.example.data.model.PracticeMood
import com.example.data.model.SavedLesson
import com.example.data.model.TaiChiStyle
import com.example.data.model.UserProgress

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val selectedStyle: String = TaiChiStyle.YANG.firestoreValue,
    val currentDay: Long = 1L,
    val completedDaysCsv: String = "",
    val totalPracticeMinutes: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun toDomain(): UserProgress {
        val days = completedDaysCsv
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .filter { it in 1L..30L }
            .distinct()
            .sorted()
        return UserProgress(
            id = "local",
            selectedStyle = selectedStyle,
            currentDay = currentDay.coerceIn(1L, 30L),
            completedDays = days,
            totalPracticeMinutes = totalPracticeMinutes.coerceAtLeast(0L),
        )
    }
}

@Entity(tableName = "saved_lessons")
data class SavedLessonEntity(
    @PrimaryKey val id: String,
    val style: String,
    val dayNumber: Long,
    val title: String,
    val durationLabel: String,
    val warmupText: String,
    val mainFormText: String,
    val closingText: String,
    val dailyTip: String,
    val completed: Boolean,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun toDomain(): SavedLesson = SavedLesson(
        id = id,
        style = style,
        dayNumber = dayNumber,
        title = title,
        durationLabel = durationLabel,
        warmupText = warmupText,
        mainFormText = mainFormText,
        closingText = closingText,
        dailyTip = dailyTip,
        completed = completed,
    )
}

fun SavedLesson.toEntity(lessonId: String): SavedLessonEntity = SavedLessonEntity(
    id = lessonId,
    style = TaiChiStyle.fromString(style).firestoreValue,
    dayNumber = dayNumber.coerceIn(0L, 30L),
    title = title.trim().ifBlank { "Tai-Chi-Übung" }.take(160),
    durationLabel = durationLabel.trim().ifBlank { "ca. 10–15 Minuten" }.take(60),
    warmupText = warmupText.trim().ifBlank { "Sanftes Gelenklockern" }.take(3000),
    mainFormText = mainFormText.trim().ifBlank { "Ruhige Grundbewegung im Atemfluss" }.take(6000),
    closingText = closingText.trim().ifBlank { "Stehende Meditation & Qi sammeln" }.take(3000),
    dailyTip = dailyTip.trim().ifBlank { "Schultern weich senken und ruhig ausatmen." }.take(1000),
    completed = completed,
    updatedAtMillis = System.currentTimeMillis(),
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayNumber: Int,
    val lessonTitle: String,
    val style: String,
    val moodId: String,
    val mindfulnessLevel: Int,
    val note: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    fun toDomain(): JournalEntry = JournalEntry(
        id = id,
        dayNumber = dayNumber,
        lessonTitle = lessonTitle,
        style = style,
        mood = PracticeMood.fromId(moodId),
        mindfulnessLevel = mindfulnessLevel.coerceIn(1, 5),
        note = note,
        createdAtMillis = createdAtMillis,
    )
}

fun JournalEntry.toEntity(): JournalEntryEntity = JournalEntryEntity(
    id = id,
    dayNumber = dayNumber.coerceIn(-1, 30),
    lessonTitle = lessonTitle.trim().take(160),
    style = TaiChiStyle.fromString(style).firestoreValue,
    moodId = mood.id,
    mindfulnessLevel = mindfulnessLevel.coerceIn(1, 5),
    note = note.trim().take(2000),
    createdAtMillis = createdAtMillis,
)
