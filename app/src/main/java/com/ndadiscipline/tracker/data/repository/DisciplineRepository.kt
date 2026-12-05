package com.ndadiscipline.tracker.data.repository

import com.ndadiscipline.tracker.data.local.DefaultRulesSeed
import com.ndadiscipline.tracker.data.local.dao.InspectionDao
import com.ndadiscipline.tracker.data.local.dao.InspectionWithDetails
import com.ndadiscipline.tracker.data.local.dao.RuleDao
import com.ndadiscipline.tracker.data.local.entity.CorrectionHistoryEntity
import com.ndadiscipline.tracker.data.local.entity.DailyInspectionEntity
import com.ndadiscipline.tracker.data.local.entity.InspectionEntryEntity
import com.ndadiscipline.tracker.data.local.entity.RuleEntity
import com.ndadiscipline.tracker.data.preferences.UserPreferencesRepository
import com.ndadiscipline.tracker.domain.model.CategoryPerformance
import com.ndadiscipline.tracker.domain.model.ClockIntegrityStatus
import com.ndadiscipline.tracker.domain.model.CorrectionRecord
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.DailyScorePoint
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.DisciplineRule
import com.ndadiscipline.tracker.domain.model.PeriodReportSummary
import com.ndadiscipline.tracker.domain.model.ReportPeriod
import com.ndadiscipline.tracker.domain.model.RuleEvaluation
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.model.ScoreAssessment
import com.ndadiscipline.tracker.domain.model.StreakSummary
import com.ndadiscipline.tracker.domain.util.ClockIntegrityGuard
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.domain.util.ScoreCalculator
import com.ndadiscipline.tracker.domain.util.StreakCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import kotlin.math.round

sealed interface InspectionSubmitResult {
    data class Success(val inspectionId: Long, val score: Double) : InspectionSubmitResult
    data class Blocked(val reason: String) : InspectionSubmitResult
}

class DisciplineRepository(
    private val ruleDao: RuleDao,
    private val inspectionDao: InspectionDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val clockIntegrityGuard: ClockIntegrityGuard
) {

    suspend fun ensureDefaultRulesSeeded() {
        if (ruleDao.countAllRules() == 0) {
            ruleDao.insertRules(DefaultRulesSeed.createDefaultRules())
        }
    }

    suspend fun verifyDeviceClock(): ClockIntegrityStatus =
        clockIntegrityGuard.verifyAndRecordClock()

    fun observeActiveRules(): Flow<List<DisciplineRule>> =
        ruleDao.observeActiveRules().map { entities ->
            entities.map { entity ->
                DisciplineRule(
                    id = entity.id,
                    category = entity.category,
                    title = entity.title,
                    sortOrder = entity.sortOrder,
                    isCustom = entity.isCustom,
                    isActive = entity.isActive
                )
            }
        }

    fun observeAllInspections(): Flow<List<DailyInspectionDetail>> =
        inspectionDao.observeAllInspectionsWithDetails().map { list ->
            list.map { it.toDomain() }
        }

    fun observeInspectionForDate(date: LocalDate): Flow<DailyInspectionDetail?> =
        inspectionDao.observeInspectionByDate(date.toEpochDay()).map { it?.toDomain() }

    suspend fun getInspectionForDateOnce(date: LocalDate): DailyInspectionDetail? =
        inspectionDao.getInspectionByDateOnce(date.toEpochDay())?.toDomain()

    suspend fun hasInspectionForDate(date: LocalDate): Boolean =
        inspectionDao.countInspectionsOnDate(date.toEpochDay()) > 0

    fun observeStreakSummary(): Flow<StreakSummary> =
        combine(
            inspectionDao.observeAllInspectionEpochDays(),
            preferencesRepository.recordedLongestStreak
        ) { epochDays, storedLongest ->
            StreakCalculator.calculate(
                submittedEpochDays = epochDays,
                storedLongestStreak = storedLongest,
                today = LocalDate.now()
            )
        }

    fun observePeriodReport(period: ReportPeriod): Flow<PeriodReportSummary> {
        val today = LocalDate.now()
        val startDate = today.minusDays((period.days - 1).toLong())
        return combine(
            observeAllInspections(),
            observeStreakSummary()
        ) { allInspections, streakSummary ->
            val inPeriod = allInspections
                .filter { !it.date.isBefore(startDate) && !it.date.isAfter(today) }
                .sortedBy { it.date }

            val byDate = inPeriod.associateBy { it.date }
            val chartPoints = (0 until period.days).map { offset ->
                val day = startDate.plusDays(offset.toLong())
                val record = byDate[day]
                DailyScorePoint(
                    date = day,
                    label = DateUtils.formatChartLabel(day),
                    score = record?.score,
                    hasInspection = record != null
                )
            }

            val scores = inPeriod.map { it.score }
            val avg = if (scores.isNotEmpty()) {
                round((scores.sum() / scores.size) * 10.0) / 10.0
            } else {
                0.0
            }
            val highest = scores.maxOrNull() ?: 0.0
            val lowest = scores.minOrNull() ?: 0.0

            val categoryPerformance = DisciplineCategory.ordered().map { category ->
                val allEntries = inPeriod.flatMap { it.entries }.filter { it.category == category }
                val completed = allEntries.count { it.status == RuleStatus.COMPLETED }
                val missed = allEntries.count { it.status == RuleStatus.INCOMPLETE }
                val na = allEntries.count { it.status == RuleStatus.NOT_APPLICABLE }
                val applicable = completed + missed
                val percent = if (applicable > 0) {
                    round((completed.toDouble() / applicable.toDouble()) * 1000.0) / 10.0
                } else {
                    0.0
                }
                CategoryPerformance(
                    category = category,
                    completedCount = completed,
                    missedCount = missed,
                    naCount = na,
                    applicableCount = applicable,
                    scorePercent = percent
                )
            }

            PeriodReportSummary(
                period = period,
                startDate = startDate,
                endDate = today,
                averageScore = avg,
                highestScore = highest,
                lowestScore = lowest,
                currentStreak = streakSummary.currentStreak,
                longestStreak = streakSummary.longestStreak,
                totalInspectionsInPeriod = inPeriod.size,
                totalAllTimeInspections = allInspections.size,
                categoryPerformance = categoryPerformance,
                chartPoints = chartPoints,
                historicalInspections = allInspections
            )
        }
    }

    suspend fun submitDailyInspection(
        date: LocalDate,
        evaluations: List<RuleEvaluation>,
        notes: String,
        improvementPoints: String
    ): InspectionSubmitResult {
        val clockStatus = clockIntegrityGuard.verifyAndRecordClock()
        if (clockStatus.isTampered) {
            return InspectionSubmitResult.Blocked(
                clockStatus.message ?: "Clock integrity check failed."
            )
        }

        val today = LocalDate.now()
        if (date != today) {
            return InspectionSubmitResult.Blocked(
                "Only today's calendar date can be submitted as a new inspection."
            )
        }

        if (inspectionDao.countInspectionsOnDate(date.toEpochDay()) > 0) {
            return InspectionSubmitResult.Blocked(
                "Today's inspection is already submitted and locked. Use Edit with Correction Reason to revise it."
            )
        }

        val computed = ScoreCalculator.calculate(evaluations)
        val nowMillis = System.currentTimeMillis()
        val inspectionEntity = DailyInspectionEntity(
            dateEpochDay = date.toEpochDay(),
            score = computed.score,
            completedCount = computed.completedCount,
            missedCount = computed.missedCount,
            naCount = computed.naCount,
            applicableCount = computed.applicableCount,
            notes = notes.trim(),
            improvementPoints = improvementPoints.trim(),
            submittedAtMillis = nowMillis,
            lastEditedAtMillis = null,
            editCount = 0,
            isLocked = true
        )

        val inspectionId = inspectionDao.saveNewInspection(inspectionEntity) { savedId ->
            evaluations.map { eval ->
                InspectionEntryEntity(
                    inspectionId = savedId,
                    ruleId = eval.ruleId,
                    ruleTitleSnapshot = eval.ruleTitle,
                    category = eval.category,
                    status = eval.status
                )
            }
        }

        // Persist longest streak snapshot
        val allDays = inspectionDao.getInspectionByDateOnce(date.toEpochDay())
        if (allDays != null) {
            val streak = recalculateAndPersistLongestStreak()
            preferencesRepository.updateLongestStreakIfHigher(streak.longestStreak)
        }

        return InspectionSubmitResult.Success(inspectionId = inspectionId, score = computed.score)
    }

    suspend fun editLockedInspection(
        date: LocalDate,
        updatedEvaluations: List<RuleEvaluation>,
        notes: String,
        improvementPoints: String,
        correctionReason: String
    ): InspectionSubmitResult {
        val cleanReason = correctionReason.trim()
        if (cleanReason.length < 3) {
            return InspectionSubmitResult.Blocked("Please provide a brief reason for this correction.")
        }

        val existing = inspectionDao.getInspectionByDateOnce(date.toEpochDay())
            ?: return InspectionSubmitResult.Blocked("No submitted inspection found for this date.")

        val previousStatusByRule = existing.entries.associate { it.ruleId to it.status }
        val changedCount = updatedEvaluations.count { eval ->
            previousStatusByRule[eval.ruleId] != eval.status
        }

        val computed = ScoreCalculator.calculate(updatedEvaluations)
        val nowMillis = System.currentTimeMillis()

        val updatedEntity = existing.inspection.copy(
            score = computed.score,
            completedCount = computed.completedCount,
            missedCount = computed.missedCount,
            naCount = computed.naCount,
            applicableCount = computed.applicableCount,
            notes = notes.trim(),
            improvementPoints = improvementPoints.trim(),
            lastEditedAtMillis = nowMillis,
            editCount = existing.inspection.editCount + 1,
            isLocked = true
        )

        val updatedEntries = updatedEvaluations.map { eval ->
            InspectionEntryEntity(
                inspectionId = existing.inspection.id,
                ruleId = eval.ruleId,
                ruleTitleSnapshot = eval.ruleTitle,
                category = eval.category,
                status = eval.status
            )
        }

        val correction = CorrectionHistoryEntity(
            inspectionId = existing.inspection.id,
            previousScore = existing.inspection.score,
            newScore = computed.score,
            changedRulesCount = changedCount,
            reason = cleanReason,
            editedAtMillis = nowMillis
        )

        inspectionDao.updateLockedInspectionWithCorrection(
            updatedInspection = updatedEntity,
            updatedEntries = updatedEntries,
            correction = correction
        )

        return InspectionSubmitResult.Success(
            inspectionId = existing.inspection.id,
            score = computed.score
        )
    }

    suspend fun addCustomRule(category: DisciplineCategory, title: String): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Rule description cannot be empty." }
        val nextSortOrder = ruleDao.getMaxSortOrder(category) + 1
        return ruleDao.insertRule(
            RuleEntity(
                category = category,
                title = cleanTitle,
                sortOrder = nextSortOrder,
                isCustom = true,
                isActive = true
            )
        )
    }

    suspend fun updateRule(ruleId: Long, category: DisciplineCategory, title: String) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "Rule description cannot be empty." }
        ruleDao.updateRuleDetails(ruleId = ruleId, title = cleanTitle, category = category)
    }

    suspend fun deleteRule(ruleId: Long) {
        ruleDao.softDeleteRule(ruleId)
    }

    suspend fun resetAllData() {
        inspectionDao.deleteAllInspections()
        ruleDao.deleteAllRules()
        ruleDao.insertRules(DefaultRulesSeed.createDefaultRules())
        clockIntegrityGuard.resetAnchorToCurrentClock()
    }

    private suspend fun recalculateAndPersistLongestStreak(): StreakSummary {
        val epochDays = inspectionDao.observeAllInspectionEpochDays().first()
        return StreakCalculator.calculate(epochDays)
    }

    private fun InspectionWithDetails.toDomain(): DailyInspectionDetail {
        val evaluations = entries.map { entry ->
            RuleEvaluation(
                ruleId = entry.ruleId,
                ruleTitle = entry.ruleTitleSnapshot,
                category = entry.category,
                status = entry.status
            )
        }
        val computed = ScoreCalculator.calculate(evaluations)
        val assessment = if (inspection.applicableCount > 0) {
            ScoreAssessment.fromScore(inspection.score)
        } else {
            ScoreAssessment.NOT_GRADED
        }

        return DailyInspectionDetail(
            id = inspection.id,
            date = LocalDate.ofEpochDay(inspection.dateEpochDay),
            score = inspection.score,
            assessment = assessment,
            completedCount = inspection.completedCount,
            missedCount = inspection.missedCount,
            naCount = inspection.naCount,
            applicableCount = inspection.applicableCount,
            notes = inspection.notes,
            improvementPoints = inspection.improvementPoints,
            submittedAtMillis = inspection.submittedAtMillis,
            lastEditedAtMillis = inspection.lastEditedAtMillis,
            editCount = inspection.editCount,
            isLocked = inspection.isLocked,
            entries = evaluations,
            categoryBreakdown = computed.categoryBreakdown,
            correctionHistory = corrections
                .sortedByDescending { it.editedAtMillis }
                .map { record ->
                    CorrectionRecord(
                        id = record.id,
                        inspectionId = record.inspectionId,
                        previousScore = record.previousScore,
                        newScore = record.newScore,
                        changedRulesCount = record.changedRulesCount,
                        reason = record.reason,
                        editedAtMillis = record.editedAtMillis
                    )
                }
        )
    }
}
