package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsRepository {
    val difficulty: StateFlow<Difficulty>
    fun setDifficulty(difficulty: Difficulty)
}

object InMemorySettingsRepository : SettingsRepository {

    private val _difficulty = MutableStateFlow(Difficulty.EASY)
    override val difficulty: StateFlow<Difficulty> = _difficulty.asStateFlow()

    override fun setDifficulty(difficulty: Difficulty) {
        _difficulty.value = difficulty
    }
}