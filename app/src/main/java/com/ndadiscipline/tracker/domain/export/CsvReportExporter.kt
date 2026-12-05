package com.ndadiscipline.tracker.domain.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.PeriodReportSummary
import com.ndadiscipline.tracker.domain.util.DateUtils
import java.io.File
import java.util.Locale

class CsvReportExporter(private val context: Context) {

    fun exportPeriodCsv(summary: PeriodReportSummary): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "nda_discipline_${summary.period.name.lowercase(Locale.ENGLISH)}_${DateUtils.formatIsoDate(summary.endDate)}.csv"
        val file = File(reportsDir, fileName)

        val sb = StringBuilder()
        sb.appendLine("NDA Discipline Tracker - ${summary.period.label} Report")
        sb.appendLine("Period,${DateUtils.formatIsoDate(summary.startDate)} to ${DateUtils.formatIsoDate(summary.endDate)}")
        sb.appendLine("Average Score,${String.format(Locale.ENGLISH, "%.1f", summary.averageScore)}")
        sb.appendLine("Highest Score,${String.format(Locale.ENGLISH, "%.1f", summary.highestScore)}")
        sb.appendLine("Lowest Score,${String.format(Locale.ENGLISH, "%.1f", summary.lowestScore)}")
        sb.appendLine("Current Streak,${summary.currentStreak}")
        sb.appendLine("Longest Streak,${summary.longestStreak}")
        sb.appendLine("Inspections In Period,${summary.totalInspectionsInPeriod}")
        sb.appendLine()
        sb.appendLine("Date,Score,Assessment,Completed,Missed,N/A,Applicable,Edits,Personal Notes,Improvement Points")

        summary.historicalInspections
            .filter { !it.date.isBefore(summary.startDate) && !it.date.isAfter(summary.endDate) }
            .sortedBy { it.date }
            .forEach { detail ->
                sb.appendLine(
                    listOf(
                        DateUtils.formatIsoDate(detail.date),
                        String.format(Locale.ENGLISH, "%.1f", detail.score),
                        detail.assessment.label,
                        detail.completedCount.toString(),
                        detail.missedCount.toString(),
                        detail.naCount.toString(),
                        detail.applicableCount.toString(),
                        detail.editCount.toString(),
                        escapeCsv(detail.notes),
                        escapeCsv(detail.improvementPoints)
                    ).joinToString(",")
                )
            }

        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun exportDailyCsv(detail: DailyInspectionDetail): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "nda_daily_inspection_${DateUtils.formatIsoDate(detail.date)}.csv"
        val file = File(reportsDir, fileName)

        val sb = StringBuilder()
        sb.appendLine("NDA Discipline Tracker - Daily Inspection Report")
        sb.appendLine("Date,${DateUtils.formatIsoDate(detail.date)}")
        sb.appendLine("Final Score,${String.format(Locale.ENGLISH, "%.1f", detail.score)}")
        sb.appendLine("Assessment,${detail.assessment.label}")
        sb.appendLine("Completed,${detail.completedCount}")
        sb.appendLine("Missed,${detail.missedCount}")
        sb.appendLine("N/A,${detail.naCount}")
        sb.appendLine("Personal Notes,${escapeCsv(detail.notes)}")
        sb.appendLine("Improvement Points,${escapeCsv(detail.improvementPoints)}")
        sb.appendLine()
        sb.appendLine("Category,Rule,Status")

        detail.entries.forEach { entry ->
            sb.appendLine(
                listOf(
                    escapeCsv(entry.category.displayName),
                    escapeCsv(entry.ruleTitle),
                    entry.status.name
                ).joinToString(",")
            )
        }

        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun exportAllHistoryCsv(inspections: List<DailyInspectionDetail>): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "nda_discipline_full_export_${DateUtils.formatIsoDate(java.time.LocalDate.now())}.csv"
        val file = File(reportsDir, fileName)

        val sb = StringBuilder()
        sb.appendLine("Date,Score,Assessment,Completed,Missed,N/A,Applicable,Edits,Personal Notes,Improvement Points")
        inspections.sortedByDescending { it.date }.forEach { detail ->
            sb.appendLine(
                listOf(
                    DateUtils.formatIsoDate(detail.date),
                    String.format(Locale.ENGLISH, "%.1f", detail.score),
                    detail.assessment.label,
                    detail.completedCount.toString(),
                    detail.missedCount.toString(),
                    detail.naCount.toString(),
                    detail.applicableCount.toString(),
                    detail.editCount.toString(),
                    escapeCsv(detail.notes),
                    escapeCsv(detail.improvementPoints)
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun createShareIntent(file: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NDA Discipline Tracker CSV Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun escapeCsv(raw: String): String {
        val sanitized = raw.replace("\r\n", " ").replace("\n", " ")
        return if (sanitized.contains(",") || sanitized.contains("\"")) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }
}
