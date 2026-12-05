package com.ndadiscipline.tracker.domain.model

enum class DisciplineCategory(
    val code: String,
    val displayName: String,
    val shortName: String,
    val orderIndex: Int
) {
    PERSONAL_CONDUCT(
        code = "A",
        displayName = "Personal Conduct",
        shortName = "Personal",
        orderIndex = 0
    ),
    MENTAL_DISCIPLINE(
        code = "B",
        displayName = "Mental Discipline",
        shortName = "Mental",
        orderIndex = 1
    ),
    ACADEMIC_DISCIPLINE(
        code = "C",
        displayName = "Academic Discipline",
        shortName = "Academic",
        orderIndex = 2
    ),
    PHYSICAL_DISCIPLINE(
        code = "D",
        displayName = "Physical Discipline",
        shortName = "Physical",
        orderIndex = 3
    );

    companion object {
        fun ordered(): List<DisciplineCategory> = entries.sortedBy { it.orderIndex }

        fun fromNameOrDefault(value: String): DisciplineCategory =
            entries.firstOrNull { it.name == value } ?: PERSONAL_CONDUCT
    }
}
