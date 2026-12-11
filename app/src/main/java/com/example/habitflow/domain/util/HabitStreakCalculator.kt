package com.example.habitflow.domain.util

import com.example.habitflow.domain.model.HabitStreak
import com.example.habitflow.domain.model.HabitTask
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.max

/**
 * Progress data point for a single day used in weekly analytics and chart rendering.
 */
data class DailyProgress(
    val date: LocalDate,
    val dayLabel: String,
    val completedCount: Int,
    val totalItems: Int
) {
    val completionRate: Float
        get() = if (totalItems == 0) 0f else completedCount.toFloat() / totalItems.toFloat()
}

/**
 * Utility responsible for calculating habit streaks and daily completion analytics.
 */
object HabitStreakCalculator {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    /**
     * Calculates the current streak, longest streak, and completion status for today.
     *
     * Rules:
     * - If completed today, current streak includes today and consecutive preceding days.
     * - If not completed today, but completed yesterday, current streak is preserved (user still has today to complete it).
     * - If missed yesterday and today, current streak resets to 0.
     * - Longest streak is the maximum consecutive days completed in history.
     */
    fun calculateStreak(
        completedDates: List<String>,
        todayDate: LocalDate = LocalDate.now()
    ): HabitStreak {
        if (completedDates.isEmpty()) {
            return HabitStreak(currentStreak = 0, longestStreak = 0, isCompletedToday = false)
        }

        val dateSet = completedDates.mapNotNull { dateStr ->
            try {
                LocalDate.parse(dateStr, dateFormatter)
            } catch (e: DateTimeParseException) {
                null
            }
        }.toSet()

        if (dateSet.isEmpty()) {
            return HabitStreak(currentStreak = 0, longestStreak = 0, isCompletedToday = false)
        }

        val isCompletedToday = dateSet.contains(todayDate)

        // Determine starting date for current streak calculation
        var currentStreak = 0
        var checkDate = if (isCompletedToday) todayDate else todayDate.minusDays(1)

        while (dateSet.contains(checkDate)) {
            currentStreak++
            checkDate = checkDate.minusDays(1)
        }

        // Calculate longest streak historically
        val sortedDates = dateSet.sorted()
        var longestStreak = 0
        var tempStreak = 0
        var previousDate: LocalDate? = null

        for (date in sortedDates) {
            if (previousDate != null && date == previousDate.plusDays(1)) {
                tempStreak++
            } else {
                tempStreak = 1
            }
            longestStreak = max(longestStreak, tempStreak)
            previousDate = date
        }

        return HabitStreak(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            isCompletedToday = isCompletedToday
        )
    }

    /**
     * Generates a 7-day progress list for the last 7 days ending at [endDate].
     */
    fun calculateWeeklyProgress(
        items: List<HabitTask>,
        endDate: LocalDate = LocalDate.now()
    ): List<DailyProgress> {
        val last7Days = (6 downTo 0).map { endDate.minusDays(it.toLong()) }

        return last7Days.map { date ->
            val dayLabel = date.dayOfWeek.name.take(3) // e.g. "MON", "TUE"
            val totalForDay = items.size
            val completedForDay = items.count { item ->
                item.isCompletedOn(date)
            }
            DailyProgress(
                date = date,
                dayLabel = dayLabel,
                completedCount = completedForDay,
                totalItems = totalForDay
            )
        }
    }
}
