package com.example.habitflow.domain.model

/**
 * Value object holding calculated streak statistics for a Habit.
 */
data class HabitStreak(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val isCompletedToday: Boolean = false
)
