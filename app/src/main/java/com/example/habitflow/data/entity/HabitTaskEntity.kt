package com.example.habitflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.habitflow.domain.model.ItemType

/**
 * Room Entity representing a Task or Habit in the SQLite database.
 */
@Entity(tableName = "habit_tasks")
data class HabitTaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val type: ItemType = ItemType.TASK,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val completedDates: List<String> = emptyList()
)
