package com.example.codealphaproject1

data class LanguageWord(
    val id: Int,
    val language: String,
    val category: String,
    val word: String,
    val translation: String,
    val pronunciation: String,
    val lessonDay: Int
)

data class QuizResult(
    val score: Int,
    val total: Int
)
