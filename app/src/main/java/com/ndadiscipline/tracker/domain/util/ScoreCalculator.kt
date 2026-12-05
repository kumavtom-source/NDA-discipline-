package com.ndadiscipline.tracker.domain.util

import com.ndadiscipline.tracker.domain.model.CategoryPerformance
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.RuleEvaluation
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.model.ScoreAssessment
import kotlin.math.round

data class ComputedScoreResult(
    val score: Double,
    val assessment: ScoreAssessment,
    val completedCount: Int,
    val missedCount: Int,
    val naCount: Int,
    val applicableCount: Int,
    val categoryBreakdown: List<CategoryPerformance>
)

object ScoreCalculator {

    /**
     * Formula:
     * Score = (Completed applicable rules / Total applicable rules) * 100
     * N/A rules are excluded from the denominator.
     */
    fun calculate(evaluations: List<RuleEvaluation>): ComputedScoreResult {
        val completed = evaluations.count { it.status == RuleStatus.COMPLETED }
        val missed = evaluations.count { it.status == RuleStatus.INCOMPLETE }
        val na = evaluations.count { it.status == RuleStatus.NOT_APPLICABLE }
        val applicable = completed + missed

        val score = if (applicable > 0) {
            round((completed.toDouble() / applicable.toDouble()) * 1000.0) / 10.0
        } else {
            0.0
        }

        val assessment = if (applicable > 0) {
            ScoreAssessment.fromScore(score)
        } else {
            ScoreAssessment.NOT_GRADED
        }

        val breakdown = DisciplineCategory.ordered().map { category ->
            val catEntries = evaluations.filter { it.category == category }
            val catCompleted = catEntries.count { it.status == RuleStatus.COMPLETED }
            val catMissed = catEntries.count { it.status == RuleStatus.INCOMPLETE }
            val catNa = catEntries.count { it.status == RuleStatus.NOT_APPLICABLE }
            val catApplicable = catCompleted + catMissed
            val catScore = if (catApplicable > 0) {
                round((catCompleted.toDouble() / catApplicable.toDouble()) * 1000.0) / 10.0
            } else {
                0.0
            }
            CategoryPerformance(
                category = category,
                completedCount = catCompleted,
                missedCount = catMissed,
                naCount = catNa,
                applicableCount = catApplicable,
                scorePercent = catScore
            )
        }

        return ComputedScoreResult(
            score = score,
            assessment = assessment,
            completedCount = completed,
            missedCount = missed,
            naCount = na,
            applicableCount = applicable,
            categoryBreakdown = breakdown
        )
    }
}
