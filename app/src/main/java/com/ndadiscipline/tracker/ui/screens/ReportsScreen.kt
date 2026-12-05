package com.ndadiscipline.tracker.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.model.DailyInspectionDetail
import com.ndadiscipline.tracker.domain.model.ReportPeriod
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.ui.components.CategoryPerformanceRow
import com.ndadiscipline.tracker.ui.components.DisciplineScoreChart
import com.ndadiscipline.tracker.ui.components.EmptyStateBox
import com.ndadiscipline.tracker.ui.components.MetricTile
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.components.assessmentColor
import com.ndadiscipline.tracker.ui.viewmodel.ReportsViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel,
    onOpenDailyReport: (Long) -> Unit
) {
    val context = LocalContext.current
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val summary by viewModel.reportSummary.collectAsStateWithLifecycle()
    val exportEvent by viewModel.exportEvent.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    LaunchedEffect(exportEvent) {
        val event = exportEvent ?: return@LaunchedEffect
        context.startActivity(Intent.createChooser(event.shareIntent, "Export Discipline Report"))
        viewModel.consumeExportEvent()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Discipline Reports",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Weekly and monthly analytics, trend charts, and offline exports",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Weekly / Monthly Period Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportPeriod.entries.forEachIndexed { index, period ->
                    SegmentedButton(
                        selected = selectedPeriod == period,
                        onClick = { viewModel.selectPeriod(period) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ReportPeriod.entries.size
                        )
                    ) {
                        Text(period.label)
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        val report = summary
        if (report == null) {
            item {
                EmptyStateBox(
                    title = "Preparing report",
                    description = "Loading local inspection database..."
                )
            }
        } else {
            // Core Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            label = "Average Score",
                            value = String.format(Locale.ENGLISH, "%.1f", report.averageScore),
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Highest Score",
                            value = String.format(Locale.ENGLISH, "%.1f", report.highestScore),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Lowest Score",
                            value = String.format(Locale.ENGLISH, "%.1f", report.lowestScore),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            label = "Current Streak",
                            value = "${report.currentStreak}d",
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Longest Streak",
                            value = "${report.longestStreak}d",
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Total Logged",
                            value = "${report.totalInspectionsInPeriod} / ${report.totalAllTimeInspections}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Score Trend Graph (Weekly Column Chart / Monthly Line Graph)
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = if (report.period == ReportPeriod.WEEKLY) {
                                "Weekly Score Graph"
                            } else {
                                "Monthly Score Graph"
                            },
                            subtitle = "${DateUtils.formatShortDate(report.startDate)} – ${DateUtils.formatShortDate(report.endDate)}"
                        )
                        DisciplineScoreChart(
                            period = report.period,
                            points = report.chartPoints
                        )
                    }
                }
            }

            // Category-Wise Performance
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = "Category-Wise Performance",
                            subtitle = "Aggregated across ${report.totalInspectionsInPeriod} inspection(s) in period"
                        )
                        if (report.totalInspectionsInPeriod == 0) {
                            EmptyStateBox(
                                title = "No category scores yet",
                                description = "Complete daily inspections to measure performance across all four domains."
                            )
                        } else {
                            report.categoryPerformance.forEach { cat ->
                                CategoryPerformanceRow(performance = cat)
                            }
                        }
                    }
                }
            }

            // PDF & CSV Export Actions
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeading(
                            title = "Export ${report.period.label} Report",
                            subtitle = "Generate offline PDF or CSV files and share or save locally"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.exportCurrentPeriodPdf() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                            OutlinedButton(
                                onClick = { viewModel.exportCurrentPeriodCsv() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.TableChart, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                        }
                    }
                }
            }

            // Historical Reports List
            item {
                SectionHeading(
                    title = "Historical Reports (${report.historicalInspections.size})",
                    subtitle = "Tap any date to view its complete Daily Inspection Report"
                )
            }

            if (report.historicalInspections.isEmpty()) {
                item {
                    EmptyStateBox(
                        title = "No historical inspections yet",
                        description = "Your completed daily inspections will appear here in chronological order."
                    )
                }
            } else {
                items(
                    items = report.historicalInspections,
                    key = { it.id }
                ) { record ->
                    HistoricalInspectionRow(
                        inspection = record,
                        onClick = { onOpenDailyReport(record.date.toEpochDay()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoricalInspectionRow(
    inspection: DailyInspectionDetail,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = DateUtils.formatShortDate(inspection.date),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${inspection.assessment.label} · Done ${inspection.completedCount}/${inspection.applicableCount} · N/A ${inspection.naCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = String.format(Locale.ENGLISH, "%.1f", inspection.score),
                    style = MaterialTheme.typography.titleLarge,
                    color = assessmentColor(inspection.assessment),
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "View details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
