package com.ccnpguide.ebook

import com.ccnpguide.ebook.billing.BillingManager
import com.ccnpguide.ebook.billing.RazorpayPaymentManager
import com.ccnpguide.ebook.model.BookId
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.CcnpQuizCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogCoversAllChaptersAndEnforces149UnlockGating() {
        assertEquals(24, CcnpCatalog.chapters.size)
        assertEquals(10, CcnpCatalog.chaptersForBook(BookId.ROUTING).size)
        assertEquals(14, CcnpCatalog.chaptersForBook(BookId.SWITCHING).size)

        assertTrue(CcnpCatalog.canAccessPage(0, isFullUnlocked = false))
        assertTrue(CcnpCatalog.canAccessPage(7, isFullUnlocked = false))
        assertTrue(CcnpCatalog.canAccessPage(135, isFullUnlocked = false))

        assertFalse(CcnpCatalog.canAccessPage(22, isFullUnlocked = false))
        assertFalse(CcnpCatalog.canAccessPage(188, isFullUnlocked = false))
        assertTrue(CcnpCatalog.canAccessPage(22, isFullUnlocked = true))
        assertTrue(CcnpCatalog.canAccessPage(188, isFullUnlocked = true))

        assertEquals("₹149", BillingManager.FALLBACK_PRICE_INR)
        assertTrue(CcnpCatalog.cliReferenceEntries.isNotEmpty())
    }

    @Test
    fun routingQuizBankCoversAllTenChaptersWithValidQuestions() {
        val routingChapters = CcnpCatalog.chaptersForBook(BookId.ROUTING)
        assertEquals(10, routingChapters.size)

        routingChapters.forEach { chapter ->
            val questions = CcnpQuizCatalog.questionsForChapter(chapter.id)
            assertTrue("Chapter ${chapter.id} should have at least 3 questions", questions.size >= 3)
            questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.correctOptionIndex in 0..3)
                assertTrue(q.explanation.isNotBlank())
                assertTrue(q.pdfPageIndex in 0 until CcnpCatalog.TOTAL_PDF_PAGES)
            }
        }

        val mockExam = CcnpQuizCatalog.questionsForChapter(CcnpQuizCatalog.MOCK_EXAM_CHAPTER_ID)
        assertEquals(CcnpQuizCatalog.MOCK_EXAM_QUESTION_COUNT, mockExam.size)
        assertEquals(10, mockExam.map { it.chapterId }.distinct().size)

        assertTrue(CcnpQuizCatalog.isQuizFreePreview("r_ch01"))
        assertFalse(CcnpQuizCatalog.isQuizFreePreview("r_ch04"))
        assertFalse(CcnpQuizCatalog.isQuizFreePreview(CcnpQuizCatalog.MOCK_EXAM_CHAPTER_ID))
    }

    @Test
    fun razorpayConfigValidatesKeyFormatAnd149InrPaise() {
        assertEquals(14900, RazorpayPaymentManager.AMOUNT_PAISE)
        assertEquals("INR", RazorpayPaymentManager.CURRENCY)
        assertFalse(RazorpayPaymentManager.isValidRazorpayKey(""))
        assertFalse(RazorpayPaymentManager.isValidRazorpayKey("MY_RAZORPAY_KEY_ID"))
        assertFalse(RazorpayPaymentManager.isValidRazorpayKey("invalid_key"))
        assertTrue(RazorpayPaymentManager.isValidRazorpayKey("rzp_test_1234567890"))
        assertTrue(RazorpayPaymentManager.isValidRazorpayKey("rzp_live_abcdef1234"))
    }
}
