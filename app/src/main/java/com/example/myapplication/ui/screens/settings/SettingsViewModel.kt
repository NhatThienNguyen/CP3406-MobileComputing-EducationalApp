package com.example.myapplication.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Difficulty
import com.example.myapplication.data.repository.InMemorySettingsRepository
import com.example.myapplication.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val difficulty: Difficulty = Difficulty.EASY
)

class SettingsViewModel(
    private val repository: SettingsRepository = InMemorySettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        repository.difficulty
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
        repository.setDifficulty(difficulty)
    }
}