package com.ccnpguide.ebook.data.local

import com.ccnpguide.ebook.model.CcnpCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudyRepository(private val dao: CcnpDao) {

    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val notes: Flow<List<PageNoteEntity>> = dao.observeNotes()
    val completedChapterIds: Flow<Set<String>> = dao.observeCompletedChapters()
        .map { list -> list.map { it.chapterId }.toSet() }
    val quizScores: Flow<Map<String, QuizScoreEntity>> = dao.observeQuizScores()
        .map { list -> list.associateBy { it.chapterId } }

    suspend fun toggleBookmark(pdfPageIndex: Int, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(pdfPageIndex)
        } else {
            val book = CcnpCatalog.bookForPdfPage(pdfPageIndex)
            val chapter = CcnpCatalog.chapterForPdfPage(pdfPageIndex)
            dao.upsertBookmark(
                BookmarkEntity(
                    pdfPageIndex = pdfPageIndex,
                    bookId = book.name,
                    chapterTitle = chapter?.let { "Ch ${it.number}: ${it.title}" }
                        ?: "${book.title} · Front Matter",
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveNote(pdfPageIndex: Int, noteText: String) {
        val trimmed = noteText.trim()
        if (trimmed.isEmpty()) {
            dao.deleteNote(pdfPageIndex)
            return
        }
        val book = CcnpCatalog.bookForPdfPage(pdfPageIndex)
        val chapter = CcnpCatalog.chapterForPdfPage(pdfPageIndex)
        dao.upsertNote(
            PageNoteEntity(
                pdfPageIndex = pdfPageIndex,
                bookId = book.name,
                chapterTitle = chapter?.let { "Ch ${it.number}: ${it.title}" }
                    ?: "${book.title} · Front Matter",
                noteText = trimmed,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(pdfPageIndex: Int) {
        dao.deleteNote(pdfPageIndex)
    }

    suspend fun setChapterCompleted(chapterId: String, completed: Boolean) {
        dao.upsertChapterProgress(
            ChapterProgressEntity(
                chapterId = chapterId,
                isCompleted = completed,
                completedAtMillis = if (completed) System.currentTimeMillis() else 0L
            )
        )
    }

    suspend fun recordQuizAttempt(chapterId: String, score: Int, totalQuestions: Int) {
        val existing = dao.getQuizScore(chapterId)
        val newBest = maxOf(existing?.bestScore ?: 0, score)
        val attempts = (existing?.attempts ?: 0) + 1
        dao.upsertQuizScore(
            QuizScoreEntity(
                chapterId = chapterId,
                bestScore = newBest,
                lastScore = score,
                totalQuestions = totalQuestions,
                attempts = attempts,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }
}
