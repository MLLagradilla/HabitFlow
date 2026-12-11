package com.example.habitflow.ui.screens.home

import com.example.habitflow.domain.model.FilterStatus
import com.example.habitflow.domain.model.FilterType
import com.example.habitflow.domain.model.HabitTask

/**
 * UI State for the Home screen.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val items: List<HabitTask> = emptyList(),
    val searchQuery: String = "",
    val filterStatus: FilterStatus = FilterStatus.ALL,
    val filterType: FilterType = FilterType.ALL,
    val recentlyDeletedItem: HabitTask? = null
) {
    /**
     * Filters items based on search query, completion status, and item type.
     */
    val filteredItems: List<HabitTask>
        get() = items.filter { item ->
            // Search filter
            val matchesQuery = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.description.contains(searchQuery, ignoreCase = true)

            // Status filter
            val matchesStatus = when (filterStatus) {
                FilterStatus.ALL -> true
                FilterStatus.ACTIVE -> !item.streak.isCompletedToday && !item.isCompleted
                FilterStatus.COMPLETED -> item.streak.isCompletedToday || item.isCompleted
            }

            // Type filter
            val matchesType = when (filterType) {
                FilterType.ALL -> true
                FilterType.TASK -> item.isTask
                FilterType.HABIT -> item.isHabit
            }

            matchesQuery && matchesStatus && matchesType
        }
}
