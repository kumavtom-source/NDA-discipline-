package com.ndadiscipline.tracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.RuleStatus

@Entity(
    tableName = "inspection_entries",
    foreignKeys = [
        ForeignKey(
            entity = DailyInspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["inspectionId"]),
        Index(value = ["ruleId"]),
        Index(value = ["inspectionId", "ruleId"], unique = true)
    ]
)
data class InspectionEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val inspectionId: Long,
    val ruleId: Long,
    val ruleTitleSnapshot: String,
    val category: DisciplineCategory,
    val status: RuleStatus
)
