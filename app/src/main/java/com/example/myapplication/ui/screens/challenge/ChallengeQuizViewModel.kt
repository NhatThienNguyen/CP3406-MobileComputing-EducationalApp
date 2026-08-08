package com.example.myapplication.ui.screens.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.TriviaQuestion
import com.example.myapplication.data.repository.InMemoryUserStatsRepository
import com.example.myapplication.data.repository.OpenTdbTriviaRepository
import com.example.myapplication.data.repository.TriviaRepository
import com.example.myapplication.data.repository.UserStatsRepository
import kotlin.math.roundToInt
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
    val totalScore: Int = 0,
    val currentStreak: Int = 0,
    val longestStreakThisRun: Int = 0,
    val isQuizComplete: Boolean = false,
    val isNewHighScore: Boolean = false
) {
    val currentQuestion: TriviaQuestion? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
}

/**
 * Drives one Challenge-mode run: fetches [QUESTION_COUNT] questions (from
 * one category, or fully random if [categoryId] is null), then steps
 * through them one at a time with a [SECONDS_PER_QUESTION]-second timer
 * each.
 * Scoring: each correct answer earns [BASE_POINTS_PER_CORRECT] points plus
 * a speed bonus of up to [MAX_SPEED_BONUS] points, scaled by how much of
 * the question's timer was left when answered — answering instantly earns
 * nearly the full bonus, answering with one second left earns almost none.
 * A wrong answer or a timeout earns 0 points and resets the streak.
 * On completion, the run's score and longest streak are reported to
 * [statsRepository]
 */
class ChallengeQuizViewModel(
    private val categoryId: Int?,
    private val repository: TriviaRepository = OpenTdbTriviaRepository(),
    private val statsRepository: UserStatsRepository = InMemoryUserStatsRepository
) : ViewModel() {

    companion object {
        const val QUESTION_COUNT = 10
        const val SECONDS_PER_QUESTION = 60
        const val BASE_POINTS_PER_CORRECT = 100
        const val MAX_SPEED_BONUS = 50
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
                        errorMessage = "Couldn't load questions, check your connection and try again."
                    )
                }
            }
        }
    }

    fun onAnswerSelected(answer: String) {
        if (_uiState.value.isAnswerLocked) return
        lockInAnswer(answer)
    }

    //Resets the whole run (fresh score/streak/questions) and starts over
    fun onPlayAgain() {
        timerJob?.cancel()
        _uiState.value = ChallengeQuizUiState()
        loadQuestions()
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

        val current = _uiState.value
        val question = current.currentQuestion ?: return
        val isCorrect = selected != null && selected == question.correctAnswer
        val pointsEarned = if (isCorrect) {
            val speedBonus = (current.secondsRemaining.toFloat() / SECONDS_PER_QUESTION * MAX_SPEED_BONUS).roundToInt()
            BASE_POINTS_PER_CORRECT + speedBonus
        } else {
            0
        }

        _uiState.update {
            val newStreak = if (isCorrect) it.currentStreak + 1 else 0
            it.copy(
                selectedAnswer = selected,
                isAnswerLocked = true,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                totalScore = it.totalScore + pointsEarned,
                currentStreak = newStreak,
                longestStreakThisRun = maxOf(it.longestStreakThisRun, newStreak)
            )
        }

        viewModelScope.launch {
            delay(1200) // brief pause so the right/wrong highlight is visible
            advanceToNextQuestion()
        }
    }

    private fun advanceToNextQuestion() {
        val current = _uiState.value
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.totalQuestions) {
            val isNewHighScore = current.totalScore > statsRepository.challengeHighScore.value
            statsRepository.recordChallengeResult(current.totalScore, current.longestStreakThisRun)
            _uiState.update { it.copy(isQuizComplete = true, isNewHighScore = isNewHighScore) }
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