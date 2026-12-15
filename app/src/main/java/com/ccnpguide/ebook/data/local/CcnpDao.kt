package com.ccnpguide.ebook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CcnpDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE pdfPageIndex = :pdfPageIndex")
    suspend fun deleteBookmark(pdfPageIndex: Int)

    @Query("SELECT * FROM page_notes ORDER BY updatedAtMillis DESC")
    fun observeNotes(): Flow<List<PageNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: PageNoteEntity)

    @Query("DELETE FROM page_notes WHERE pdfPageIndex = :pdfPageIndex")
    suspend fun deleteNote(pdfPageIndex: Int)

    @Query("SELECT * FROM chapter_progress WHERE isCompleted = 1")
    fun observeCompletedChapters(): Flow<List<ChapterProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Query("SELECT * FROM quiz_scores")
    fun observeQuizScores(): Flow<List<QuizScoreEntity>>

    @Query("SELECT * FROM quiz_scores WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getQuizScore(chapterId: String): QuizScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuizScore(score: QuizScoreEntity)
}
