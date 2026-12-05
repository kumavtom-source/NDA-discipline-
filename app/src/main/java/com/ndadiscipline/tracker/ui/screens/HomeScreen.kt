package com.ndadiscipline.tracker.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.ui.components.CategoryPerformanceRow
import com.ndadiscipline.tracker.ui.components.ClockTamperBanner
import com.ndadiscipline.tracker.ui.components.DisciplineProgressBar
import com.ndadiscipline.tracker.ui.components.MetricTile
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.ShieldLogo
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.components.assessmentColor
import com.ndadiscipline.tracker.ui.viewmodel.HomeViewModel
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateInspect: () -> Unit,
    onNavigateCalendar: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenDailyReport: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshClockIntegrity()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header with original shield emblem & current date
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShieldLogo(size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NDA Discipline Tracker",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DateUtils.formatFullDate(state.today),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Anti-clock-tampering warning (if triggered)
        if (state.clockStatus.isTampered && !state.clockStatus.message.isNullOrBlank()) {
            item {
                ClockTamperBanner(message = state.clockStatus.message!!)
            }
        }

        // Today's Discipline Score Card
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Today's Discipline Score",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = if (state.todayInspection != null) {
                                        String.format(Locale.ENGLISH, "%.1f", state.todayScore)
                                    } else {
                                        "0"
                                    },
                                    style = MaterialTheme.typography.displaySmall,
                                    color = assessmentColor(state.todayAssessment),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = " / 100",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = state.todayAssessment.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = assessmentColor(state.todayAssessment),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (state.todayInspection != null) {
                                    "Submitted & Locked"
                                } else {
                                    "Pending Inspection"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Daily rules progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Completed Rules Today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${state.todayCompletedRules} / ${state.todayApplicableRules}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DisciplineProgressBar(
                            progress = state.dailyProgressFraction,
                            accentColor = assessmentColor(state.todayAssessment)
                        )
                    }

                    Text(
                        text = state.todayAssessment.guidance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateInspect,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Checklist,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.todayInspection == null) {
                                    "Start Inspection"
                                } else {
                                    "Review / Edit"
                                }
                            )
                        }

                        if (state.todayInspection != null) {
                            OutlinedButton(
                                onClick = { onOpenDailyReport(state.today.toEpochDay()) },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Daily Report")
                            }
                        }
                    }
                }
            }
        }

        // Streak & Total Inspections KPI Grid (starts strictly at zero for new users)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Current Streak",
                    value = "${state.streakSummary.currentStreak}d",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Longest Streak",
                    value = "${state.streakSummary.longestStreak}d",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Inspections",
                    value = "${state.streakSummary.totalInspections}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Category Breakdown (only shown once today is inspected)
        state.todayInspection?.let { inspection ->
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading(
                            title = "Today's Category Standing",
                            subtitle = "N/A rules excluded from category denominators"
                        )
                        inspection.categoryBreakdown.forEach { cat ->
                            CategoryPerformanceRow(performance = cat)
                        }
                    }
                }
            }
        }

        // Quick Access to All Sections
        item {
            SectionHeading(
                title = "Quick Access",
                subtitle = "Navigate directly to inspection, calendar, analytics, or rule management"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAccessTile(
                        title = "Daily Inspection",
                        subtitle = "${state.totalActiveRules} active rules",
                        icon = Icons.Outlined.Checklist,
                        onClick = onNavigateInspect,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = "Calendar Log",
                        subtitle = "History & missed days",
                        icon = Icons.Outlined.CalendarMonth,
                        onClick = onNavigateCalendar,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAccessTile(
                        title = "Reports & Export",
                        subtitle = "Weekly, monthly, PDF/CSV",
                        icon = Icons.Outlined.Assessment,
                        onClick = onNavigateReports,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = "Rules & Settings",
                        subtitle = "Custom rules & reminders",
                        icon = Icons.Outlined.Settings,
                        onClick = onNavigateSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
