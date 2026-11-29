package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaiChiDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(entity: UserProgressEntity)

    @Query("SELECT * FROM saved_lessons ORDER BY updatedAtMillis DESC")
    fun observeLessons(): Flow<List<SavedLessonEntity>>

    @Query("SELECT * FROM saved_lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): SavedLessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(entity: SavedLessonEntity)

    @Query("UPDATE saved_lessons SET completed = 1, updatedAtMillis = :updatedAtMillis WHERE id = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, updatedAtMillis: Long)

    @Query("SELECT * FROM journal_entries ORDER BY createdAtMillis DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Query("DELETE FROM journal_entries WHERE id = :entryId")
    suspend fun deleteJournalEntryById(entryId: Long)
}
