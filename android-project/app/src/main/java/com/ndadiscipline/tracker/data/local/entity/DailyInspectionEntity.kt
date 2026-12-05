package com.ndadiscipline.tracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_inspections",
    indices = [
        Index(value = ["dateEpochDay"], unique = true)
    ]
)
data class DailyInspectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateEpochDay: Long,
    val score: Double,
    val completedCount: Int,
    val missedCount: Int,
    val naCount: Int,
    val applicableCount: Int,
    val notes: String = "",
    val improvementPoints: String = "",
    val submittedAtMillis: Long,
    val lastEditedAtMillis: Long? = null,
    val editCount: Int = 0,
    val isLocked: Boolean = true
)
