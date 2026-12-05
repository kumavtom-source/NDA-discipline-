package com.ndadiscipline.tracker.domain.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.PeriodReportSummary
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.util.DateUtils
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class PdfReportExporter(private val context: Context) {

    companion object {
        private const val PAGE_WIDTH = 595 // A4 points
        private const val PAGE_HEIGHT = 842
        private const val MARGIN = 40f
        private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)
    }

    fun exportPeriodPdf(summary: PeriodReportSummary): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "nda_discipline_${summary.period.name.lowercase(Locale.ENGLISH)}_${DateUtils.formatIsoDate(summary.endDate)}.pdf"
        val file = File(reportsDir, fileName)

        val document = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = MARGIN

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A331C")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5548")
            textSize = 11f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3E4C28")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D211C")
            textSize = 10.5f
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#C7CEC2")
            strokeWidth = 1f
        }

        fun ensureSpace(requiredHeight: Float) {
            if (y + requiredHeight > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = MARGIN
            }
        }

        // Header
        canvas.drawText("NDA DISCIPLINE TRACKER", MARGIN, y + 14f, titlePaint)
        y += 22f
        canvas.drawText(
            "${summary.period.label} Report  |  ${DateUtils.formatShortDate(summary.startDate)} - ${DateUtils.formatShortDate(summary.endDate)}",
            MARGIN,
            y + 10f,
            subtitlePaint
        )
        y += 20f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 22f

        // Key Metrics Summary
        canvas.drawText("PERFORMANCE SUMMARY", MARGIN, y, sectionPaint)
        y += 18f
        val metrics = listOf(
            "Average Score: ${String.format(Locale.ENGLISH, "%.1f", summary.averageScore)} / 100",
            "Highest Score: ${String.format(Locale.ENGLISH, "%.1f", summary.highestScore)} / 100",
            "Lowest Score: ${String.format(Locale.ENGLISH, "%.1f", summary.lowestScore)} / 100",
            "Current Streak: ${summary.currentStreak} days   |   Longest Streak: ${summary.longestStreak} days",
            "Inspections in Period: ${summary.totalInspectionsInPeriod}   |   All-Time Total: ${summary.totalAllTimeInspections}"
        )
        metrics.forEach { line ->
            canvas.drawText(line, MARGIN, y, bodyPaint)
            y += 16f
        }
        y += 12f

        // Category Performance
        ensureSpace(100f)
        canvas.drawText("CATEGORY PERFORMANCE", MARGIN, y, sectionPaint)
        y += 18f
        summary.categoryPerformance.forEach { cat ->
            canvas.drawText(
                "${cat.category.code}. ${cat.category.displayName}: ${String.format(Locale.ENGLISH, "%.1f", cat.scorePercent)}%  (Completed ${cat.completedCount}/${cat.applicableCount}, N/A ${cat.naCount})",
                MARGIN,
                y,
                bodyPaint
            )
            y += 16f
        }
        y += 14f

        // Daily Logs in Period
        ensureSpace(60f)
        canvas.drawText("INSPECTION LOG", MARGIN, y, sectionPaint)
        y += 18f

        val periodLogs = summary.historicalInspections
            .filter { !it.date.isBefore(summary.startDate) && !it.date.isAfter(summary.endDate) }
            .sortedByDescending { it.date }

        if (periodLogs.isEmpty()) {
            canvas.drawText("No completed inspections recorded during this period.", MARGIN, y, bodyPaint)
        } else {
            periodLogs.forEach { log ->
                ensureSpace(36f)
                canvas.drawText(
                    "${DateUtils.formatShortDate(log.date)}  —  Score: ${String.format(Locale.ENGLISH, "%.1f", log.score)}/100 (${log.assessment.label})  |  Completed ${log.completedCount}/${log.applicableCount}, N/A ${log.naCount}",
                    MARGIN,
                    y,
                    bodyPaint
                )
                y += 15f
                if (log.improvementPoints.isNotBlank()) {
                    val trimmed = if (log.improvementPoints.length > 95) {
                        log.improvementPoints.take(95) + "..."
                    } else {
                        log.improvementPoints
                    }
                    canvas.drawText("   Improvement: $trimmed", MARGIN, y, subtitlePaint)
                    y += 14f
                }
            }
        }

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        return file
    }

    fun exportDailyPdf(detail: DailyInspectionDetail): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "nda_daily_inspection_${DateUtils.formatIsoDate(detail.date)}.pdf"
        val file = File(reportsDir, fileName)

        val document = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas
        var y = MARGIN

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A331C")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3E4C28")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D211C")
            textSize = 10f
        }

        fun ensureSpace(height: Float) {
            if (y + height > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawWrappedLine(prefix: String, text: String) {
            val combined = "$prefix$text"
            val maxChars = 84
            val chunks = combined.chunked(maxChars)
            chunks.forEach { chunk ->
                ensureSpace(15f)
                canvas.drawText(chunk, MARGIN, y, bodyPaint)
                y += 14f
            }
        }

        canvas.drawText("DAILY DISCIPLINE INSPECTION REPORT", MARGIN, y + 14f, titlePaint)
        y += 30f
        canvas.drawText("Date: ${DateUtils.formatFullDate(detail.date)}", MARGIN, y, bodyPaint)
        y += 16f
        canvas.drawText(
            "Final Score: ${String.format(Locale.ENGLISH, "%.1f", detail.score)} / 100  (${detail.assessment.label})",
            MARGIN,
            y,
            sectionPaint
        )
        y += 18f
        canvas.drawText(
            "Completed: ${detail.completedCount}   |   Missed: ${detail.missedCount}   |   N/A: ${detail.naCount}   |   Applicable: ${detail.applicableCount}",
            MARGIN,
            y,
            bodyPaint
        )
        y += 22f

        canvas.drawText("CATEGORY BREAKDOWN", MARGIN, y, sectionPaint)
        y += 16f
        detail.categoryBreakdown.forEach { cat ->
            ensureSpace(16f)
            canvas.drawText(
                "${cat.category.code}. ${cat.category.displayName}: ${String.format(Locale.ENGLISH, "%.1f", cat.scorePercent)}% (${cat.completedCount}/${cat.applicableCount})",
                MARGIN,
                y,
                bodyPaint
            )
            y += 15f
        }
        y += 12f

        val missedRules = detail.entries.filter { it.status == RuleStatus.INCOMPLETE }
        ensureSpace(24f)
        canvas.drawText("MISSED RULES (${missedRules.size})", MARGIN, y, sectionPaint)
        y += 16f
        if (missedRules.isEmpty()) {
            canvas.drawText("None — all applicable rules completed.", MARGIN, y, bodyPaint)
            y += 15f
        } else {
            missedRules.forEach { drawWrappedLine("- ", "[${it.category.shortName}] ${it.ruleTitle}") }
        }
        y += 10f

        val completedRules = detail.entries.filter { it.status == RuleStatus.COMPLETED }
        ensureSpace(24f)
        canvas.drawText("COMPLETED RULES (${completedRules.size})", MARGIN, y, sectionPaint)
        y += 16f
        completedRules.forEach { drawWrappedLine("+ ", "[${it.category.shortName}] ${it.ruleTitle}") }
        y += 10f

        val naRules = detail.entries.filter { it.status == RuleStatus.NOT_APPLICABLE }
        if (naRules.isNotEmpty()) {
            ensureSpace(24f)
            canvas.drawText("N/A RULES (${naRules.size})", MARGIN, y, sectionPaint)
            y += 16f
            naRules.forEach { drawWrappedLine("N/A: ", it.ruleTitle) }
            y += 10f
        }

        if (detail.notes.isNotBlank()) {
            ensureSpace(30f)
            canvas.drawText("PERSONAL NOTES", MARGIN, y, sectionPaint)
            y += 16f
            drawWrappedLine("", detail.notes)
            y += 10f
        }

        if (detail.improvementPoints.isNotBlank()) {
            ensureSpace(30f)
            canvas.drawText("IMPROVEMENT POINTS FOR TOMORROW", MARGIN, y, sectionPaint)
            y += 16f
            drawWrappedLine("", detail.improvementPoints)
        }

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        return file
    }

    fun createShareIntent(file: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NDA Discipline Tracker PDF Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
