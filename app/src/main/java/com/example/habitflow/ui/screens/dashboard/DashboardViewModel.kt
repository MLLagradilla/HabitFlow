package com.example.habitflow.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.domain.util.HabitStreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for generating dashboard metrics, completion rates, and weekly progress charts.
 */
class DashboardViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            repository.getAllTasksFlow().collect { items ->
                val totalItems = items.size
                val totalTasks = items.count { it.isTask }
                val totalHabits = items.count { it.isHabit }
                val completedToday = items.count { it.isCompletedOn() }

                val completionRate = if (totalItems == 0) 0f else (completedToday.toFloat() / totalItems.toFloat()) * 100f
                val bestStreak = items.filter { it.isHabit }.maxOfOrNull { it.streak.currentStreak } ?: 0

                val weeklyProgress = HabitStreakCalculator.calculateWeeklyProgress(items)

                _uiState.update {
                    DashboardUiState(
                        isLoading = false,
                        totalItems = totalItems,
                        totalTasks = totalTasks,
                        totalHabits = totalHabits,
                        completedTodayCount = completedToday,
                        overallCompletionRate = completionRate,
                        bestActiveStreak = bestStreak,
                        weeklyProgress = weeklyProgress
                    )
                }
            }
        }
    }
}
