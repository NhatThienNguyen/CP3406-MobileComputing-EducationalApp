package com.example.myapplication.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
//Single source of truth for the user's display name and day streak.
interface UserStatsRepository {
    val username: StateFlow<String>
    val dayStreak: StateFlow<Int>
    fun updateUsername(newName: String)
}
object InMemoryUserStatsRepository : UserStatsRepository {

    private val _username = MutableStateFlow("Guest")
    override val username: StateFlow<String> = _username.asStateFlow()

    private val _dayStreak = MutableStateFlow(0)
    override val dayStreak: StateFlow<Int> = _dayStreak.asStateFlow()

    override fun updateUsername(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            _username.value = trimmed
        }
    }
}