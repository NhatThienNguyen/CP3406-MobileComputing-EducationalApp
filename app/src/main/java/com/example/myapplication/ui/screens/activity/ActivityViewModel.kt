package com.example.myapplication.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.TriviaCategory
import com.example.myapplication.data.repository.OpenTdbTriviaRepository
import com.example.myapplication.data.repository.TriviaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityUiState(
    val isTopicPickerVisible: Boolean = false,
    val isLoadingTopics: Boolean = false,
    val topicOptions: List<TriviaCategory> = emptyList(),
    val errorMessage: String? = null
)

/**
 * Backs the Activity screen's Challenge-mode topic picker: fetches the
 * category list from Open Trivia DB and narrows it to 5 random options
 */
class ActivityViewModel(
    private val repository: TriviaRepository = OpenTdbTriviaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    fun onChallengeClicked() {
        _uiState.update { it.copy(isTopicPickerVisible = true) }
        if (_uiState.value.topicOptions.isEmpty()) {
            loadTopics()
        }
    }

    fun onDismissTopicPicker() {
        _uiState.update { it.copy(isTopicPickerVisible = false) }
    }

    private fun loadTopics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTopics = true, errorMessage = null) }
            try {
                val fiveRandomTopics = repository.getCategories().shuffled().take(5)
                _uiState.update {
                    it.copy(isLoadingTopics = false, topicOptions = fiveRandomTopics)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingTopics = false,
                        errorMessage = "Couldn't load topics — check your connection and try again."
                    )
                }
            }
        }
    }
}