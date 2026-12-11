package com.example.habitflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.habitflow.data.entity.HabitTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object providing reactive queries and mutation operations for [HabitTaskEntity].
 */
@Dao
interface HabitTaskDao {

    @Query("SELECT * FROM habit_tasks ORDER BY createdAt DESC")
    fun getAllTasksFlow(): Flow<List<HabitTaskEntity>>

    @Query("SELECT * FROM habit_tasks WHERE id = :id")
    fun getTaskByIdFlow(id: Long): Flow<HabitTaskEntity?>

    @Query("SELECT * FROM habit_tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): HabitTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: HabitTaskEntity): Long

    @Update
    suspend fun updateTask(task: HabitTaskEntity): Int

    @Delete
    suspend fun deleteTask(task: HabitTaskEntity): Int

    @Query("DELETE FROM habit_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long): Int

    @Query("DELETE FROM habit_tasks")
    suspend fun deleteAll(): Int
}
