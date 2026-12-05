package com.ndadiscipline.tracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ndadiscipline.tracker.data.local.entity.RuleEntity
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules WHERE isActive = 1 ORDER BY category ASC, sortOrder ASC, id ASC")
    fun observeActiveRules(): Flow<List<RuleEntity>>

    @Query("SELECT * FROM rules WHERE isActive = 1 ORDER BY category ASC, sortOrder ASC, id ASC")
    suspend fun getActiveRulesOnce(): List<RuleEntity>

    @Query("SELECT COUNT(*) FROM rules")
    suspend fun countAllRules(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM rules WHERE category = :category")
    suspend fun getMaxSortOrder(category: DisciplineCategory): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<RuleEntity>)

    @Update
    suspend fun updateRule(rule: RuleEntity)

    @Query("UPDATE rules SET title = :title, category = :category WHERE id = :ruleId")
    suspend fun updateRuleDetails(ruleId: Long, title: String, category: DisciplineCategory)

    @Query("UPDATE rules SET isActive = 0 WHERE id = :ruleId")
    suspend fun softDeleteRule(ruleId: Long)

    @Query("DELETE FROM rules")
    suspend fun deleteAllRules()
}
