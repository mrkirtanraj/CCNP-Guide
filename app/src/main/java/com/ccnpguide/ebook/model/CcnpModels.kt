package com.ccnpguide.ebook.model

enum class BookId(val title: String, val subtitle: String, val badge: String) {
    ROUTING(
        title = "CCNP Routing",
        subtitle = "The Complete Guide · 10 Chapters",
        badge = "BOOK 1"
    ),
    SWITCHING(
        title = "CCNP Switching",
        subtitle = "The Complete Guide · 14 Chapters",
        badge = "BOOK 2"
    )
}

enum class ReaderThemeMode(val label: String) {
    PAPER("Paper"),
    SEPIA("Sepia"),
    NIGHT("Night")
}

data class CcnpSection(
    val title: String,
    val pdfPageIndex: Int // 0-based index into ccnp_combo.pdf
)

data class CcnpChapter(
    val id: String,
    val bookId: BookId,
    val number: Int,
    val title: String,
    val summary: String,
    val startPdfPage: Int, // 0-based inclusive
    val endPdfPage: Int,   // 0-based inclusive
    val isFreePreview: Boolean,
    val sections: List<CcnpSection>
) {
    val pageCount: Int get() = (endPdfPage - startPdfPage) + 1
}

data class CliCommandEntry(
    val id: String,
    val bookId: BookId,
    val topic: String,
    val title: String,
    val commandSnippet: String,
    val verifyCommand: String,
    val examTip: String,
    val pdfPageIndex: Int,
    val isFreePreview: Boolean
)

data class QuizQuestion(
    val id: String,
    val chapterId: String,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val pdfPageIndex: Int
)
