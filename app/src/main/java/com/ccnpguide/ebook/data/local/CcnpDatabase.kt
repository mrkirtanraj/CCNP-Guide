package com.ccnpguide.ebook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BookmarkEntity::class,
        PageNoteEntity::class,
        ChapterProgressEntity::class,
        QuizScoreEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CcnpDatabase : RoomDatabase() {
    abstract fun ccnpDao(): CcnpDao

    companion object {
        @Volatile
        private var instance: CcnpDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_scores` (
                        `chapterId` TEXT NOT NULL,
                        `bestScore` INTEGER NOT NULL,
                        `lastScore` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`chapterId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CcnpDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CcnpDatabase::class.java,
                    "ccnp_study_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
