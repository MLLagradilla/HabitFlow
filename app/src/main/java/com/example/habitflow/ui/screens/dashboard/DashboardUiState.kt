package com.example.habitflow.ui.screens.dashboard

import com.example.habitflow.domain.util.DailyProgress

/**
 * UI State for the Dashboard & Analytics screen.
 */
data class DashboardUiState(
    val isLoading: Boolean = true,
    val totalItems: Int = 0,
    val totalTasks: Int = 0,
    val totalHabits: Int = 0,
    val completedTodayCount: Int = 0,
    val overallCompletionRate: Float = 0f,
    val bestActiveStreak: Int = 0,
    val weeklyProgress: List<DailyProgress> = emptyList()
)
