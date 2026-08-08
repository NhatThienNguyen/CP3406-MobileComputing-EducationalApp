package com.example.myapplication.data.model
// Challenge-mode difficulty. Controls both how many questions a run has and how long the per-question timer runs for.
enum class Difficulty(
    val label: String,
    val questionCount: Int,
    val secondsPerQuestion: Int
) {
    EASY(label = "Easy", questionCount = 10, secondsPerQuestion = 60),
    MEDIUM(label = "Medium", questionCount = 15, secondsPerQuestion = 30),
    HARD(label = "Hard", questionCount = 20, secondsPerQuestion = 15)
}