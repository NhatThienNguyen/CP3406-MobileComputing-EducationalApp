package com.example.myapplication.ui.screens.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.LearningTopic
import com.example.myapplication.data.repository.InMemoryLearningRepository
import com.example.myapplication.data.repository.LearningRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LearningTopicsViewModel(
    private val repository: LearningRepository = InMemoryLearningRepository
) : ViewModel() {

    val topics: StateFlow<List<LearningTopic>> = repository.topics.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun onCreateTopic(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            repository.addTopic(trimmed)
        }
    }
}