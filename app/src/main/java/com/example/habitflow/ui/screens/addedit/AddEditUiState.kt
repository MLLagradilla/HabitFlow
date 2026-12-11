package com.example.habitflow.ui.screens.addedit

import com.example.habitflow.domain.model.ItemType

/**
 * UI state for the Add / Edit Task & Habit screen.
 */
data class AddEditUiState(
    val taskId: Long? = null,
    val title: String = "",
    val description: String = "",
    val type: ItemType = ItemType.TASK,
    val titleError: String? = null,
    val descriptionError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
) {
    val isEditMode: Boolean get() = taskId != null && taskId > 0L
    val isValid: Boolean get() = titleError == null && descriptionError == null && title.isNotBlank()
}
