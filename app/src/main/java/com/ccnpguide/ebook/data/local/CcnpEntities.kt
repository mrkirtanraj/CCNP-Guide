package com.ccnpguide.ebook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val pdfPageIndex: Int,
    val bookId: String,
    val chapterTitle: String,
    val createdAtMillis: Long
)

@Entity(tableName = "page_notes")
data class PageNoteEntity(
    @PrimaryKey val pdfPageIndex: Int,
    val bookId: String,
    val chapterTitle: String,
    val noteText: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: String,
    val isCompleted: Boolean,
    val completedAtMillis: Long
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey val chapterId: String,
    val bestScore: Int,
    val lastScore: Int,
    val totalQuestions: Int,
    val attempts: Int,
    val updatedAtMillis: Long
)
