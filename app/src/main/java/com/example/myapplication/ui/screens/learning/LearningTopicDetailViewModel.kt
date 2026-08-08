package com.example.myapplication.ui.screens.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.LearningQuestion
import com.example.myapplication.data.repository.InMemoryLearningRepository
import com.example.myapplication.data.repository.LearningRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LearningTopicDetailUiState(
    val topicName: String = "",
    val questions: List<LearningQuestion> = emptyList()
)

class LearningTopicDetailViewModel(
    private val topicId: String,
    private val repository: LearningRepository = InMemoryLearningRepository
) : ViewModel() {

    val uiState: StateFlow<LearningTopicDetailUiState> = combine(
        repository.topics,
        repository.questions
    ) { topics, questions ->
        LearningTopicDetailUiState(
            topicName = topics.find { it.id == topicId }?.name ?: "Topic",
            questions = questions.filter { it.topicId == topicId }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearningTopicDetailUiState()
    )

    fun onAddQuestion(question: String, answer: String, explanation: String) {
        if (question.isNotBlank() && answer.isNotBlank()) {
            repository.addQuestion(topicId, question.trim(), answer.trim(), explanation.trim())
        }
    }
}