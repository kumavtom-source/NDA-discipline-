package com.ndadiscipline.tracker.domain.model

enum class RuleStatus {
    INCOMPLETE,
    COMPLETED,
    NOT_APPLICABLE;

    companion object {
        fun fromNameOrDefault(value: String): RuleStatus =
            entries.firstOrNull { it.name == value } ?: INCOMPLETE
    }
}
