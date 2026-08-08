package com.example.myapplication.ui.screens.learning

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.model.LearningQuestion
import com.example.myapplication.data.repository.InMemoryLearningRepository
import com.example.myapplication.data.repository.InMemoryUserStatsRepository
import com.example.myapplication.data.repository.LearningRepository
import com.example.myapplication.data.repository.UserStatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LearningPracticeUiState(
    val questions: List<LearningQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val isComplete: Boolean = false
) {
    val currentQuestion: LearningQuestion? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
}

/**
 * Learning mode is untimed and unscored: the user reveals the answer and
 * explanation, then self-grades whether they got it right (there's no
 * multiple choice to auto-grade against for user-written questions). That
 * grade still feeds the same streak/questions-answered stats Challenge mode
 * uses, via [statsRepository].
 */
class LearningPracticeViewModel(
    topicId: String,
    repository: LearningRepository = InMemoryLearningRepository,
    private val statsRepository: UserStatsRepository = InMemoryUserStatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LearningPracticeUiState(
            questions = repository.questions.value.filter { it.topicId == topicId }.shuffled()
        )
    )
    val uiState: StateFlow<LearningPracticeUiState> = _uiState.asStateFlow()

    fun onRevealAnswer() {
        _uiState.update { it.copy(isAnswerRevealed = true) }
    }

    fun onSelfGrade(isCorrect: Boolean) {
        statsRepository.recordLearningAnswer(isCorrect)

        val current = _uiState.value
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.totalQuestions) {
            _uiState.update { it.copy(isComplete = true) }
        } else {
            _uiState.update { it.copy(currentIndex = nextIndex, isAnswerRevealed = false) }
        }
    }
}