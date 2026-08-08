package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.CategoryListResponse
import com.example.myapplication.data.remote.dto.QuestionListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** https://opentdb.com/api_config.php free, no API key required. */
interface TriviaApiService {

    @GET("api_category.php")
    suspend fun getCategories(): CategoryListResponse

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") category: Int? = null,
        @Query("type") type: String = "multiple"
    ): QuestionListResponse
}