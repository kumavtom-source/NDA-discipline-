package com.ndadiscipline.tracker

import com.ndadiscipline.tracker.domain.util.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    @Test
    fun newUserStartsAtZero() {
        val summary = StreakCalculator.calculate(
            submittedEpochDays = emptyList(),
            today = LocalDate.of(2026, 5, 10)
        )
        assertEquals(0, summary.currentStreak)
        assertEquals(0, summary.longestStreak)
        assertEquals(0, summary.totalInspections)
    }

    @Test
    fun resetsCurrentStreakAfterMissedDayWhileKeepingLongest() {
        val today = LocalDate.of(2026, 5, 10)
        val days = listOf(
            today.minusDays(6).toEpochDay(),
            today.minusDays(5).toEpochDay(),
            today.minusDays(4).toEpochDay(),
            today.minusDays(3).toEpochDay(),
            // Missed minusDays(2) and minusDays(1)
            today.toEpochDay()
        )

        val summary = StreakCalculator.calculate(
            submittedEpochDays = days,
            today = today
        )
        assertEquals(1, summary.currentStreak)
        assertEquals(4, summary.longestStreak)
        assertEquals(5, summary.totalInspections)
    }

    @Test
    fun ignoresFutureDatesAndDuplicates() {
        val today = LocalDate.of(2026, 5, 10)
        val days = listOf(
            today.minusDays(1).toEpochDay(),
            today.minusDays(1).toEpochDay(),
            today.toEpochDay(),
            today.plusDays(1).toEpochDay()
        )

        val summary = StreakCalculator.calculate(
            submittedEpochDays = days,
            today = today
        )
        assertEquals(2, summary.currentStreak)
        assertEquals(2, summary.longestStreak)
        assertEquals(2, summary.totalInspections)
    }
}
