package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.model.Difficulty
import com.example.myapplication.ui.screens.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var clearLearning by remember { mutableStateOf(false) }
    var clearStreaks by remember { mutableStateOf(false) }
    var showClearConfirmation by remember { mutableStateOf(false) }

    val hasSelection = clearLearning || clearStreaks

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DifficultySection(
                selectedDifficulty = uiState.difficulty,
                onDifficultySelected = viewModel::onDifficultySelected
            )

            ClearDataSection(
                clearLearning = clearLearning,
                clearStreaks = clearStreaks,
                onClearLearningChanged = { clearLearning = it },
                onClearStreaksChanged = { clearStreaks = it },
                onClearClick = {
                    showClearConfirmation = true
                },
                enabled = hasSelection
            )
        }
    }

    if (showClearConfirmation) {
        ClearDataConfirmationDialog(
            clearLearning = clearLearning,
            clearStreaks = clearStreaks,
            onConfirm = {
                viewModel.clearSelectedData(
                    clearLearning = clearLearning,
                    clearStreaks = clearStreaks
                )

                clearLearning = false
                clearStreaks = false
                showClearConfirmation = false
            },
            onDismiss = {
                showClearConfirmation = false
            }
        )
    }
}

@Composable
private fun DifficultySection(
    selectedDifficulty: Difficulty,
    onDifficultySelected: (Difficulty) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Challenge mode difficulty",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Applies the next time you start a Challenge quiz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            Difficulty.entries.forEach { difficulty ->
                DifficultyRow(
                    difficulty = difficulty,
                    isSelected = difficulty == selectedDifficulty,
                    onClick = {
                        onDifficultySelected(difficulty)
                    }
                )
            }
        }
    }
}

@Composable
private fun DifficultyRow(
    difficulty: Difficulty,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )

        Spacer(Modifier.width(8.dp))

        Column {
            Text(
                text = difficulty.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
            )

            Text(
                text = "${difficulty.questionCount} questions · ${difficulty.secondsPerQuestion}s each",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ClearDataSection(
    clearLearning: Boolean,
    clearStreaks: Boolean,
    onClearLearningChanged: (Boolean) -> Unit,
    onClearStreaksChanged: (Boolean) -> Unit,
    onClearClick: () -> Unit,
    enabled: Boolean
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Clear data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Choose which data you want to remove.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            ClearDataRow(
                label = "Learning topics & questions",
                description = "Deletes all topics and questions you created.",
                checked = clearLearning,
                onCheckedChange = onClearLearningChanged
            )

            ClearDataRow(
                label = "Streak & statistics",
                description = "Resets your streaks, Challenge scores, and Learning statistics.",
                checked = clearStreaks,
                onCheckedChange = onClearStreaksChanged
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onClearClick,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear selected data")
            }
        }
    }
}

@Composable
private fun ClearDataRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        Spacer(Modifier.width(8.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ClearDataConfirmationDialog(
    clearLearning: Boolean,
    clearStreaks: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val selectedItems = buildList {
        if (clearLearning) {
            add("Learning topics and questions")
        }

        if (clearStreaks) {
            add("streaks and statistics")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Clear selected data?")
        },
        text = {
            Column {
                Text("The following will be permanently cleared:")
                Spacer(Modifier.height(8.dp))

                selectedItems.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Clear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}