package com.ndadiscipline.tracker.domain.util

import com.ndadiscipline.tracker.domain.model.StreakSummary
import java.time.LocalDate

object StreakCalculator {

    /**
     * Calculates current consecutive calendar-day streak and all-time longest streak.
     * - If today is submitted, streak counts backwards from today.
     * - If today is not yet submitted, streak remains active through yesterday;
     *   if yesterday was missed too, current streak resets to 0.
     * - Duplicate or future dates beyond [today] are ignored.
     */
    fun calculate(
        submittedEpochDays: List<Long>,
        storedLongestStreak: Int = 0,
        today: LocalDate = LocalDate.now()
    ): StreakSummary {
        val todayEpoch = today.toEpochDay()
        val validSortedDays = submittedEpochDays
            .asSequence()
            .filter { it <= todayEpoch }
            .distinct()
            .sorted()
            .toList()

        if (validSortedDays.isEmpty()) {
            return StreakSummary(
                currentStreak = 0,
                longestStreak = maxOf(0, storedLongestStreak),
                totalInspections = 0
            )
        }

        // Compute longest consecutive run across entire recorded history
        var longestRun = 1
        var activeRun = 1
        for (i in 1 until validSortedDays.size) {
            if (validSortedDays[i] == validSortedDays[i - 1] + 1L) {
                activeRun++
                if (activeRun > longestRun) longestRun = activeRun
            } else {
                activeRun = 1
            }
        }

        // Compute current streak anchored at today or yesterday
        val daySet = validSortedDays.toHashSet()
        val anchorDay = when {
            daySet.contains(todayEpoch) -> todayEpoch
            daySet.contains(todayEpoch - 1L) -> todayEpoch - 1L
            else -> null
        }

        var currentStreak = 0
        if (anchorDay != null) {
            var cursor = anchorDay
            while (daySet.contains(cursor)) {
                currentStreak++
                cursor--
            }
        }

        return StreakSummary(
            currentStreak = currentStreak,
            longestStreak = maxOf(longestRun, storedLongestStreak),
            totalInspections = validSortedDays.size
        )
    }
}
