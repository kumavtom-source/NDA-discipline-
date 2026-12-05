package com.ndadiscipline.tracker.data.local

import androidx.room.TypeConverter
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.RuleStatus

class Converters {
    @TypeConverter
    fun fromCategory(category: DisciplineCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): DisciplineCategory =
        DisciplineCategory.fromNameOrDefault(value)

    @TypeConverter
    fun fromRuleStatus(status: RuleStatus): String = status.name

    @TypeConverter
    fun toRuleStatus(value: String): RuleStatus =
        RuleStatus.fromNameOrDefault(value)
}
