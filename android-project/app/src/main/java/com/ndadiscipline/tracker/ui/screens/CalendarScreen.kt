package com.ndadiscipline.tracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.ui.components.CategoryPerformanceRow
import com.ndadiscipline.tracker.ui.components.MetricTile
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.components.assessmentColor
import com.ndadiscipline.tracker.ui.theme.StatusCompletedGreen
import com.ndadiscipline.tracker.ui.theme.StatusCompletedSurface
import com.ndadiscipline.tracker.ui.theme.StatusFutureGrey
import com.ndadiscipline.tracker.ui.theme.StatusMissedRed
import com.ndadiscipline.tracker.ui.theme.StatusMissedSurface
import com.ndadiscipline.tracker.ui.viewmodel.CalendarDayState
import com.ndadiscipline.tracker.ui.viewmodel.CalendarViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onOpenDailyReport: (Long) -> Unit,
    onNavigateInspect: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val firstDayOfMonth = state.displayedMonth.atDay(1)
    val daysInMonth = state.displayedMonth.lengthOfMonth()
    // Monday = 0 .. Sunday = 6
    val leadingEmptySlots = (firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val totalCells = ((leadingEmptySlots + daysInMonth + 6) / 7) * 7
    val rows = totalCells / 7

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Inspection Calendar",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select any date to inspect its recorded score",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.jumpToToday() },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Today")
                }
            }
        }

        // Streak counters header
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
                    label = "Total Logged",
                    value = "${state.streakSummary.totalInspections}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Monthly Interactive Grid Card
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Month navigation header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.previousMonth() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "Previous month"
                            )
                        }
                        Text(
                            text = DateUtils.formatMonthYear(state.displayedMonth),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Next month"
                            )
                        }
                    }

                    // Day-of-week header row
                    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calendar cells
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = row * 7 + col
                                    val dayNumber = cellIndex - leadingEmptySlots + 1
                                    if (dayNumber in 1..daysInMonth) {
                                        val date = state.displayedMonth.atDay(dayNumber)
                                        val dayState = state.stateForDate(date)
                                        val isSelected = date == state.selectedDate
                                        CalendarDayCell(
                                            dayNumber = dayNumber,
                                            dayState = dayState,
                                            isSelected = isSelected,
                                            onClick = { viewModel.selectDate(date) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Legend (Color + Explicit Text)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CalendarLegendItem(color = StatusCompletedGreen, label = "Completed")
                        CalendarLegendItem(color = StatusMissedRed, label = "Missed")
                        CalendarLegendItem(color = StatusFutureGrey, label = "Future")
                    }
                }
            }
        }

        // Selected Date Inspection Details
        item {
            val selectedDate = state.selectedDate
            val inspection = state.selectedInspection
            val selectedDayState = state.stateForDate(selectedDate)

            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = DateUtils.formatFullDate(selectedDate),
                        subtitle = when (selectedDayState) {
                            CalendarDayState.COMPLETED -> "Completed inspection recorded"
                            CalendarDayState.MISSED -> "Missed inspection (streak reset)"
                            CalendarDayState.FUTURE -> "Future calendar date"
                            CalendarDayState.TODAY_PENDING -> "Today's inspection not yet submitted"
                            CalendarDayState.BEFORE_TRACKING -> "Before tracking start date"
                        }
                    )

                    if (inspection != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "${String.format(Locale.ENGLISH, "%.1f", inspection.score)} / 100",
                                style = MaterialTheme.typography.headlineMedium,
                                color = assessmentColor(inspection.assessment),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = inspection.assessment.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = assessmentColor(inspection.assessment),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Completed: ${inspection.completedCount} · Missed: ${inspection.missedCount} · N/A: ${inspection.naCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        inspection.categoryBreakdown.forEach { cat ->
                            CategoryPerformanceRow(performance = cat)
                        }

                        Button(
                            onClick = { onOpenDailyReport(selectedDate.toEpochDay()) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Full Daily Report")
                        }
                    } else if (selectedDate == state.today) {
                        Text(
                            text = "You have not submitted today's inspection yet. Complete it before midnight to keep your streak alive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onNavigateInspect,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Start Today's Inspection")
                        }
                    } else {
                        Text(
                            text = when (selectedDayState) {
                                CalendarDayState.FUTURE -> "Inspections cannot be logged for future dates."
                                CalendarDayState.MISSED -> "No inspection was submitted on this day. Past missed dates cannot be backdated."
                                else -> "No inspection record exists for this date."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    dayState: CalendarDayState,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (dayState) {
        CalendarDayState.COMPLETED -> StatusCompletedSurface
        CalendarDayState.MISSED -> StatusMissedSurface
        CalendarDayState.FUTURE -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
        CalendarDayState.TODAY_PENDING -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        CalendarDayState.BEFORE_TRACKING -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
    }

    val textColor = when (dayState) {
        CalendarDayState.COMPLETED -> StatusCompletedGreen
        CalendarDayState.MISSED -> StatusMissedRed
        CalendarDayState.FUTURE -> StatusFutureGrey
        CalendarDayState.TODAY_PENDING -> MaterialTheme.colorScheme.onSurface
        CalendarDayState.BEFORE_TRACKING -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    val borderStroke = when {
        isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        dayState == CalendarDayState.COMPLETED -> BorderStroke(1.dp, StatusCompletedGreen.copy(alpha = 0.6f))
        dayState == CalendarDayState.MISSED -> BorderStroke(1.dp, StatusMissedRed.copy(alpha = 0.55f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = borderStroke
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = if (isSelected || dayState == CalendarDayState.COMPLETED) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
            )
        }
    }
}

@Composable
private fun CalendarLegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
