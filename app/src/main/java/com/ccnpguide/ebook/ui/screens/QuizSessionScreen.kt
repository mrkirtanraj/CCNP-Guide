package com.ccnpguide.ebook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.model.CcnpQuizCatalog
import com.ccnpguide.ebook.model.QuizQuestion
import com.ccnpguide.ebook.ui.CcnpUiState
import com.ccnpguide.ebook.ui.theme.AmberPro
import com.ccnpguide.ebook.ui.theme.CobaltPrimary
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSessionScreen(
    chapterId: String,
    uiState: CcnpUiState,
    onBack: () -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    onOpenPaywall: () -> Unit,
    onQuizCompleted: (String, Int, Int) -> Unit
) {
    val questions = remember(chapterId) { CcnpQuizCatalog.questionsForChapter(chapterId) }
    val chapterTitle = remember(chapterId) {
        if (chapterId == CcnpQuizCatalog.MOCK_EXAM_CHAPTER_ID) {
            "CCNP Routing Mock Exam"
        } else {
            CcnpCatalog.chapters.firstOrNull { it.id == chapterId }
                ?.let { "Ch ${it.number}: ${it.title}" }
                ?: "Routing Chapter Review"
        }
    }

    val isAccessible = uiState.isFullUnlocked || CcnpQuizCatalog.isQuizFreePreview(chapterId)

    var currentIndex by remember(chapterId) { mutableIntStateOf(0) }
    var selectedOption by remember(chapterId) { mutableStateOf<Int?>(null) }
    var isAnswerChecked by remember(chapterId) { mutableStateOf(false) }
    var isFinished by remember(chapterId) { mutableStateOf(false) }
    val selectedAnswersMap = remember(chapterId) { mutableStateMapOf<Int, Int>() }
    var recordedAttempt by remember(chapterId) { mutableStateOf(false) }

    val totalQuestions = questions.size.coerceAtLeast(1)
    val correctCount = questions.indices.count { idx ->
        selectedAnswersMap[idx] == questions[idx].correctOptionIndex
    }

    LaunchedEffect(isFinished) {
        if (isFinished && !recordedAttempt && questions.isNotEmpty() && isAccessible) {
            recordedAttempt = true
            onQuizCompleted(chapterId, correctCount, questions.size)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit quiz"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = chapterTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isAccessible && !isFinished && questions.isNotEmpty()) {
                            Text(
                                text = "Question ${currentIndex + 1} of $totalQuestions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isAccessible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Quiz locked",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = chapterTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Unlock the full CCNP 2-eBook Combo for ${uiState.billingState.displayPrice} to access all 10 Routing chapter quizzes and the Mock Exam offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onOpenPaywall,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_locked_unlock_button")
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Unlock Full Combo · ${uiState.billingState.displayPrice}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            return@Scaffold
        }

        if (questions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No questions available for this chapter.")
            }
            return@Scaffold
        }

        if (isFinished) {
            QuizResultsView(
                chapterTitle = chapterTitle,
                questions = questions,
                selectedAnswers = selectedAnswersMap,
                correctCount = correctCount,
                onReviewPdfPage = onOpenPdfPage,
                onRetry = {
                    selectedAnswersMap.clear()
                    currentIndex = 0
                    selectedOption = null
                    isAnswerChecked = false
                    recordedAttempt = false
                    isFinished = false
                },
                onDone = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            val currentQuestion = questions[currentIndex]
            val progressFraction = (currentIndex + 1).toFloat() / totalQuestions

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = CobaltPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    shape = MaterialTheme.shapes.medium
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "QUESTION ${currentIndex + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CobaltPrimary
                                )
                                Text(
                                    text = currentQuestion.question,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            currentQuestion.options.forEachIndexed { idx, optionText ->
                                val letter = ('A' + idx).toString()
                                val isSelected = selectedOption == idx
                                val isCorrectOption = idx == currentQuestion.correctOptionIndex

                                val containerColor = when {
                                    isAnswerChecked && isCorrectOption -> EmeraldUnlocked.copy(alpha = 0.14f)
                                    isAnswerChecked && isSelected && !isCorrectOption ->
                                        MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                }

                                val borderColor = when {
                                    isAnswerChecked && isCorrectOption -> EmeraldUnlocked
                                    isAnswerChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                    isSelected -> CobaltPrimary
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                }

                                Surface(
                                    color = containerColor,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = !isAnswerChecked) {
                                            selectedOption = idx
                                        }
                                        .testTag("quiz_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isAnswerChecked && isCorrectOption -> EmeraldUnlocked
                                                        isAnswerChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                                        isSelected -> CobaltPrimary
                                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected || (isAnswerChecked && isCorrectOption)) {
                                                    Color.White
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }

                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (isAnswerChecked && isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Correct option",
                                                tint = EmeraldUnlocked
                                            )
                                        } else if (isAnswerChecked && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = "Incorrect selection",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isAnswerChecked) {
                            val isUserCorrect = selectedOption == currentQuestion.correctOptionIndex
                            Surface(
                                color = if (isUserCorrect) {
                                    EmeraldUnlocked.copy(alpha = 0.10f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isUserCorrect) EmeraldUnlocked.copy(alpha = 0.5f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (isUserCorrect) "Correct · Exam Rationale" else "Review · Exam Rationale",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isUserCorrect) EmeraldUnlocked else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = currentQuestion.explanation,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenPdfPage(currentQuestion.pdfPageIndex) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("quiz_review_page_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Review in eBook (p.${currentQuestion.pdfPageIndex + 1})")
                                    }
                                }
                            }
                        }
                    }

                    // Bottom primary action bar
                    if (!isAnswerChecked) {
                        Button(
                            onClick = {
                                val chosen = selectedOption ?: return@Button
                                selectedAnswersMap[currentIndex] = chosen
                                isAnswerChecked = true
                            },
                            enabled = selectedOption != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_check_button")
                        ) {
                            Text("Check Answer", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (currentIndex < questions.lastIndex) {
                                    currentIndex++
                                    selectedOption = null
                                    isAnswerChecked = false
                                } else {
                                    isFinished = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldUnlocked,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text(
                                text = if (currentIndex < questions.lastIndex) "Next Question" else "Finish & See Results",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResultsView(
    chapterTitle: String,
    questions: List<QuizQuestion>,
    selectedAnswers: Map<Int, Int>,
    correctCount: Int,
    onReviewPdfPage: (Int) -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = questions.size.coerceAtLeast(1)
    val percent = (correctCount * 100) / total
    val passed = percent >= 75

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "score_summary") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (passed) EmeraldUnlocked.copy(alpha = 0.5f) else AmberPro.copy(alpha = 0.5f),
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    if (passed) EmeraldUnlocked.copy(alpha = 0.14f)
                                    else AmberPro.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (passed) EmeraldUnlocked else AmberPro,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "$correctCount / $total Correct ($percent%)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (passed) EmeraldUnlocked else AmberPro
                        )
                        Text(
                            text = if (passed) {
                                "Exam Ready! Strong grasp of $chapterTitle."
                            } else {
                                "Review the missed concepts in the eBook below and try again."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRetry,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quiz_retry_button")
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry")
                            }
                            Button(
                                onClick = onDone,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quiz_done_button")
                            ) {
                                Text("All Quizzes", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            itemsIndexed(questions, key = { _, q -> q.id }) { idx, question ->
                val userChoice = selectedAnswers[idx]
                val isCorrect = userChoice == question.correctOptionIndex
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (isCorrect) "Correct" else "Incorrect",
                                tint = if (isCorrect) EmeraldUnlocked else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Q${idx + 1}: ${if (isCorrect) "Correct" else "Needs Review"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) EmeraldUnlocked else MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Answer: ${question.options[question.correctOptionIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldUnlocked
                        )
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { onReviewPdfPage(question.pdfPageIndex) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Page ${question.pdfPageIndex + 1}")
                        }
                    }
                }
            }
        }
    }
}
