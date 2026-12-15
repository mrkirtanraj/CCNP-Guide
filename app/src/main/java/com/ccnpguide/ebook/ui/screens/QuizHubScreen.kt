package com.ccnpguide.ebook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.data.local.QuizScoreEntity
import com.ccnpguide.ebook.model.BookId
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.CcnpChapter
import com.ccnpguide.ebook.model.CcnpQuizCatalog
import com.ccnpguide.ebook.ui.CcnpUiState
import com.ccnpguide.ebook.ui.theme.AmberBright
import com.ccnpguide.ebook.ui.theme.CobaltPrimary
import com.ccnpguide.ebook.ui.theme.DeepNavy
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked
import com.ccnpguide.ebook.ui.theme.NavyContainer

@Composable
fun QuizHubScreen(
    uiState: CcnpUiState,
    onStartQuiz: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val routingChapters = remember { CcnpCatalog.chaptersForBook(BookId.ROUTING) }
    val chaptersAttempted = routingChapters.count { it.id in uiState.quizScores }
    val totalRoutingQuestions = CcnpQuizCatalog.routingQuestions.size
    val totalBestCorrect = routingChapters.sumOf { ch ->
        uiState.quizScores[ch.id]?.bestScore ?: 0
    }
    val masteryFraction = if (totalRoutingQuestions > 0) {
        totalBestCorrect.toFloat() / totalRoutingQuestions
    } else {
        0f
    }

    val mockScore = uiState.quizScores[CcnpQuizCatalog.MOCK_EXAM_CHAPTER_ID]

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "quiz_hero") {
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Quiz,
                                        contentDescription = null,
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "ROUTING EXAM PREP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = "$totalBestCorrect / $totalRoutingQuestions mastered",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF93C5FD)
                            )
                        }

                        Text(
                            text = "Chapter Review Quizzes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Test your CCNP Routing readiness offline across PPP, CEF, EIGRP, OSPF, BGP, IPv6, GRE, DMVPN, and AAA ($chaptersAttempted/10 chapters attempted).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )

                        LinearProgressIndicator(
                            progress = { masteryFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF34D399),
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (uiState.isFullUnlocked) {
                                        onStartQuiz(CcnpQuizCatalog.MOCK_EXAM_CHAPTER_ID)
                                    } else {
                                        onOpenPaywall()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.isFullUnlocked) Color.White else AmberBright,
                                    contentColor = DeepNavy
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("start_routing_mock_exam_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isFullUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.isFullUnlocked) {
                                        if (mockScore != null) {
                                            "Mock Exam (Best ${mockScore.bestScore}/10)"
                                        } else {
                                            "10-Q Routing Mock Exam"
                                        }
                                    } else {
                                        "Unlock All Quizzes · ${uiState.billingState.displayPrice}"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (!uiState.isFullUnlocked) {
                                OutlinedButton(
                                    onClick = { onStartQuiz("r_ch01") },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("free_sample_quiz_button")
                                ) {
                                    Text("Free Ch. 1", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            items(routingChapters, key = { it.id }) { chapter ->
                val questionsCount = remember(chapter.id) {
                    CcnpQuizCatalog.questionsForChapter(chapter.id).size
                }
                val isUnlocked = uiState.isFullUnlocked || CcnpQuizCatalog.isQuizFreePreview(chapter.id)
                val score = uiState.quizScores[chapter.id]

                ChapterQuizCard(
                    chapter = chapter,
                    questionsCount = questionsCount,
                    isUnlocked = isUnlocked,
                    score = score,
                    onClick = {
                        if (isUnlocked) onStartQuiz(chapter.id) else onOpenPaywall()
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ChapterQuizCard(
    chapter: CcnpChapter,
    questionsCount: Int,
    isUnlocked: Boolean,
    score: QuizScoreEntity?,
    onClick: () -> Unit
) {
    val bestPercent = if (score != null && score.totalQuestions > 0) {
        (score.bestScore * 100) / score.totalQuestions
    } else null

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = MaterialTheme.shapes.medium
            )
            .testTag("quiz_card_${chapter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isUnlocked) CobaltPrimary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Text(
                        text = chapter.number.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleSmall,
                        color = CobaltPrimary,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked quiz",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$questionsCount QUESTIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary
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

                if (score != null && bestPercent != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = EmeraldUnlocked,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Best: ${score.bestScore}/${score.totalQuestions} ($bestPercent%) · ${score.attempts} ${if (score.attempts == 1) "attempt" else "attempts"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldUnlocked
                        )
                    }
                } else {
                    Text(
                        text = "Not attempted yet · Tap to test knowledge",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = if (isUnlocked) CobaltPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = when {
                        !isUnlocked -> Icons.Rounded.LockOpen
                        score != null -> Icons.Rounded.Replay
                        else -> Icons.Rounded.PlayArrow
                    },
                    contentDescription = if (isUnlocked) "Start chapter quiz" else "Unlock quiz",
                    tint = if (isUnlocked) CobaltPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
