package com.example.myapplication.data.model

data class LearningTopic(
    val id: String,
    val name: String
)

data class LearningQuestion(
    val id: String,
    val topicId: String,
    val question: String,
    val answer: String,
    val explanation: String
)