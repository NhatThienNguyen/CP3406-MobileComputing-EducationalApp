package com.example.myapplication.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Difficulty
import com.example.myapplication.data.repository.InMemoryLearningRepository
import com.example.myapplication.data.repository.InMemorySettingsRepository
import com.example.myapplication.data.repository.InMemoryUserStatsRepository
import com.example.myapplication.data.repository.LearningRepository
import com.example.myapplication.data.repository.SettingsRepository
import com.example.myapplication.data.repository.UserStatsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val difficulty: Difficulty = Difficulty.EASY
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository = InMemorySettingsRepository,
    private val learningRepository: LearningRepository = InMemoryLearningRepository,
    private val statsRepository: UserStatsRepository = InMemoryUserStatsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        settingsRepository.difficulty
            .map { difficulty ->
                SettingsUiState(
                    difficulty = difficulty
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SettingsUiState()
            )

    fun onDifficultySelected(difficulty: Difficulty) {
        settingsRepository.setDifficulty(difficulty)
    }

    fun clearLearningData() {
        learningRepository.clearAllTopicsAndQuestions()
    }

    fun clearStreakData() {
        statsRepository.clearStreakData()
    }

    fun clearSelectedData(
        clearLearning: Boolean,
        clearStreaks: Boolean
    ) {
        if (clearLearning) {
            learningRepository.clearAllTopicsAndQuestions()
        }

        if (clearStreaks) {
            statsRepository.clearStreakData()
        }
    }
}