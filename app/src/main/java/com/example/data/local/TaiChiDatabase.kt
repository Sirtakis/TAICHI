package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserProgressEntity::class, SavedLessonEntity::class, JournalEntryEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class TaiChiDatabase : RoomDatabase() {
    abstract fun taiChiDao(): TaiChiDao

    companion object {
        @Volatile
        private var instance: TaiChiDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS journal_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dayNumber INTEGER NOT NULL,
                        lessonTitle TEXT NOT NULL,
                        style TEXT NOT NULL,
                        moodId TEXT NOT NULL,
                        mindfulnessLevel INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TaiChiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaiChiDatabase::class.java,
                    "tai_chi_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
