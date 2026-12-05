package com.ndadiscipline.tracker.domain.model

import java.time.LocalDate

enum class AppThemeMode(val displayName: String, val description: String) {
    TACTICAL_DARK("Tactical Dark", "Charcoal background with dark olive cards (Default)"),
    HIGH_CONTRAST_CHARCOAL("High-Contrast Charcoal", "Deep black canvas with elevated contrast"),
    FIELD_OLIVE_LIGHT("Field Light", "Warm stone surface with army green accents");

    companion object {
        fun fromNameOrDefault(value: String): AppThemeMode =
            entries.firstOrNull { it.name == value } ?: TACTICAL_DARK
    }
}

data class DisciplineRule(
    val id: Long,
    val category: DisciplineCategory,
    val title: String,
    val sortOrder: Int,
    val isCustom: Boolean,
    val isActive: Boolean
)

data class RuleEvaluation(
    val ruleId: Long,
    val ruleTitle: String,
    val category: DisciplineCategory,
    val status: RuleStatus
)

data class CategoryPerformance(
    val category: DisciplineCategory,
    val completedCount: Int,
    val missedCount: Int,
    val naCount: Int,
    val applicableCount: Int,
    val scorePercent: Double
)

data class CorrectionRecord(
    val id: Long,
    val inspectionId: Long,
    val previousScore: Double,
    val newScore: Double,
    val changedRulesCount: Int,
    val reason: String,
    val editedAtMillis: Long
)

data class DailyInspectionDetail(
    val id: Long,
    val date: LocalDate,
    val score: Double,
    val assessment: ScoreAssessment,
    val completedCount: Int,
    val missedCount: Int,
    val naCount: Int,
    val applicableCount: Int,
    val notes: String,
    val improvementPoints: String,
    val submittedAtMillis: Long,
    val lastEditedAtMillis: Long?,
    val editCount: Int,
    val isLocked: Boolean,
    val entries: List<RuleEvaluation>,
    val categoryBreakdown: List<CategoryPerformance>,
    val correctionHistory: List<CorrectionRecord>
)

data class StreakSummary(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalInspections: Int
)

data class ClockIntegrityStatus(
    val isTampered: Boolean,
    val message: String? = null
)

data class ReminderSettings(
    val notificationsEnabled: Boolean = false,
    val morningEnabled: Boolean = true,
    val morningHour: Int = 6,
    val morningMinute: Int = 30,
    val eveningEnabled: Boolean = true,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 0,
    val missedEnabled: Boolean = true,
    val missedHour: Int = 22,
    val missedMinute: Int = 30
)
