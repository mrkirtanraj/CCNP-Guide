package com.ccnpguide.ebook.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.model.BookId
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.ReaderThemeMode
import com.ccnpguide.ebook.ui.CcnpUiState
import com.ccnpguide.ebook.ui.theme.CobaltPrimary
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked
import com.ccnpguide.ebook.ui.theme.ReaderNightBg
import com.ccnpguide.ebook.ui.theme.ReaderPaperBg
import com.ccnpguide.ebook.ui.theme.ReaderSepiaBg
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    initialPageIndex: Int,
    uiState: CcnpUiState,
    onRenderPage: suspend (Int, Int, Boolean) -> Bitmap?,
    onPageChanged: (Int) -> Unit,
    onBack: () -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onCycleTheme: () -> Unit,
    onToggleChapterDone: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    onRestorePurchase: () -> Unit
) {
    val totalPages = uiState.totalPdfPages.coerceAtLeast(1)
    val safeInitial = initialPageIndex.coerceIn(0, totalPages - 1)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    var showChaptersSheet by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var activeZoomScale by remember { mutableFloatStateOf(1f) }
    var sliderDragPage by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                activeZoomScale = 1f
                onPageChanged(page)
            }
    }

    val currentPage = pagerState.currentPage
    val currentBook = CcnpCatalog.bookForPdfPage(currentPage)
    val currentChapter = CcnpCatalog.chapterForPdfPage(currentPage)
    val isBookmarked = uiState.bookmarks.any { it.pdfPageIndex == currentPage }
    val currentNote = uiState.notes.firstOrNull { it.pdfPageIndex == currentPage }
    val isCurrentChapterDone = currentChapter != null && currentChapter.id in uiState.completedChapterIds

    val readerCanvasBg = when (uiState.readerThemeMode) {
        ReaderThemeMode.PAPER -> ReaderPaperBg
        ReaderThemeMode.SEPIA -> ReaderSepiaBg
        ReaderThemeMode.NIGHT -> ReaderNightBg
    }

    val sepiaFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.96f, 0f, 0f, 0f, 0f,
                    0f, 0.91f, 0f, 0f, 0f,
                    0f, 0f, 0.80f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Scaffold(
        containerColor = readerCanvasBg,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentChapter?.let { "Ch ${it.number}: ${it.title}" }
                                ?: "${currentBook.title} · Overview",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentBook.title} · Page ${currentPage + 1} of $totalPages · ${uiState.readerThemeMode.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onCycleTheme,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_theme_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = "Switch reading theme (${uiState.readerThemeMode.label})"
                        )
                    }

                    IconButton(
                        onClick = { onToggleBookmark(currentPage) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookmark_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark page",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { showNoteDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("add_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Add or edit page note",
                            tint = if (currentNote != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { showChaptersSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chapters_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.List,
                            contentDescription = "Open chapters index"
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "p.${((sliderDragPage?.roundToInt()) ?: currentPage) + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Slider(
                            value = sliderDragPage ?: currentPage.toFloat(),
                            onValueChange = { sliderDragPage = it },
                            onValueChangeFinished = {
                                val target = (sliderDragPage ?: currentPage.toFloat())
                                    .roundToInt()
                                    .coerceIn(0, totalPages - 1)
                                sliderDragPage = null
                                scope.launch { pagerState.scrollToPage(target) }
                            },
                            valueRange = 0f..(totalPages - 1).coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_page_slider")
                        )
                        Text(
                            text = "$totalPages",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = { scope.launch { pagerState.scrollToPage(CcnpCatalog.BOOK_1_COVER_PAGE) } }
                            ) {
                                Text("Book 1: Routing")
                            }
                            TextButton(
                                onClick = { scope.launch { pagerState.scrollToPage(CcnpCatalog.BOOK_2_COVER_PAGE) } }
                            ) {
                                Text("Book 2: Switching")
                            }
                        }

                        if (currentChapter != null) {
                            TextButton(
                                onClick = { onToggleChapterDone(currentChapter.id) },
                                modifier = Modifier.testTag("reader_mark_done_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCurrentChapterDone) EmeraldUnlocked else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCurrentChapterDone) "Completed" else "Mark Done",
                                    color = if (isCurrentChapterDone) EmeraldUnlocked else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(readerCanvasBg)
        ) {
            val density = LocalDensity.current
            val targetRenderWidthPx = remember(maxWidth) {
                with(density) { (maxWidth.toPx() * 1.6f).roundToInt().coerceIn(900, 2100) }
            }

            HorizontalPager(
                state = pagerState,
                userScrollEnabled = activeZoomScale <= 1.05f,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val isAccessible = CcnpCatalog.canAccessPage(pageIndex, uiState.isFullUnlocked)

                if (!isAccessible) {
                    LockedPageGate(
                        pageIndex = pageIndex,
                        displayPrice = uiState.billingState.displayPrice,
                        onUnlockClick = onOpenPaywall,
                        onRestoreClick = onRestorePurchase
                    )
                } else {
                    ZoomablePdfPage(
                        pageIndex = pageIndex,
                        renderWidthPx = targetRenderWidthPx,
                        themeMode = uiState.readerThemeMode,
                        sepiaFilter = sepiaFilter,
                        onRenderPage = onRenderPage,
                        onZoomChanged = { scale ->
                            if (pageIndex == pagerState.currentPage) {
                                activeZoomScale = scale
                            }
                        }
                    )
                }
            }
        }
    }

    if (showChaptersSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showChaptersSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Jump to Chapter (24 Chapters · 247 Pages)",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CcnpCatalog.chapters, key = { it.id }) { chapter ->
                        val isUnlocked = uiState.isFullUnlocked || chapter.isFreePreview
                        val isCurrent = chapter.id == currentChapter?.id
                        Surface(
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showChaptersSheet = false
                                    if (isUnlocked) {
                                        scope.launch { pagerState.scrollToPage(chapter.startPdfPage) }
                                    } else {
                                        onOpenPaywall()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (chapter.bookId == BookId.ROUTING) "R-${chapter.number}" else "S-${chapter.number}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = chapter.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "PDF p.${chapter.startPdfPage + 1}–${chapter.endPdfPage + 1}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var noteDraft by remember(currentPage, currentNote) {
            mutableStateOf(currentNote?.noteText.orEmpty())
        }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Note · PDF Page ${currentPage + 1}") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Write exam tips, CLI notes, or subnet reminders…") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("page_note_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(currentPage, noteDraft)
                        showNoteDialog = false
                    },
                    modifier = Modifier.testTag("save_note_button")
                ) {
                    Text("Save Offline")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ZoomablePdfPage(
    pageIndex: Int,
    renderWidthPx: Int,
    themeMode: ReaderThemeMode,
    sepiaFilter: ColorFilter,
    onRenderPage: suspend (Int, Int, Boolean) -> Bitmap?,
    onZoomChanged: (Float) -> Unit
) {
    val nightInvert = themeMode == ReaderThemeMode.NIGHT
    var bitmap by remember(pageIndex, nightInvert) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(pageIndex, nightInvert) { mutableStateOf(true) }
    var scale by remember(pageIndex) { mutableFloatStateOf(1f) }
    var offsetX by remember(pageIndex) { mutableFloatStateOf(0f) }
    var offsetY by remember(pageIndex) { mutableFloatStateOf(0f) }

    LaunchedEffect(pageIndex, renderWidthPx, nightInvert) {
        isLoading = true
        bitmap = onRenderPage(pageIndex, renderWidthPx, nightInvert)
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(pageIndex) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.1f) {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            scale = 2f
                        }
                        onZoomChanged(scale)
                    }
                )
            }
            .pointerInput(pageIndex) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val updatedScale = (scale * zoom).coerceIn(1f, 3.5f)
                    scale = updatedScale
                    if (updatedScale > 1.05f) {
                        val maxOffsetX = (size.width * (updatedScale - 1f)) / 2f
                        val maxOffsetY = (size.height * (updatedScale - 1f)) / 2f
                        offsetX = (offsetX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                        offsetY = (offsetY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                    } else {
                        offsetX = 0f
                        offsetY = 0f
                    }
                    onZoomChanged(updatedScale)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val pageBitmap = bitmap
        if (pageBitmap != null && !pageBitmap.isRecycled) {
            Image(
                bitmap = pageBitmap.asImageBitmap(),
                contentDescription = "CCNP PDF page ${pageIndex + 1}",
                contentScale = ContentScale.Fit,
                colorFilter = if (themeMode == ReaderThemeMode.SEPIA) sepiaFilter else null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offsetX,
                        translationY = offsetY
                    )
            )
        } else if (isLoading) {
            CircularProgressIndicator()
        } else {
            Text(
                text = "Unable to render page ${pageIndex + 1}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (scale > 1.1f) {
            Surface(
                onClick = {
                    scale = 1f
                    offsetX = 0f
                    offsetY = 0f
                    onZoomChanged(1f)
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomOutMap,
                        contentDescription = "Reset zoom",
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Reset ${(scale * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun LockedPageGate(
    pageIndex: Int,
    displayPrice: String,
    onUnlockClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    val chapter = CcnpCatalog.chapterForPdfPage(pageIndex)
    val book = CcnpCatalog.bookForPdfPage(pageIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Page locked",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = chapter?.let { "${book.title} · Chapter ${it.number}" } ?: book.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = chapter?.title ?: "Full CCNP Study Combo",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = chapter?.summary
                        ?: "Unlock all 24 chapters and 247 pages for complete offline CCNP exam preparation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Button(
                    onClick = onUnlockClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("locked_gate_unlock_button")
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unlock All 247 Pages · $displayPrice",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onRestoreClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore Previous Purchase")
                }
            }
        }
    }
}
