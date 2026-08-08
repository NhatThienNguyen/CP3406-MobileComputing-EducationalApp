package com.example.myapplication.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.InMemoryUserStatsRepository
import com.example.myapplication.data.repository.UserStatsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatisticsUiState(
    val learningQuestionsAnswered: Int = 0,
    val learningLongestStreak: Int = 0,
    val challengeHighScore: Int = 0,
    val challengeLongestStreak: Int = 0
)

/**
 * Backs the Statistics screen. Just reads and combines the four stat
 * StateFlows already maintained on [UserStatsRepository] Landing (day
 * streak) and the Challenge quiz (high score/streak) write to the same
 * repository, so this screen updates automatically as those happen.
 */
class StatisticsViewModel(
    repository: UserStatsRepository = InMemoryUserStatsRepository
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState> = combine(
        repository.learningQuestionsAnswered,
        repository.learningLongestStreak,
        repository.challengeHighScore,
        repository.challengeLongestStreak
    ) { learningAnswered, learningStreak, highScore, challengeStreak ->
        StatisticsUiState(
            learningQuestionsAnswered = learningAnswered,
            learningLongestStreak = learningStreak,
            challengeHighScore = highScore,
            challengeLongestStreak = challengeStreak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatisticsUiState()
    )
}