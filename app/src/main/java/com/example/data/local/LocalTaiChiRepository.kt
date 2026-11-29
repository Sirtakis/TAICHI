package com.example.data.local

import com.example.data.model.JournalEntry
import com.example.data.model.SavedLesson
import com.example.data.model.TaiChiStyle
import com.example.data.model.UserProgress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalTaiChiRepository(
    private val dao: TaiChiDao,
) {
    fun observeUserProgress(): Flow<UserProgress> =
        dao.observeUserProgress().map { entity ->
            entity?.toDomain() ?: UserProgress()
        }

    fun observeLessons(): Flow<List<SavedLesson>> =
        dao.observeLessons().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun getLessonById(lessonId: String): SavedLesson? = try {
        val safeId = sanitizeId(lessonId)
        if (safeId.isBlank()) null else dao.getLessonById(safeId)?.toDomain()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    fun observeJournalEntries(): Flow<List<JournalEntry>> =
        dao.observeJournalEntries().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun ensureUserProgressInitialized(): Result<Unit> = try {
        if (dao.getUserProgressOnce() == null) {
            dao.upsertUserProgress(UserProgressEntity())
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateSelectedStyle(style: TaiChiStyle): Result<Unit> = try {
        val existing = dao.getUserProgressOnce() ?: UserProgressEntity()
        dao.upsertUserProgress(
            existing.copy(
                selectedStyle = style.firestoreValue,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveLesson(lessonId: String, lesson: SavedLesson): Result<Unit> = try {
        val safeId = sanitizeId(lessonId)
        require(safeId.isNotBlank()) { "Lesson ID darf nicht leer sein." }
        dao.upsertLesson(lesson.toEntity(safeId))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun markDayCompleted(
        dayNumber: Long,
        lessonId: String,
        addedMinutes: Long,
    ): Result<Unit> = try {
        val now = System.currentTimeMillis()
        val safeMinutes = addedMinutes.coerceIn(1L, 120L)
        val existingEntity = dao.getUserProgressOnce() ?: UserProgressEntity()
        val existing = existingEntity.toDomain()

        if (dayNumber in 1L..30L) {
            val updatedCompleted = (existing.completedDays + dayNumber)
                .filter { it in 1L..30L }
                .distinct()
                .sorted()
            val nextDay = if (dayNumber >= existing.currentDay) {
                (dayNumber + 1L).coerceAtMost(30L)
            } else {
                existing.currentDay.coerceIn(1L, 30L)
            }
            val updatedMinutes = (existing.totalPracticeMinutes + safeMinutes).coerceIn(0L, 100_000L)
            dao.upsertUserProgress(
                existingEntity.copy(
                    currentDay = nextDay,
                    completedDaysCsv = updatedCompleted.joinToString(","),
                    totalPracticeMinutes = updatedMinutes,
                    updatedAtMillis = now,
                )
            )
        } else {
            val updatedMinutes = (existing.totalPracticeMinutes + safeMinutes).coerceIn(0L, 100_000L)
            dao.upsertUserProgress(
                existingEntity.copy(
                    totalPracticeMinutes = updatedMinutes,
                    updatedAtMillis = now,
                )
            )
        }

        val safeLessonId = sanitizeId(lessonId)
        if (safeLessonId.isNotBlank()) {
            dao.markLessonCompleted(safeLessonId, now)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveJournalEntry(entry: JournalEntry): Result<Long> = try {
        val rowId = dao.insertJournalEntry(entry.toEntity())
        Result.success(rowId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteJournalEntry(entryId: Long): Result<Unit> = try {
        dao.deleteJournalEntryById(entryId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    companion object {
        fun buildLessonId(style: TaiChiStyle, dayNumber: Long): String =
            "${style.firestoreValue}_day_$dayNumber"

        private fun sanitizeId(raw: String): String =
            raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
    }
}
