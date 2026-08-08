package com.example.myapplication.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
interface UserStatsRepository {
    val username: StateFlow<String>
    val dayStreak: StateFlow<Int>
    val challengeHighScore: StateFlow<Int>
    val challengeLongestStreak: StateFlow<Int>
    val learningQuestionsAnswered: StateFlow<Int>
    val learningLongestStreak: StateFlow<Int>

    fun updateUsername(newName: String)

    fun recordChallengeResult(score: Int, longestStreakThisRun: Int)

    fun recordLearningAnswer(isCorrect: Boolean)
    fun clearStreakData()
}

object InMemoryUserStatsRepository : UserStatsRepository {

    private val _username = MutableStateFlow("Guest")
    override val username: StateFlow<String> = _username.asStateFlow()

    private val _dayStreak = MutableStateFlow(0)
    override val dayStreak: StateFlow<Int> = _dayStreak.asStateFlow()

    private val _challengeHighScore = MutableStateFlow(0)
    override val challengeHighScore: StateFlow<Int> = _challengeHighScore.asStateFlow()

    private val _challengeLongestStreak = MutableStateFlow(0)
    override val challengeLongestStreak: StateFlow<Int> = _challengeLongestStreak.asStateFlow()

    private val _learningQuestionsAnswered = MutableStateFlow(0)
    override val learningQuestionsAnswered: StateFlow<Int> = _learningQuestionsAnswered.asStateFlow()

    private val _learningLongestStreak = MutableStateFlow(0)
    override val learningLongestStreak: StateFlow<Int> = _learningLongestStreak.asStateFlow()

    private var currentLearningStreak = 0

    override fun updateUsername(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            _username.value = trimmed
        }
    }

    override fun recordChallengeResult(score: Int, longestStreakThisRun: Int) {
        if (score > _challengeHighScore.value) {
            _challengeHighScore.value = score
        }
        if (longestStreakThisRun > _challengeLongestStreak.value) {
            _challengeLongestStreak.value = longestStreakThisRun
        }
    }

    override fun recordLearningAnswer(isCorrect: Boolean) {
        _learningQuestionsAnswered.value += 1
        currentLearningStreak = if (isCorrect) currentLearningStreak + 1 else 0
        if (currentLearningStreak > _learningLongestStreak.value) {
            _learningLongestStreak.value = currentLearningStreak
        }
    }

    override fun clearStreakData() {
        _dayStreak.value = 0
        _challengeHighScore.value = 0
        _challengeLongestStreak.value = 0
        _learningQuestionsAnswered.value = 0
        _learningLongestStreak.value = 0
        currentLearningStreak = 0
    }
}