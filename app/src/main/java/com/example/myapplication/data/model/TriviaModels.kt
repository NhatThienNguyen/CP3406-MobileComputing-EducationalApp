package com.example.myapplication.data.model

data class TriviaCategory(
    val id: Int,
    val name: String
)

data class TriviaQuestion(
    val question: String,
    val answers: List<String>,
    val correctAnswer: String
)