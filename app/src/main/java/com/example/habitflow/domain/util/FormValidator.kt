package com.example.habitflow.domain.util

/**
 * Result of form validation.
 */
data class ValidationResult(
    val isValid: Boolean,
    val titleError: String? = null,
    val descriptionError: String? = null
)

/**
 * Validates Task/Habit input fields.
 */
object FormValidator {

    private const val MAX_TITLE_LENGTH = 50
    private const val MAX_DESCRIPTION_LENGTH = 200

    fun validate(title: String, description: String): ValidationResult {
        var titleError: String? = null
        var descriptionError: String? = null

        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()

        if (trimmedTitle.isEmpty()) {
            titleError = "Title cannot be empty"
        } else if (trimmedTitle.length > MAX_TITLE_LENGTH) {
            titleError = "Title must be $MAX_TITLE_LENGTH characters or less"
        }

        if (trimmedDesc.length > MAX_DESCRIPTION_LENGTH) {
            descriptionError = "Description must be $MAX_DESCRIPTION_LENGTH characters or less"
        }

        val isValid = titleError == null && descriptionError == null

        return ValidationResult(
            isValid = isValid,
            titleError = titleError,
            descriptionError = descriptionError
        )
    }
}
