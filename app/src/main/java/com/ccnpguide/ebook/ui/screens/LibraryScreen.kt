package com.ccnpguide.ebook.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.model.BookId
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.CcnpChapter
import com.ccnpguide.ebook.ui.CcnpUiState
import com.ccnpguide.ebook.ui.theme.AmberBright
import com.ccnpguide.ebook.ui.theme.CobaltPrimary
import com.ccnpguide.ebook.ui.theme.DeepNavy
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked
import com.ccnpguide.ebook.ui.theme.NavyContainer
import com.ccnpguide.ebook.ui.theme.TealAccent

@Composable
fun LibraryScreen(
    uiState: CcnpUiState,
    onOpenPage: (Int) -> Unit,
    onStartQuiz: (String) -> Unit,
    onSelectBook: (BookId?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleChapterDone: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedChapterId by rememberSaveable { mutableStateOf<String?>("r_ch01") }

    val filteredChapters = remember(uiState.selectedLibraryBook, uiState.searchQuery) {
        CcnpCatalog.chapters.filter { ch ->
            val bookMatches = uiState.selectedLibraryBook == null || ch.bookId == uiState.selectedLibraryBook
            val query = uiState.searchQuery.trim()
            val textMatches = query.isEmpty() ||
                ch.title.contains(query, ignoreCase = true) ||
                ch.summary.contains(query, ignoreCase = true) ||
                ch.sections.any { it.title.contains(query, ignoreCase = true) }
            bookMatches && textMatches
        }
    }

    val totalChapters = CcnpCatalog.chapters.size
    val completedCount = uiState.completedChapterIds.size
    val completionFraction = if (totalChapters > 0) completedCount.toFloat() / totalChapters else 0f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Combo Card
            item(key = "hero_card") {
                HeroComboCard(
                    isFullUnlocked = uiState.isFullUnlocked,
                    displayPrice = uiState.billingState.displayPrice,
                    lastReadPage = uiState.lastReadPdfPage,
                    totalPages = uiState.totalPdfPages,
                    onContinueClick = { onOpenPage(uiState.lastReadPdfPage) },
                    onUnlockClick = onOpenPaywall
                )
            }

            // Dual Book Cover Cards
            item(key = "books_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BookShowcaseCard(
                        bookId = BookId.ROUTING,
                        chapterCount = 10,
                        pagesLabel = "129 pages",
                        accentColor = CobaltPrimary,
                        icon = Icons.Rounded.Route,
                        onClick = { onOpenPage(CcnpCatalog.BOOK_1_COVER_PAGE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_book_routing")
                    )
                    BookShowcaseCard(
                        bookId = BookId.SWITCHING,
                        chapterCount = 14,
                        pagesLabel = "118 pages",
                        accentColor = TealAccent,
                        icon = Icons.Rounded.Hub,
                        onClick = { onOpenPage(CcnpCatalog.BOOK_2_COVER_PAGE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_book_switching")
                    )
                }
            }

            // Study Mastery Progress Strip
            item(key = "progress_strip") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            shape = MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Exam Mastery Progress",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "$completedCount / $totalChapters chapters",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { completionFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EmeraldUnlocked,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Search & Filter Controls
            item(key = "search_and_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search OSPF, BGP, STP, EtherChannel…") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search chapters")
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chapter_search_input")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = uiState.selectedLibraryBook == null,
                            onClick = { onSelectBook(null) },
                            label = { Text("All (24)") },
                            modifier = Modifier.testTag("filter_all_books")
                        )
                        FilterChip(
                            selected = uiState.selectedLibraryBook == BookId.ROUTING,
                            onClick = { onSelectBook(BookId.ROUTING) },
                            label = { Text("Routing (10)") },
                            modifier = Modifier.testTag("filter_routing")
                        )
                        FilterChip(
                            selected = uiState.selectedLibraryBook == BookId.SWITCHING,
                            onClick = { onSelectBook(BookId.SWITCHING) },
                            label = { Text("Switching (14)") },
                            modifier = Modifier.testTag("filter_switching")
                        )
                    }
                }
            }

            // Chapter List
            items(filteredChapters, key = { it.id }) { chapter ->
                val isCompleted = chapter.id in uiState.completedChapterIds
                val isUnlocked = uiState.isFullUnlocked || chapter.isFreePreview
                val isExpanded = expandedChapterId == chapter.id

                ChapterCard(
                    chapter = chapter,
                    isUnlocked = isUnlocked,
                    isCompleted = isCompleted,
                    isExpanded = isExpanded,
                    bestQuizScoreLabel = uiState.quizScores[chapter.id]?.let {
                        "${it.bestScore}/${it.totalQuestions}"
                    },
                    onToggleExpand = {
                        expandedChapterId = if (isExpanded) null else chapter.id
                    },
                    onOpenChapter = {
                        if (isUnlocked) {
                            onOpenPage(chapter.startPdfPage)
                        } else {
                            onOpenPaywall()
                        }
                    },
                    onStartQuiz = {
                        if (isUnlocked) {
                            onStartQuiz(chapter.id)
                        } else {
                            onOpenPaywall()
                        }
                    },
                    onOpenSection = { page ->
                        if (isUnlocked) {
                            onOpenPage(page)
                        } else {
                            onOpenPaywall()
                        }
                    },
                    onToggleCompleted = { onToggleChapterDone(chapter.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HeroComboCard(
    isFullUnlocked: Boolean,
    displayPrice: String,
    lastReadPage: Int,
    totalPages: Int,
    onContinueClick: () -> Unit,
    onUnlockClick: () -> Unit
) {
    val currentChapter = remember(lastReadPage) {
        CcnpCatalog.chapterForPdfPage(lastReadPage)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(DeepNavy, NavyContainer, Color(0xFF193C68))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "100% OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                if (isFullUnlocked) {
                    Surface(
                        color = EmeraldUnlocked.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Full version unlocked",
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "PRO UNLOCKED",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = AmberBright.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "PREVIEW + $displayPrice FULL",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = "Master Your CCNP Routing & Switching",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = currentChapter?.let {
                    "Last read: ${it.bookId.title} · Ch ${it.number} (Page ${lastReadPage + 1}/$totalPages)"
                } ?: "2 Complete eBooks · 24 Chapters · $totalPages Pages",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onContinueClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = DeepNavy
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("continue_reading_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lastReadPage > 0) "Resume p.${lastReadPage + 1}" else "Start Reading",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isFullUnlocked) {
                    Button(
                        onClick = onUnlockClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberBright,
                            contentColor = DeepNavy
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_unlock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Unlock $displayPrice",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookShowcaseCard(
    bookId: BookId,
    chapterCount: Int,
    pagesLabel: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            shape = MaterialTheme.shapes.medium
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = bookId.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = bookId.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$chapterCount Chapters · $pagesLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: CcnpChapter,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isExpanded: Boolean,
    bestQuizScoreLabel: String?,
    onToggleExpand: () -> Unit,
    onOpenChapter: () -> Unit,
    onStartQuiz: () -> Unit,
    onOpenSection: (Int) -> Unit,
    onToggleCompleted: () -> Unit
) {
    val bookTint = if (chapter.bookId == BookId.ROUTING) CobaltPrimary else TealAccent

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isExpanded) {
                    bookTint.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
                shape = MaterialTheme.shapes.medium
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isUnlocked) bookTint.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isUnlocked) {
                        Text(
                            text = chapter.number.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.titleSmall,
                            color = bookTint,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked chapter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = chapter.bookId.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = bookTint
                        )
                        if (chapter.isFreePreview) {
                            Surface(
                                color = EmeraldUnlocked.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "FREE PREVIEW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldUnlocked,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        } else if (!isUnlocked) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "₹149 PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${chapter.pageCount} pages · PDF p.${chapter.startPdfPage + 1}–${chapter.endPdfPage + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("complete_chapter_${chapter.id}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = if (isCompleted) "Mark chapter incomplete" else "Mark chapter complete",
                        tint = if (isCompleted) EmeraldUnlocked else MaterialTheme.colorScheme.outline
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse chapter" else "Expand chapter",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Text(
                        text = chapter.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        chapter.sections.forEach { section ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenSection(section.pdfPageIndex) }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "p.${section.pdfPageIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Rounded.ChevronRight else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = bookTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenChapter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUnlocked) bookTint else CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_chapter_${chapter.id}")
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.AutoMirrored.Rounded.MenuBook else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUnlocked) {
                                    "Read Ch. ${chapter.number}"
                                } else {
                                    "Unlock · ₹149"
                                },
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (chapter.bookId == BookId.ROUTING) {
                            OutlinedButton(
                                onClick = onStartQuiz,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("chapter_quiz_${chapter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (bestQuizScoreLabel != null) {
                                        "Quiz ($bestQuizScoreLabel)"
                                    } else {
                                        "Review Quiz"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
