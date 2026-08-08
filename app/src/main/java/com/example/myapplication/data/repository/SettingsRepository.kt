package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User-adjustable preferences: sound on/off and Challenge-mode difficulty.
 * ChallengeQuizViewModel reads [difficulty] once per run to size the quiz
 * (question count + per-question timer).
 */
interface SettingsRepository {
    val isSoundEnabled: StateFlow<Boolean>
    val difficulty: StateFlow<Difficulty>

    fun setSoundEnabled(enabled: Boolean)
    fun setDifficulty(difficulty: Difficulty)
}

object InMemorySettingsRepository : SettingsRepository {

    private val _isSoundEnabled = MutableStateFlow(true)
    override val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _difficulty = MutableStateFlow(Difficulty.EASY)
    override val difficulty: StateFlow<Difficulty> = _difficulty.asStateFlow()

    override fun setSoundEnabled(enabled: Boolean) {
        _isSoundEnabled.value = enabled
    }

    override fun setDifficulty(difficulty: Difficulty) {
        _difficulty.value = difficulty
    }
}