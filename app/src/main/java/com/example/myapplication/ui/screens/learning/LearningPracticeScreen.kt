package com.example.myapplication.ui.screens.learning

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
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.model.LearningQuestion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPracticeScreen(
    topicId: String,
    onFinish: () -> Unit,
    viewModel: LearningPracticeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { LearningPracticeViewModel(topicId = topicId) }
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Practice") },
                navigationIcon = {
                    IconButton(onClick = onFinish) {
                        Icon(Icons.Filled.Close, contentDescription = "Exit practice")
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
                uiState.isComplete -> CompleteContent(
                    totalQuestions = uiState.totalQuestions,
                    onFinish = onFinish
                )
                uiState.currentQuestion == null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No questions to practice yet.")
                }
                else -> uiState.currentQuestion?.let { question ->
                    PracticeContent(
                        questionNumber = uiState.currentIndex + 1,
                        totalQuestions = uiState.totalQuestions,
                        question = question,
                        isAnswerRevealed = uiState.isAnswerRevealed,
                        onReveal = viewModel::onRevealAnswer,
                        onSelfGrade = viewModel::onSelfGrade
                    )
                }
            }
        }
    }
}

@Composable
private fun CompleteContent(totalQuestions: Int, onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nice work!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "You practiced $totalQuestions question${if (totalQuestions == 1) "" else "s"}.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onFinish) { Text("Done") }
    }
}

@Composable
private fun PracticeContent(
    questionNumber: Int,
    totalQuestions: Int,
    question: LearningQuestion,
    isAnswerRevealed: Boolean,
    onReveal: () -> Unit,
    onSelfGrade: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Question $questionNumber/$totalQuestions",
            style = MaterialTheme.typography.labelLarge
        )
        Text(question.question, style = MaterialTheme.typography.headlineSmall)

        if (isAnswerRevealed) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Answer",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(question.answer, style = MaterialTheme.typography.bodyLarge)

                    if (question.explanation.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Explanation",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text("Did you get it right?", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { onSelfGrade(true) }, modifier = Modifier.weight(1f)) {
                    Text("I got it right")
                }
                OutlinedButton(onClick = { onSelfGrade(false) }, modifier = Modifier.weight(1f)) {
                    Text("I got it wrong")
                }
            }
        } else {
            Button(onClick = onReveal, modifier = Modifier.fillMaxWidth()) {
                Text("Show answer")
            }
        }
    }
}