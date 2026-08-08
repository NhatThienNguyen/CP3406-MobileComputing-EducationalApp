package com.example.myapplication.data.remote.dto

data class CategoryListResponse(
    val trivia_categories: List<CategoryDto>
)

data class CategoryDto(
    val id: Int,
    val name: String
)