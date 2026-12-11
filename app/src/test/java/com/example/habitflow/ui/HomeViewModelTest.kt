package com.example.habitflow.ui

import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.domain.model.FilterStatus
import com.example.habitflow.domain.model.FilterType
import com.example.habitflow.domain.model.HabitTask
import com.example.habitflow.domain.model.ItemType
import com.example.habitflow.ui.screens.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeHabitRepository
    private lateinit var viewModel: HomeViewModel

    private val sampleItems = listOf(
        HabitTask(id = 1, title = "Buy groceries", description = "Milk, Eggs, Bread", type = ItemType.TASK, isCompleted = false),
        HabitTask(id = 2, title = "Daily Workout", description = "30 mins cardio", type = ItemType.HABIT, completedDates = listOf(LocalDate.now().toString())),
        HabitTask(id = 3, title = "Read Book", description = "Chapter 4", type = ItemType.HABIT, completedDates = emptyList())
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeHabitRepository(sampleItems)
        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadItems_populatesUiStateWithItems() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(3, state.items.size)
        assertEquals(3, state.filteredItems.size)
    }

    @Test
    fun searchQuery_filtersItemsByTitleOrDescription() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("groceries")
        val state = viewModel.uiState.value

        assertEquals(1, state.filteredItems.size)
        assertEquals("Buy groceries", state.filteredItems.first().title)
    }

    @Test
    fun filterType_filtersByTaskOrHabit() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onFilterTypeChange(FilterType.HABIT)
        val state = viewModel.uiState.value

        assertEquals(2, state.filteredItems.size)
        assertTrue(state.filteredItems.all { it.isHabit })
    }

    @Test
    fun filterStatus_filtersByCompletedOrActive() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onFilterStatusChange(FilterStatus.COMPLETED)
        val state = viewModel.uiState.value

        assertEquals(1, state.filteredItems.size)
        assertEquals("Daily Workout", state.filteredItems.first().title)
    }

    @Test
    fun deleteItemAndUndo_restoresDeletedItem() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val itemToDelete = sampleItems.first()

        viewModel.deleteItem(itemToDelete)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.recentlyDeletedItem)
        assertEquals(2, viewModel.uiState.value.items.size)

        viewModel.undoDelete()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.recentlyDeletedItem)
        assertEquals(3, viewModel.uiState.value.items.size)
    }

    private class FakeHabitRepository(initialList: List<HabitTask>) : HabitRepository {
        private val itemsFlow = MutableStateFlow(initialList)

        override fun getAllTasksFlow(): Flow<List<HabitTask>> = itemsFlow

        override fun getTaskByIdFlow(id: Long): Flow<HabitTask?> {
            return MutableStateFlow(itemsFlow.value.find { it.id == id })
        }

        override suspend fun getTaskById(id: Long): HabitTask? {
            return itemsFlow.value.find { it.id == id }
        }

        override suspend fun insertTask(task: HabitTask): Long {
            val current = itemsFlow.value.toMutableList()
            current.add(task)
            itemsFlow.value = current
            return task.id
        }

        override suspend fun updateTask(task: HabitTask) {
            val current = itemsFlow.value.toMutableList()
            val index = current.indexOfFirst { it.id == task.id }
            if (index != -1) {
                current[index] = task
                itemsFlow.value = current
            }
        }

        override suspend fun deleteTask(task: HabitTask) {
            val current = itemsFlow.value.toMutableList()
            current.removeAll { it.id == task.id }
            itemsFlow.value = current
        }

        override suspend fun toggleCompletion(task: HabitTask, date: LocalDate) {
            val updated = if (task.isTask) {
                task.copy(isCompleted = !task.isCompleted)
            } else {
                val dateStr = date.toString()
                val dates = task.completedDates.toMutableList()
                if (dates.contains(dateStr)) dates.remove(dateStr) else dates.add(dateStr)
                task.copy(completedDates = dates)
            }
            updateTask(updated)
        }
    }
}
