package com.example.habitflow.domain

import com.example.habitflow.domain.model.HabitTask
import com.example.habitflow.domain.model.ItemType
import com.example.habitflow.domain.util.HabitStreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Unit tests verifying streak calculations, streak resets on missed days, and weekly analytics.
 */
class HabitStreakCalculatorTest {

    private val today = LocalDate.of(2026, 3, 27)

    @Test
    fun calculateStreak_emptyList_returnsZeroStreak() {
        val result = HabitStreakCalculator.calculateStreak(emptyList(), today)

        assertEquals(0, result.currentStreak)
        assertEquals(0, result.longestStreak)
        assertFalse(result.isCompletedToday)
    }

    @Test
    fun calculateStreak_completedTodayOnly_returnsStreakOne() {
        val dates = listOf("2026-03-27")
        val result = HabitStreakCalculator.calculateStreak(dates, today)

        assertEquals(1, result.currentStreak)
        assertEquals(1, result.longestStreak)
        assertTrue(result.isCompletedToday)
    }

    @Test
    fun calculateStreak_completedTodayAndYesterday_returnsStreakTwo() {
        val dates = listOf("2026-03-26", "2026-03-27")
        val result = HabitStreakCalculator.calculateStreak(dates, today)

        assertEquals(2, result.currentStreak)
        assertEquals(2, result.longestStreak)
        assertTrue(result.isCompletedToday)
    }

    @Test
    fun calculateStreak_completedYesterdayNotToday_preservesStreak() {
        // User completed yesterday (3/26), but hasn't completed today (3/27) yet.
        val dates = listOf("2026-03-25", "2026-03-26")
        val result = HabitStreakCalculator.calculateStreak(dates, today)

        assertEquals(2, result.currentStreak)
        assertEquals(2, result.longestStreak)
        assertFalse(result.isCompletedToday)
    }

    @Test
    fun calculateStreak_missedTwoDays_resetsCurrentStreakToZero() {
        // User completed on 3/20, 3/21, 3/22, 3/23, 3/24, but missed 3/25 and 3/26
        val dates = listOf(
            "2026-03-20", "2026-03-21", "2026-03-22", "2026-03-23", "2026-03-24"
        )
        val result = HabitStreakCalculator.calculateStreak(dates, today)

        assertEquals(0, result.currentStreak)
        assertEquals(5, result.longestStreak)
        assertFalse(result.isCompletedToday)
    }

    @Test
    fun calculateWeeklyProgress_returnsSevenDaysData() {
        val items = listOf(
            HabitTask(id = 1, title = "Task 1", type = ItemType.TASK, isCompleted = true),
            HabitTask(
                id = 2,
                title = "Habit 1",
                type = ItemType.HABIT,
                completedDates = listOf("2026-03-27", "2026-03-26")
            )
        )

        val progress = HabitStreakCalculator.calculateWeeklyProgress(items, today)

        assertEquals(7, progress.size)
        // Today is last element
        val todayProgress = progress.last()
        assertEquals(today, todayProgress.date)
        assertEquals(2, todayProgress.completedCount)
        assertEquals(2, todayProgress.totalItems)
        assertEquals(1.0f, todayProgress.completionRate, 0.001f)
    }
}
