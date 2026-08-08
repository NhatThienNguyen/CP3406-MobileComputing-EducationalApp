package com.example.myapplication.ui.screens.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.TriviaQuestion
import com.example.myapplication.data.repository.OpenTdbTriviaRepository
import com.example.myapplication.data.repository.TriviaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChallengeQuizUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val questions: List<TriviaQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val secondsRemaining: Int = ChallengeQuizViewModel.SECONDS_PER_QUESTION,
    val selectedAnswer: String? = null,
    val isAnswerLocked: Boolean = false,
    val correctCount: Int = 0,
    val isQuizComplete: Boolean = false
) {
    val currentQuestion: TriviaQuestion? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
}

/**
 * Drives one Challenge-mode run: fetches [QUESTION_COUNT] questions (from
 * one category, or fully random if [categoryId] is null), then steps
 * through them one at a time with a [SECONDS_PER_QUESTION]-second timer
 * each.
 */
class ChallengeQuizViewModel(
    private val categoryId: Int?,
    private val repository: TriviaRepository = OpenTdbTriviaRepository()
) : ViewModel() {

    companion object {
        const val QUESTION_COUNT = 10
        const val SECONDS_PER_QUESTION = 60
    }

    private val _uiState = MutableStateFlow(ChallengeQuizUiState())
    val uiState: StateFlow<ChallengeQuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val questions = repository.getQuestions(QUESTION_COUNT, categoryId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        questions = questions,
                        currentIndex = 0,
                        secondsRemaining = SECONDS_PER_QUESTION
                    )
                }
                startTimer()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load questions — check your connection and try again."
                    )
                }
            }
        }
    }

    fun onAnswerSelected(answer: String) {
        if (_uiState.value.isAnswerLocked) return
        lockInAnswer(answer)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsRemaining > 0) {
                delay(1000)
                _uiState.update { it.copy(secondsRemaining = it.secondsRemaining - 1) }
            }
            // Timer ran out with no answer selected — counts as wrong.
            lockInAnswer(selected = null)
        }
    }

    private fun lockInAnswer(selected: String?) {
        if (_uiState.value.isAnswerLocked) return
        timerJob?.cancel()

        val question = _uiState.value.currentQuestion ?: return
        val isCorrect = selected != null && selected == question.correctAnswer

        _uiState.update {
            it.copy(
                selectedAnswer = selected,
                isAnswerLocked = true,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount
            )
        }

        viewModelScope.launch {
            delay(1200) // brief pause so the right/wrong highlight is visible
            advanceToNextQuestion()
        }
    }

    private fun advanceToNextQuestion() {
        val nextIndex = _uiState.value.currentIndex + 1
        if (nextIndex >= _uiState.value.totalQuestions) {
            _uiState.update { it.copy(isQuizComplete = true) }
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    secondsRemaining = SECONDS_PER_QUESTION,
                    selectedAnswer = null,
                    isAnswerLocked = false
                )
            }
            startTimer()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}