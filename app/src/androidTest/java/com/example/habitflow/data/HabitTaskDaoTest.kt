package com.example.habitflow.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.habitflow.data.dao.HabitTaskDao
import com.example.habitflow.data.database.HabitDatabase
import com.example.habitflow.data.entity.HabitTaskEntity
import com.example.habitflow.domain.model.ItemType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Android JUnit4 test testing Room Database [HabitTaskDao] CRUD operations.
 */
@RunWith(AndroidJUnit4::class)
class HabitTaskDaoTest {

    private lateinit var database: HabitDatabase
    private lateinit var dao: HabitTaskDao

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HabitDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.habitTaskDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetTaskById() = runBlocking {
        val task = HabitTaskEntity(
            id = 1L,
            title = "Morning Run",
            description = "5km jog in the park",
            type = ItemType.HABIT,
            completedDates = listOf("2026-03-27")
        )

        dao.insertTask(task)

        val retrieved = dao.getTaskById(1L)
        assertNotNull(retrieved)
        assertEquals("Morning Run", retrieved?.title)
        assertEquals(ItemType.HABIT, retrieved?.type)
        assertEquals(listOf("2026-03-27"), retrieved?.completedDates)
    }

    @Test
    fun getAllTasksFlow_returnsInsertedTasksOrderedByDate() = runBlocking {
        val task1 = HabitTaskEntity(id = 1L, title = "Task 1", createdAt = 1000L)
        val task2 = HabitTaskEntity(id = 2L, title = "Task 2", createdAt = 2000L)

        dao.insertTask(task1)
        dao.insertTask(task2)

        val tasks = dao.getAllTasksFlow().first()

        assertEquals(2, tasks.size)
        // Ordered by createdAt DESC -> task2 first
        assertEquals(2L, tasks[0].id)
        assertEquals(1L, tasks[1].id)
    }

    @Test
    fun updateTask_modifiesTaskDetails() = runBlocking {
        val task = HabitTaskEntity(id = 1L, title = "Old Title", isCompleted = false)
        dao.insertTask(task)

        val updatedTask = task.copy(title = "New Title", isCompleted = true)
        dao.updateTask(updatedTask)

        val retrieved = dao.getTaskById(1L)
        assertNotNull(retrieved)
        assertEquals("New Title", retrieved?.title)
        assertTrue(retrieved!!.isCompleted)
    }

    @Test
    fun deleteTask_removesTaskFromDatabase() = runBlocking {
        val task = HabitTaskEntity(id = 1L, title = "To be deleted")
        dao.insertTask(task)

        dao.deleteTask(task)

        val retrieved = dao.getTaskById(1L)
        assertNull(retrieved)
    }
}
