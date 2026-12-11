package com.example.habitflow.ui.screens.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.domain.model.HabitTask
import com.example.habitflow.domain.model.ItemType
import com.example.habitflow.domain.util.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing form input, validation, and database operations for creating or editing a task/habit.
 */
class AddEditViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var initialTask: HabitTask? = null

    fun loadTask(taskId: Long?) {
        if (taskId == null || taskId <= 0L) return

        _uiState.update { it.copy(isLoading = true, taskId = taskId) }

        viewModelScope.launch {
            val task = repository.getTaskById(taskId)
            if (task != null) {
                initialTask = task
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        title = task.title,
                        description = task.description,
                        type = task.type
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        val validation = FormValidator.validate(newTitle, uiState.value.description)
        _uiState.update {
            it.copy(
                title = newTitle,
                titleError = validation.titleError
            )
        }
    }

    fun onDescriptionChange(newDescription: String) {
        val validation = FormValidator.validate(uiState.value.title, newDescription)
        _uiState.update {
            it.copy(
                description = newDescription,
                descriptionError = validation.descriptionError
            )
        }
    }

    fun onTypeChange(newType: ItemType) {
        _uiState.update { it.copy(type = newType) }
    }

    fun saveTask() {
        val current = uiState.value
        val validation = FormValidator.validate(current.title, current.description)

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    titleError = validation.titleError,
                    descriptionError = validation.descriptionError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val existing = initialTask

            if (existing != null) {
                val updatedTask = existing.copy(
                    title = current.title.trim(),
                    description = current.description.trim(),
                    type = current.type
                )
                repository.updateTask(updatedTask)
            } else {
                val newTask = HabitTask(
                    title = current.title.trim(),
                    description = current.description.trim(),
                    type = current.type
                )
                repository.insertTask(newTask)
            }

            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }
}
