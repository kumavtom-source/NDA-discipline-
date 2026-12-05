package com.ndadiscipline.tracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "correction_history",
    foreignKeys = [
        ForeignKey(
            entity = DailyInspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["inspectionId"])
    ]
)
data class CorrectionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val inspectionId: Long,
    val previousScore: Double,
    val newScore: Double,
    val changedRulesCount: Int,
    val reason: String,
    val editedAtMillis: Long
)
