package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalAppStrings
import com.example.model.AcademicSubject
import com.example.model.QuizUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    quizState: QuizUiState,
    onSelectAnswer: (Int) -> Unit,
    onAdvance: () -> Unit,
    onRetryQuiz: (AcademicSubject, String) -> Unit,
    onDismiss: () -> Unit,
    onReviewWithAi: (AcademicSubject, String) -> Unit,
    onResearchInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current
    val isDark = isSystemInDarkTheme()

    val titleText = when (quizState) {
        is QuizUiState.Active -> "${quizState.subject.name} • ${strings.quizAction}"
        is QuizUiState.Completed -> strings.resultTitle
        is QuizUiState.Error -> "${quizState.subject.name} • ${strings.quizAction}"
        else -> strings.quizAction
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(titleText) },
                navigationIcon = {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("quiz_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when (quizState) {
                QuizUiState.Idle -> Unit
                QuizUiState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = strings.generatingExam,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                is QuizUiState.Error -> {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.quizAction,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = quizState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onDismiss) {
                                    Text(strings.back)
                                }
                                Button(onClick = { onRetryQuiz(quizState.subject, quizState.topic) }) {
                                    Text(strings.retry)
                                }
                            }
                        }
                    }
                }
                is QuizUiState.Active -> {
                    val total = quizState.questions.size
                    val safeIndex = quizState.currentIndex.coerceIn(0, (total - 1).coerceAtLeast(0))
                    val question = quizState.questions.getOrNull(safeIndex) ?: return@Box
                    val selectedIdx = quizState.selectedAnswers[safeIndex]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = quizState.topic,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${strings.questionLabel} ${safeIndex + 1} ${strings.ofLabel} $total",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (safeIndex + 1).toFloat() / total.coerceAtLeast(1).toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )

                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(18.dp)
                            )
                        }

                        question.options.forEachIndexed { idx, option ->
                            val isSelected = selectedIdx == idx
                            val isCorrectOption = idx == question.correctIndex
                            val answered = selectedIdx != null

                            val correctBg = if (isDark) Color(0xFF143824) else Color(0xFFD8F3DC)
                            val correctBorder = if (isDark) Color(0xFF7BE8A6) else Color(0xFF1B7A43)
                            val correctText = if (isDark) Color(0xFFB7F4CD) else Color(0xFF0E3F22)
                            val wrongBg = if (isDark) Color(0xFF4A1816) else Color(0xFFFFDAD6)
                            val wrongText = if (isDark) Color(0xFFFFDAD6) else Color(0xFF5A1111)

                            val containerColor = when {
                                !answered -> MaterialTheme.colorScheme.surface
                                isCorrectOption -> correctBg
                                isSelected -> wrongBg
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val borderColor = when {
                                !answered -> MaterialTheme.colorScheme.outline
                                isCorrectOption -> correctBorder
                                isSelected -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                            val textColor = when {
                                answered && isCorrectOption -> correctText
                                answered && isSelected -> wrongText
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = containerColor,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable(enabled = !answered) { onSelectAnswer(idx) }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "${'A' + idx}.",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor
                                    )
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = textColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && isCorrectOption) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = strings.correctLabel,
                                            tint = if (isDark) Color(0xFF7BE8A6) else Color(0xFF1B7A43)
                                        )
                                    } else if (answered && isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = strings.wrongLabel,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = quizState.showExplanation) {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.aiFeedbackTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (selectedIdx != null) {
                            Button(
                                onClick = onAdvance,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    if (safeIndex == total - 1) strings.resultTitle else strings.nextLabel
                                )
                            }
                        }
                    }
                }
                is QuizUiState.Completed -> {
                    val correctCount = quizState.questions.indices.count { i ->
                        quizState.selectedAnswers[i] == quizState.questions[i].correctIndex
                    }
                    val total = quizState.questions.size

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Text(
                            text = "$correctCount / $total (${strings.correctLabel})",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${quizState.subject.name}: ${quizState.topic}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                onReviewWithAi(
                                    quizState.subject,
                                    "I just scored $correctCount/$total on a quiz about ${quizState.topic}. Give me a quick summary of key takeaways to master next."
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.explainMistakesAi)
                        }

                        OutlinedButton(
                            onClick = { onResearchInBrowser("${quizState.subject.name} ${quizState.topic}") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.TravelExplore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.researchInBrowser)
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.back)
                        }
                    }
                }
            }
        }
    }
}
