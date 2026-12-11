package com.example.habitflow.data.repository

import com.example.habitflow.domain.model.HabitTask
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface defining data operations for HabitFlow.
 */
interface HabitRepository {
    fun getAllTasksFlow(): Flow<List<HabitTask>>
    fun getTaskByIdFlow(id: Long): Flow<HabitTask?>
    suspend fun getTaskById(id: Long): HabitTask?
    suspend fun insertTask(task: HabitTask): Long
    suspend fun updateTask(task: HabitTask)
    suspend fun deleteTask(task: HabitTask)
    suspend fun toggleCompletion(task: HabitTask, date: LocalDate = LocalDate.now())
}
