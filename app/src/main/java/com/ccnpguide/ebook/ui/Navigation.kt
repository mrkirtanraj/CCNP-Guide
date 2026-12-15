package com.ccnpguide.ebook.ui

import kotlinx.serialization.Serializable

@Serializable
data object LibraryRoute

@Serializable
data object QuickRefRoute

@Serializable
data object QuizRoute

@Serializable
data object BookmarksRoute

@Serializable
data class ReaderRoute(val pageIndex: Int = 0)

@Serializable
data class QuizSessionRoute(val chapterId: String)
