package com.example.habitflow.domain.model

import com.example.habitflow.domain.util.HabitStreakCalculator
import java.time.LocalDate

/**
 * Core Domain Model for HabitFlow.
 * Represents either a one-time Task or a daily Habit.
 */
data class HabitTask(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val type: ItemType = ItemType.TASK,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val completedDates: List<String> = emptyList()
) {
    val isTask: Boolean get() = type == ItemType.TASK
    val isHabit: Boolean get() = type == ItemType.HABIT

    fun isCompletedOn(date: LocalDate = LocalDate.now()): Boolean {
        return if (isTask) {
            isCompleted
        } else {
            completedDates.contains(date.toString())
        }
    }

    val streak: HabitStreak
        get() = HabitStreakCalculator.calculateStreak(completedDates)
}
