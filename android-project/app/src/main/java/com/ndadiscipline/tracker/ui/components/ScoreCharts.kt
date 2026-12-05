package com.ndadiscipline.tracker.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ndadiscipline.tracker.domain.model.DailyScorePoint
import com.ndadiscipline.tracker.domain.model.ReportPeriod
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.FloatEntry
import com.patrykandpatrick.vico.core.entry.entryModelOf

/**
 * Renders Weekly (column chart) and Monthly (line trend chart) discipline score graphs
 * powered by Vico Compose M3 (1.15.0). Safely handles empty states without crashing.
 */
@Composable
fun DisciplineScoreChart(
    period: ReportPeriod,
    points: List<DailyScorePoint>,
    modifier: Modifier = Modifier
) {
    val inspectedCount = remember(points) { points.count { it.hasInspection } }

    if (points.isEmpty() || inspectedCount == 0) {
        EmptyStateBox(
            title = "No chart data recorded yet",
            description = "Submit at least one daily inspection in this period to populate the ${period.label.lowercase()} graph.",
            modifier = modifier
        )
        return
    }

    val entries = remember(points) {
        points.mapIndexed { index, point ->
            FloatEntry(
                x = index.toFloat(),
                y = (point.score ?: 0.0).toFloat()
            )
        }
    }
    val model = remember(entries) { entryModelOf(entries) }

    val bottomFormatter = remember(points, period) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            val idx = value.toInt()
            if (idx !in points.indices) {
                ""
            } else if (period == ReportPeriod.MONTHLY && idx % 5 != 0 && idx != points.lastIndex) {
                ""
            } else {
                points[idx].label
            }
        }
    }

    val startFormatter = remember {
        AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
            "${value.toInt()}%"
        }
    }

    val chartStyle = m3ChartStyle(
        axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        axisGuidelineColor = MaterialTheme.colorScheme.outlineVariant,
        axisLineColor = MaterialTheme.colorScheme.outline,
        entityColors = listOf(MaterialTheme.colorScheme.primary)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        ProvideChartStyle(chartStyle = chartStyle) {
            Chart(
                chart = if (period == ReportPeriod.WEEKLY) {
                    columnChart()
                } else {
                    lineChart()
                },
                model = model,
                startAxis = rememberStartAxis(
                    valueFormatter = startFormatter,
                    maxLabelCount = 5
                ),
                bottomAxis = rememberBottomAxis(
                    valueFormatter = bottomFormatter
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Scale: 0–100%  ·  Uninspected days appear at 0%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
