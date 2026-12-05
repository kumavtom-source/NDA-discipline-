package com.ndadiscipline.tracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.ui.components.CategoryPerformanceRow
import com.ndadiscipline.tracker.ui.components.EmptyStateBox
import com.ndadiscipline.tracker.ui.components.MetricTile
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.components.assessmentColor
import com.ndadiscipline.tracker.ui.theme.StatusCompletedGreen
import com.ndadiscipline.tracker.ui.theme.StatusFutureGrey
import com.ndadiscipline.tracker.ui.theme.StatusMissedRed
import com.ndadiscipline.tracker.ui.viewmodel.ReportsViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportScreen(
    epochDay: Long,
    reportsViewModel: ReportsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val detailFlow = remember(epochDay) { reportsViewModel.observeDailyReport(epochDay) }
    val detail by detailFlow.collectAsStateWithLifecycle(initialValue = null)
    val exportEvent by reportsViewModel.exportEvent.collectAsStateWithLifecycle()

    LaunchedEffect(exportEvent) {
        val event = exportEvent ?: return@LaunchedEffect
        context.startActivity(android.content.Intent.createChooser(event.shareIntent, "Share Daily Report"))
        reportsViewModel.consumeExportEvent()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Discipline Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        val inspection = detail
        if (inspection == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyStateBox(
                    title = "No inspection report found",
                    description = "No submitted discipline inspection exists for the selected date."
                )
            }
            return@Scaffold
        }

        val completedRules = inspection.entries.filter { it.status == RuleStatus.COMPLETED }
        val missedRules = inspection.entries.filter { it.status == RuleStatus.INCOMPLETE }
        val naRules = inspection.entries.filter { it.status == RuleStatus.NOT_APPLICABLE }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Final Score Summary
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = DateUtils.formatFullDate(inspection.date),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = String.format(Locale.ENGLISH, "%.1f", inspection.score),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = assessmentColor(inspection.assessment),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = " / 100",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                            Text(
                                text = inspection.assessment.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = assessmentColor(inspection.assessment),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Submitted ${DateUtils.formatTimestamp(inspection.submittedAtMillis)}" +
                                if (inspection.editCount > 0) " · Edited ${inspection.editCount} time(s)" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTile(
                                label = "Completed",
                                value = "${inspection.completedCount}",
                                valueColor = StatusCompletedGreen,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "Missed",
                                value = "${inspection.missedCount}",
                                valueColor = StatusMissedRed,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = "N/A",
                                value = "${inspection.naCount}",
                                valueColor = StatusFutureGrey,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { reportsViewModel.exportDailyPdf(inspection) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                            OutlinedButton(
                                onClick = { reportsViewModel.exportDailyCsv(inspection) },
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

            // Category-Wise Performance
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = "Category-Wise Performance",
                            subtitle = "Calculated over applicable rules per discipline domain"
                        )
                        inspection.categoryBreakdown.forEach { cat ->
                            CategoryPerformanceRow(performance = cat)
                        }
                    }
                }
            }

            // Personal Notes & Tomorrow's Improvements
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeading(title = "Notes & Corrective Plan")
                        Text(
                            text = "Personal Notes",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = inspection.notes.ifBlank { "No personal notes recorded for this date." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "Improvement Points for Tomorrow",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = inspection.improvementPoints.ifBlank { "No improvement points recorded for this date." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Missed Rules
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(
                            title = "Missed Rules (${missedRules.size})",
                            subtitle = "Applicable rules left incomplete"
                        )
                        if (missedRules.isEmpty()) {
                            Text(
                                text = "Zero missed rules. All applicable standards were met.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusCompletedGreen
                            )
                        } else {
                            missedRules.forEach { rule ->
                                Text(
                                    text = "• [${rule.category.shortName}] ${rule.ruleTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Completed Rules
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(
                            title = "Completed Rules (${completedRules.size})",
                            subtitle = "Standards upheld on this date"
                        )
                        if (completedRules.isEmpty()) {
                            Text(
                                text = "No rules marked completed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            completedRules.forEach { rule ->
                                Text(
                                    text = "• [${rule.category.shortName}] ${rule.ruleTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // N/A Rules
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(
                            title = "Not Applicable Rules (${naRules.size})",
                            subtitle = "Excluded from score denominator"
                        )
                        if (naRules.isEmpty()) {
                            Text(
                                text = "No rules were marked N/A.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            naRules.forEach { rule ->
                                Text(
                                    text = "• [${rule.category.shortName}] ${rule.ruleTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Correction Audit History
            if (inspection.correctionHistory.isNotEmpty()) {
                item {
                    TacticalCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeading(
                                title = "Correction Audit History",
                                subtitle = "Post-submission revisions recorded with reason"
                            )
                            inspection.correctionHistory.forEach { record ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    text = "${DateUtils.formatTimestamp(record.editedAtMillis)} · ${String.format(Locale.ENGLISH, "%.1f", record.previousScore)} → ${String.format(Locale.ENGLISH, "%.1f", record.newScore)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Changed rules: ${record.changedRulesCount} · Reason: ${record.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
