package com.ndadiscipline.tracker

import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.RuleEvaluation
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.model.ScoreAssessment
import com.ndadiscipline.tracker.domain.util.ScoreCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {

    @Test
    fun excludesNotApplicableRulesFromDenominator() {
        val evaluations = listOf(
            RuleEvaluation(1, "Rule 1", DisciplineCategory.PERSONAL_CONDUCT, RuleStatus.COMPLETED),
            RuleEvaluation(2, "Rule 2", DisciplineCategory.PERSONAL_CONDUCT, RuleStatus.COMPLETED),
            RuleEvaluation(3, "Rule 3", DisciplineCategory.MENTAL_DISCIPLINE, RuleStatus.INCOMPLETE),
            RuleEvaluation(4, "Rule 4", DisciplineCategory.PHYSICAL_DISCIPLINE, RuleStatus.NOT_APPLICABLE)
        )

        val result = ScoreCalculator.calculate(evaluations)
        assertEquals(3, result.applicableCount)
        assertEquals(2, result.completedCount)
        assertEquals(1, result.missedCount)
        assertEquals(1, result.naCount)
        assertEquals(66.7, result.score, 0.01)
        assertEquals(ScoreAssessment.NEEDS_IMPROVEMENT, result.assessment)
    }

    @Test
    fun mapsAssessmentBandsAccurately() {
        assertEquals(ScoreAssessment.EXCELLENT, ScoreAssessment.fromScore(95.0))
        assertEquals(ScoreAssessment.VERY_GOOD, ScoreAssessment.fromScore(85.0))
        assertEquals(ScoreAssessment.SATISFACTORY, ScoreAssessment.fromScore(70.0))
        assertEquals(ScoreAssessment.NEEDS_IMPROVEMENT, ScoreAssessment.fromScore(50.0))
        assertEquals(ScoreAssessment.POOR_CONSISTENCY, ScoreAssessment.fromScore(49.9))
    }

    @Test
    fun handlesAllNaWithoutDivisionByZero() {
        val evaluations = listOf(
            RuleEvaluation(1, "Rule 1", DisciplineCategory.ACADEMIC_DISCIPLINE, RuleStatus.NOT_APPLICABLE)
        )
        val result = ScoreCalculator.calculate(evaluations)
        assertEquals(0, result.applicableCount)
        assertEquals(0.0, result.score, 0.01)
        assertEquals(ScoreAssessment.NOT_GRADED, result.assessment)
    }
}
