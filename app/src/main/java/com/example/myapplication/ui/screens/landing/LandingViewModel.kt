package com.example.myapplication.ui.screens.landing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.InMemoryUserStatsRepository
import com.example.myapplication.data.repository.UserStatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LandingUiState(
    val username: String = "",
    val dayStreak: Int = 0,
    val isEditingUsername: Boolean = false,
    val usernameDraft: String = ""
)

class LandingViewModel(
    private val repository: UserStatsRepository = InMemoryUserStatsRepository
) : ViewModel() {

    private val isEditingUsername = MutableStateFlow(false)
    private val usernameDraft = MutableStateFlow("")

    val uiState: StateFlow<LandingUiState> = combine(
        repository.username,
        repository.dayStreak,
        isEditingUsername,
        usernameDraft
    ) { username, streak, isEditing, draft ->
        LandingUiState(
            username = username,
            dayStreak = streak,
            isEditingUsername = isEditing,
            usernameDraft = draft
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LandingUiState()
    )

    fun onStartEditingUsername() {
        usernameDraft.value = repository.username.value
        isEditingUsername.value = true
    }

    fun onUsernameDraftChange(newValue: String) {
        usernameDraft.value = newValue
    }

    fun onConfirmUsername() {
        repository.updateUsername(usernameDraft.value)
        isEditingUsername.value = false
    }

    fun onCancelEditingUsername() {
        isEditingUsername.value = false
    }
}