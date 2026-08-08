package com.example.myapplication.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
// display: username, day streak, and Challenge-mode's high score + longest correct-answer streak.
interface UserStatsRepository {
    val username: StateFlow<String>
    val dayStreak: StateFlow<Int>
    val challengeHighScore: StateFlow<Int>
    val challengeLongestStreak: StateFlow<Int>

    fun updateUsername(newName: String)

    //Called once a Challenge run finishes; only raises the stored bests.
    fun recordChallengeResult(score: Int, longestStreakThisRun: Int)
}


 //Temporary in-memory implementation —state resets when the process dies.
object InMemoryUserStatsRepository : UserStatsRepository {

    private val _username = MutableStateFlow("Guest")
    override val username: StateFlow<String> = _username.asStateFlow()

    private val _dayStreak = MutableStateFlow(0)
    override val dayStreak: StateFlow<Int> = _dayStreak.asStateFlow()

    private val _challengeHighScore = MutableStateFlow(0)
    override val challengeHighScore: StateFlow<Int> = _challengeHighScore.asStateFlow()

    private val _challengeLongestStreak = MutableStateFlow(0)
    override val challengeLongestStreak: StateFlow<Int> = _challengeLongestStreak.asStateFlow()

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
}