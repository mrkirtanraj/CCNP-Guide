package com.ccnpguide.ebook.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ccnpguide.ebook.billing.BillingManager
import com.ccnpguide.ebook.billing.BillingUiState
import com.ccnpguide.ebook.billing.RazorpayPaymentManager
import com.ccnpguide.ebook.billing.RazorpayUiState
import com.ccnpguide.ebook.data.local.BookmarkEntity
import com.ccnpguide.ebook.data.local.CcnpDatabase
import com.ccnpguide.ebook.data.local.EntitlementPreferences
import com.ccnpguide.ebook.data.local.OfflineAppPreferences
import com.ccnpguide.ebook.data.local.PageNoteEntity
import com.ccnpguide.ebook.data.local.QuizScoreEntity
import com.ccnpguide.ebook.data.local.StudyRepository
import com.ccnpguide.ebook.data.pdf.OfflinePdfRepository
import com.ccnpguide.ebook.model.BookId
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.ReaderThemeMode
import com.razorpay.PaymentData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CcnpUiState(
    val totalPdfPages: Int = CcnpCatalog.TOTAL_PDF_PAGES,
    val isPdfReady: Boolean = false,
    val isFullUnlocked: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val lastReadPdfPage: Int = 0,
    val readerThemeMode: ReaderThemeMode = ReaderThemeMode.PAPER,
    val selectedLibraryBook: BookId? = null,
    val searchQuery: String = "",
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val notes: List<PageNoteEntity> = emptyList(),
    val completedChapterIds: Set<String> = emptySet(),
    val quizScores: Map<String, QuizScoreEntity> = emptyMap(),
    val billingState: BillingUiState = BillingUiState(),
    val razorpayState: RazorpayUiState = RazorpayUiState(),
    val showPaywallSheet: Boolean = false
)

class CcnpViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CcnpDatabase.getInstance(application)
    private val studyRepository = StudyRepository(database.ccnpDao())
    private val entitlementPreferences = EntitlementPreferences(application)
    private val pdfRepository = OfflinePdfRepository(application)
    private val billingManager = BillingManager(application, entitlementPreferences)
    private val razorpayManager = RazorpayPaymentManager(entitlementPreferences)

    private val localFilterState = MutableStateFlow(LocalFilterState())

    private data class LocalFilterState(
        val totalPages: Int = CcnpCatalog.TOTAL_PDF_PAGES,
        val isPdfReady: Boolean = false,
        val selectedBook: BookId? = null,
        val searchQuery: String = "",
        val showPaywallSheet: Boolean = false
    )

    private val studyCombined = combine(
        studyRepository.bookmarks,
        studyRepository.notes,
        studyRepository.completedChapterIds,
        studyRepository.quizScores
    ) { bookmarks, notes, completed, quizScores ->
        StudyDataSnapshot(bookmarks, notes, completed, quizScores)
    }

    private data class StudyDataSnapshot(
        val bookmarks: List<BookmarkEntity>,
        val notes: List<PageNoteEntity>,
        val completedChapterIds: Set<String>,
        val quizScores: Map<String, QuizScoreEntity>
    )

    val uiState: StateFlow<CcnpUiState> = combine(
        localFilterState,
        entitlementPreferences.preferencesFlow,
        studyCombined,
        billingManager.state,
        razorpayManager.state
    ) { local, prefs: OfflineAppPreferences, study, billing, razorpay ->
        CcnpUiState(
            totalPdfPages = local.totalPages,
            isPdfReady = local.isPdfReady,
            isFullUnlocked = prefs.isFullComboUnlocked,
            isPendingPurchase = prefs.isPendingPurchase,
            lastReadPdfPage = prefs.lastReadPdfPage.coerceIn(0, (local.totalPages - 1).coerceAtLeast(0)),
            readerThemeMode = prefs.readerThemeMode,
            selectedLibraryBook = local.selectedBook,
            searchQuery = local.searchQuery,
            bookmarks = study.bookmarks,
            notes = study.notes,
            completedChapterIds = study.completedChapterIds,
            quizScores = study.quizScores,
            billingState = billing,
            razorpayState = razorpay,
            showPaywallSheet = local.showPaywallSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CcnpUiState()
    )

    init {
        billingManager.startConnection()
        viewModelScope.launch {
            val count = runCatching { pdfRepository.ensureInitialized() }
                .getOrDefault(CcnpCatalog.TOTAL_PDF_PAGES)
            localFilterState.update {
                it.copy(
                    totalPages = if (count > 0) count else CcnpCatalog.TOTAL_PDF_PAGES,
                    isPdfReady = count > 0
                )
            }
        }
    }

    fun onResume() {
        billingManager.onResume()
    }

    fun selectLibraryBook(bookId: BookId?) {
        localFilterState.update { it.copy(selectedBook = bookId) }
    }

    fun updateSearchQuery(query: String) {
        localFilterState.update { it.copy(searchQuery = query) }
    }

    fun openPaywall() {
        billingManager.clearMessage()
        razorpayManager.clearMessage()
        localFilterState.update { it.copy(showPaywallSheet = true) }
    }

    fun dismissPaywall() {
        localFilterState.update { it.copy(showPaywallSheet = false) }
    }

    fun purchaseFullCombo(activity: Activity) {
        razorpayManager.clearMessage()
        billingManager.launchPurchaseFlow(activity)
    }

    fun purchaseViaRazorpay(activity: Activity) {
        billingManager.clearMessage()
        razorpayManager.startCheckout(activity)
    }

    fun onRazorpayPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        razorpayManager.handlePaymentSuccess(razorpayPaymentId, paymentData)
    }

    fun onRazorpayPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        razorpayManager.handlePaymentError(code, response, paymentData)
    }

    fun restorePurchase() {
        razorpayManager.clearMessage()
        billingManager.restorePurchases()
    }

    fun clearBillingMessage() {
        billingManager.clearMessage()
        razorpayManager.clearMessage()
    }

    fun updateLastReadPage(pageIndex: Int) {
        viewModelScope.launch {
            entitlementPreferences.updateLastReadPage(pageIndex)
        }
    }

    fun cycleReaderTheme() {
        val next = when (uiState.value.readerThemeMode) {
            ReaderThemeMode.PAPER -> ReaderThemeMode.SEPIA
            ReaderThemeMode.SEPIA -> ReaderThemeMode.NIGHT
            ReaderThemeMode.NIGHT -> ReaderThemeMode.PAPER
        }
        viewModelScope.launch {
            entitlementPreferences.updateReaderTheme(next)
        }
    }

    fun setReaderTheme(mode: ReaderThemeMode) {
        viewModelScope.launch {
            entitlementPreferences.updateReaderTheme(mode)
        }
    }

    fun toggleBookmark(pageIndex: Int) {
        val isBookmarked = uiState.value.bookmarks.any { it.pdfPageIndex == pageIndex }
        viewModelScope.launch {
            studyRepository.toggleBookmark(pageIndex, isBookmarked)
        }
    }

    fun saveNote(pageIndex: Int, text: String) {
        viewModelScope.launch {
            studyRepository.saveNote(pageIndex, text)
        }
    }

    fun deleteNote(pageIndex: Int) {
        viewModelScope.launch {
            studyRepository.deleteNote(pageIndex)
        }
    }

    fun toggleChapterCompleted(chapterId: String) {
        val currentlyDone = chapterId in uiState.value.completedChapterIds
        viewModelScope.launch {
            studyRepository.setChapterCompleted(chapterId, !currentlyDone)
        }
    }

    fun recordQuizResult(chapterId: String, score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            studyRepository.recordQuizAttempt(chapterId, score, totalQuestions)
        }
    }

    suspend fun renderPdfPage(
        pageIndex: Int,
        targetWidthPx: Int,
        nightInvert: Boolean
    ): Bitmap? {
        if (!CcnpCatalog.canAccessPage(pageIndex, uiState.value.isFullUnlocked)) {
            return null
        }
        val bitmap = pdfRepository.renderPage(pageIndex, targetWidthPx, nightInvert)
        if (bitmap != null) {
            viewModelScope.launch {
                pdfRepository.prefetchAround(pageIndex, targetWidthPx, nightInvert)
            }
        }
        return bitmap
    }

    override fun onCleared() {
        super.onCleared()
        pdfRepository.close()
        billingManager.destroy()
    }
}
