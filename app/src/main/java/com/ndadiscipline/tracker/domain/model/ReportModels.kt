package com.ndadiscipline.tracker.domain.model

import java.time.LocalDate

enum class ReportPeriod(val label: String, val days: Int) {
    WEEKLY("Weekly (7 Days)", 7),
    MONTHLY("Monthly (30 Days)", 30)
}

data class DailyScorePoint(
    val date: LocalDate,
    val label: String,
    val score: Double?,
    val hasInspection: Boolean
)

data class PeriodReportSummary(
    val period: ReportPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val averageScore: Double,
    val highestScore: Double,
    val lowestScore: Double,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalInspectionsInPeriod: Int,
    val totalAllTimeInspections: Int,
    val categoryPerformance: List<CategoryPerformance>,
    val chartPoints: List<DailyScorePoint>,
    val historicalInspections: List<DailyInspectionDetail>
)
