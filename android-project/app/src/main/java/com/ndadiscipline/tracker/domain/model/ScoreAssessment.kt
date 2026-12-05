package com.ndadiscipline.tracker.domain.model

enum class ScoreAssessment(
    val label: String,
    val guidance: String
) {
    EXCELLENT(
        label = "Excellent",
        guidance = "Standard upheld with high precision. Maintain daily consistency."
    ),
    VERY_GOOD(
        label = "Very good",
        guidance = "Strong discipline across categories. Close remaining minor gaps."
    ),
    SATISFACTORY(
        label = "Satisfactory",
        guidance = "Acceptable baseline. Tighten weak categories tomorrow."
    ),
    NEEDS_IMPROVEMENT(
        label = "Needs improvement",
        guidance = "Noticeable lapses recorded. Review missed rules and reset focus."
    ),
    POOR_CONSISTENCY(
        label = "Poor consistency",
        guidance = "Discipline fell below acceptable threshold. Commit to corrective action."
    ),
    NOT_GRADED(
        label = "Not graded",
        guidance = "Complete and submit today's inspection to record your daily score."
    );

    companion object {
        fun fromScore(score: Double): ScoreAssessment = when {
            score >= 95.0 -> EXCELLENT
            score >= 85.0 -> VERY_GOOD
            score >= 70.0 -> SATISFACTORY
            score >= 50.0 -> NEEDS_IMPROVEMENT
            else -> POOR_CONSISTENCY
        }
    }
}
