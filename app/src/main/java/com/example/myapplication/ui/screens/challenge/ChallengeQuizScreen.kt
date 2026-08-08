package com.example.myapplication.ui.screens.challenge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.model.TriviaQuestion

private val CorrectGreen = Color(0xFF2E7D32)

/**
 * Challenge-mode quiz flow: loading -> one question at a time (with a
 * per-question countdown) -> a temporary "quiz complete" summary.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeQuizScreen(
    categoryId: Int?,
    categoryName: String,
    onFinish: () -> Unit,
    viewModel: ChallengeQuizViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ChallengeQuizViewModel(categoryId = categoryId) }
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(categoryName) },
                navigationIcon = {
                    IconButton(onClick = onFinish) {
                        Icon(Icons.Filled.Close, contentDescription = "Exit quiz")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            when {
                uiState.isLoading -> LoadingContent()
                uiState.errorMessage != null -> ErrorContent(uiState.errorMessage!!)
                uiState.isQuizComplete -> QuizCompleteContent(
                    correctCount = uiState.correctCount,
                    totalQuestions = uiState.totalQuestions,
                    onFinish = onFinish
                )
                else -> uiState.currentQuestion?.let { question ->
                    QuestionContent(
                        questionNumber = uiState.currentIndex + 1,
                        totalQuestions = uiState.totalQuestions,
                        secondsRemaining = uiState.secondsRemaining,
                        question = question,
                        selectedAnswer = uiState.selectedAnswer,
                        isAnswerLocked = uiState.isAnswerLocked,
                        onAnswerSelected = viewModel::onAnswerSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun QuizCompleteContent(
    correctCount: Int,
    totalQuestions: Int,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz complete!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "You got $correctCount / $totalQuestions correct",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "(Full scoring + results screen coming in the next step)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onFinish) { Text("Back to Activity") }
    }
}

@Composable
private fun QuestionContent(
    questionNumber: Int,
    totalQuestions: Int,
    secondsRemaining: Int,
    question: TriviaQuestion,
    selectedAnswer: String?,
    isAnswerLocked: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question $questionNumber/$totalQuestions",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = formatTime(secondsRemaining),
                style = MaterialTheme.typography.labelLarge,
                color = if (secondsRemaining <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }

        LinearProgressIndicator(
            progress = { secondsRemaining / ChallengeQuizViewModel.SECONDS_PER_QUESTION.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = question.question,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(4.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            question.answers.forEach { answer ->
                AnswerButton(
                    text = answer,
                    isSelected = answer == selectedAnswer,
                    isCorrectAnswer = answer == question.correctAnswer,
                    isAnswerLocked = isAnswerLocked,
                    onClick = { onAnswerSelected(answer) }
                )
            }
        }

        if (isAnswerLocked && selectedAnswer == null) {
            Text(
                text = "Time's up!",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AnswerButton(
    text: String,
    isSelected: Boolean,
    isCorrectAnswer: Boolean,
    isAnswerLocked: Boolean,
    onClick: () -> Unit
) {
    // Game mode only reveals right/wrong on the answer the user picked
    // it never shows which option was correct if they got it wrong.
    val containerColor = when {
        !isSelected -> MaterialTheme.colorScheme.surfaceVariant
        isCorrectAnswer -> CorrectGreen
        else -> MaterialTheme.colorScheme.error
    }
    val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Button(
        onClick = onClick,
        enabled = !isAnswerLocked,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor
        )
    ) {
        Text(text = text, modifier = Modifier.padding(vertical = 4.dp))
    }
}

private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%d:%02d".format(minutes, remainingSeconds)
}