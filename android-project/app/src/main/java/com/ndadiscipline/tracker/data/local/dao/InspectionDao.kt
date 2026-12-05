package com.ndadiscipline.tracker.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.ndadiscipline.tracker.data.local.entity.CorrectionHistoryEntity
import com.ndadiscipline.tracker.data.local.entity.DailyInspectionEntity
import com.ndadiscipline.tracker.data.local.entity.InspectionEntryEntity
import kotlinx.coroutines.flow.Flow

data class InspectionWithDetails(
    @Embedded
    val inspection: DailyInspectionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "inspectionId"
    )
    val entries: List<InspectionEntryEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "inspectionId"
    )
    val corrections: List<CorrectionHistoryEntity>
)

@Dao
interface InspectionDao {
    @Transaction
    @Query("SELECT * FROM daily_inspections ORDER BY dateEpochDay DESC")
    fun observeAllInspectionsWithDetails(): Flow<List<InspectionWithDetails>>

    @Transaction
    @Query("SELECT * FROM daily_inspections WHERE dateEpochDay = :epochDay LIMIT 1")
    fun observeInspectionByDate(epochDay: Long): Flow<InspectionWithDetails?>

    @Transaction
    @Query("SELECT * FROM daily_inspections WHERE dateEpochDay = :epochDay LIMIT 1")
    suspend fun getInspectionByDateOnce(epochDay: Long): InspectionWithDetails?

    @Transaction
    @Query("SELECT * FROM daily_inspections WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay ASC")
    fun observeInspectionsInRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<InspectionWithDetails>>

    @Query("SELECT dateEpochDay FROM daily_inspections ORDER BY dateEpochDay ASC")
    fun observeAllInspectionEpochDays(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM daily_inspections WHERE dateEpochDay = :epochDay")
    suspend fun countInspectionsOnDate(epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInspection(inspection: DailyInspectionEntity): Long

    @Update
    suspend fun updateInspection(inspection: DailyInspectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<InspectionEntryEntity>)

    @Query("DELETE FROM inspection_entries WHERE inspectionId = :inspectionId")
    suspend fun deleteEntriesForInspection(inspectionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCorrection(correction: CorrectionHistoryEntity): Long

    @Query("DELETE FROM daily_inspections")
    suspend fun deleteAllInspections()

    @Transaction
    suspend fun saveNewInspection(
        inspection: DailyInspectionEntity,
        entriesBuilder: (Long) -> List<InspectionEntryEntity>
    ): Long {
        val inspectionId = insertInspection(inspection)
        insertEntries(entriesBuilder(inspectionId))
        return inspectionId
    }

    @Transaction
    suspend fun updateLockedInspectionWithCorrection(
        updatedInspection: DailyInspectionEntity,
        updatedEntries: List<InspectionEntryEntity>,
        correction: CorrectionHistoryEntity
    ) {
        updateInspection(updatedInspection)
        deleteEntriesForInspection(updatedInspection.id)
        insertEntries(updatedEntries)
        insertCorrection(correction)
    }
}
