package com.example.myapplication.data.repository

import com.example.myapplication.data.model.LearningQuestion
import com.example.myapplication.data.model.LearningTopic
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
interface LearningRepository {
    val topics: StateFlow<List<LearningTopic>>
    val questions: StateFlow<List<LearningQuestion>>

    fun addTopic(name: String): LearningTopic
    fun addQuestion(topicId: String, question: String, answer: String, explanation: String)
    fun clearAllTopicsAndQuestions()
}
object InMemoryLearningRepository : LearningRepository {

    private val _topics = MutableStateFlow<List<LearningTopic>>(emptyList())
    override val topics: StateFlow<List<LearningTopic>> = _topics.asStateFlow()

    private val _questions = MutableStateFlow<List<LearningQuestion>>(emptyList())
    override val questions: StateFlow<List<LearningQuestion>> = _questions.asStateFlow()

    override fun addTopic(name: String): LearningTopic {
        val topic = LearningTopic(id = UUID.randomUUID().toString(), name = name)
        _topics.update { it + topic }
        return topic
    }

    override fun addQuestion(topicId: String, question: String, answer: String, explanation: String) {
        val newQuestion = LearningQuestion(
            id = UUID.randomUUID().toString(),
            topicId = topicId,
            question = question,
            answer = answer,
            explanation = explanation
        )
        _questions.update { it + newQuestion }
    }

    override fun clearAllTopicsAndQuestions() {
        _topics.value = emptyList()
        _questions.value = emptyList()
    }
}