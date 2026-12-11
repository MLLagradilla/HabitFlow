package com.example.habitflow.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.domain.model.FilterStatus
import com.example.habitflow.domain.model.FilterType
import com.example.habitflow.domain.model.HabitTask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing UI state and user actions on the Home screen.
 */
class HomeViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            repository.getAllTasksFlow().collect { items ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        items = items
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterStatusChange(status: FilterStatus) {
        _uiState.update { it.copy(filterStatus = status) }
    }

    fun onFilterTypeChange(type: FilterType) {
        _uiState.update { it.copy(filterType = type) }
    }

    fun toggleCompletion(item: HabitTask) {
        viewModelScope.launch {
            repository.toggleCompletion(item)
        }
    }

    fun deleteItem(item: HabitTask) {
        viewModelScope.launch {
            _uiState.update { it.copy(recentlyDeletedItem = item) }
            repository.deleteTask(item)
        }
    }

    fun undoDelete() {
        val deletedItem = uiState.value.recentlyDeletedItem ?: return
        viewModelScope.launch {
            repository.insertTask(deletedItem)
            _uiState.update { it.copy(recentlyDeletedItem = null) }
        }
    }

    fun clearRecentlyDeleted() {
        _uiState.update { it.copy(recentlyDeletedItem = null) }
    }
}
