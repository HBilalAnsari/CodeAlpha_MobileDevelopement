package com.example.codealphaproject1

data class FitnessEntry(
    val id: Int = 0,
    val date: String,
    val activityType: String,
    val durationMinutes: Int,
    val calories: Int,
    val steps: Int
)

data class DailySummary(
    val totalSteps: Int,
    val totalCalories: Int,
    val totalMinutes: Int
)
