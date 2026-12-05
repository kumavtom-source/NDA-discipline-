package com.ndadiscipline.tracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ndadiscipline.tracker.domain.model.DisciplineCategory

@Entity(
    tableName = "rules",
    indices = [
        Index(value = ["category", "sortOrder"]),
        Index(value = ["isActive"])
    ]
)
data class RuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val category: DisciplineCategory,
    val title: String,
    val sortOrder: Int,
    val isCustom: Boolean = false,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)
