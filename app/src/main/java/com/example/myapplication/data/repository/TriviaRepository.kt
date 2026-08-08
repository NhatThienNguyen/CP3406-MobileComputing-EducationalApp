package com.example.myapplication.data.repository

import androidx.core.text.HtmlCompat
import com.example.myapplication.data.model.TriviaCategory
import com.example.myapplication.data.model.TriviaQuestion
import com.example.myapplication.data.remote.NetworkModule
import com.example.myapplication.data.remote.TriviaApiService

interface TriviaRepository {
    suspend fun getCategories(): List<TriviaCategory>
    suspend fun getQuestions(amount: Int, categoryId: Int?): List<TriviaQuestion>
}

/**
 * Open Trivia DB-backed implementation. Handles the two quirks of that API:
 * question/answer text comes HTML-entity-encoded (e.g. "&quot;"), and answer
 * order needs shuffling since correct_answer always arrives separately from
 * incorrect_answers.
 */
class OpenTdbTriviaRepository(
    private val api: TriviaApiService = NetworkModule.triviaApiService
) : TriviaRepository {

    override suspend fun getCategories(): List<TriviaCategory> {
        return api.getCategories().trivia_categories.map { dto ->
            TriviaCategory(id = dto.id, name = dto.name.decodeHtml())
        }
    }

    override suspend fun getQuestions(amount: Int, categoryId: Int?): List<TriviaQuestion> {
        val response = api.getQuestions(amount = amount, category = categoryId)
        return response.results.map { dto ->
            val correct = dto.correct_answer.decodeHtml()
            val incorrect = dto.incorrect_answers.map { it.decodeHtml() }
            TriviaQuestion(
                question = dto.question.decodeHtml(),
                answers = (incorrect + correct).shuffled(),
                correctAnswer = correct
            )
        }
    }
}

private fun String.decodeHtml(): String =
    HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()