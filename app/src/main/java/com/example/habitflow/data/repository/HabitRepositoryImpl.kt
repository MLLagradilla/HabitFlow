package com.example.habitflow.data.repository

import com.example.habitflow.data.dao.HabitTaskDao
import com.example.habitflow.data.entity.HabitTaskEntity
import com.example.habitflow.domain.model.HabitTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Concrete implementation of [HabitRepository] interacting with Room DAO.
 * Handles entity-domain mapping and completion toggling logic.
 */
class HabitRepositoryImpl(
    private val dao: HabitTaskDao
) : HabitRepository {

    override fun getAllTasksFlow(): Flow<List<HabitTask>> {
        return dao.getAllTasksFlow().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getTaskByIdFlow(id: Long): Flow<HabitTask?> {
        return dao.getTaskByIdFlow(id).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun getTaskById(id: Long): HabitTask? {
        return dao.getTaskById(id)?.toDomainModel()
    }

    override suspend fun insertTask(task: HabitTask): Long {
        return dao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(task: HabitTask) {
        dao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(task: HabitTask) {
        dao.deleteTask(task.toEntity())
    }

    override suspend fun toggleCompletion(task: HabitTask, date: LocalDate) {
        if (task.isTask) {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            updateTask(updatedTask)
        } else {
            val dateStr = date.toString()
            val currentDates = task.completedDates.toMutableList()
            if (currentDates.contains(dateStr)) {
                currentDates.remove(dateStr)
            } else {
                currentDates.add(dateStr)
            }
            val updatedTask = task.copy(completedDates = currentDates)
            updateTask(updatedTask)
        }
    }

    private fun HabitTaskEntity.toDomainModel(): HabitTask {
        return HabitTask(
            id = id,
            title = title,
            description = description,
            type = type,
            createdAt = createdAt,
            isCompleted = isCompleted,
            completedDates = completedDates
        )
    }

    private fun HabitTask.toEntity(): HabitTaskEntity {
        return HabitTaskEntity(
            id = id,
            title = title,
            description = description,
            type = type,
            createdAt = createdAt,
            isCompleted = isCompleted,
            completedDates = completedDates
        )
    }
}
