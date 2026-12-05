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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.RuleEvaluation
import com.ndadiscipline.tracker.domain.model.RuleStatus
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.ui.components.ClockTamperBanner
import com.ndadiscipline.tracker.ui.components.DisciplineProgressBar
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.components.assessmentColor
import com.ndadiscipline.tracker.ui.theme.StatusCompletedGreen
import com.ndadiscipline.tracker.ui.theme.StatusFutureGrey
import com.ndadiscipline.tracker.ui.viewmodel.InspectionViewModel
import java.util.Locale

@Composable
fun InspectScreen(
    viewModel: InspectionViewModel,
    onOpenDailyReport: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddRuleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.lastSubmittedEpochDay) {
        val epochDay = state.lastSubmittedEpochDay
        if (epochDay != null) {
            viewModel.consumeNavigationSignal()
            onOpenDailyReport(epochDay)
        }
    }

    val evaluations = state.currentEvaluations()
    val liveScore = state.liveScore()
    val displayedCategories = if (state.selectedCategory != null) {
        listOf(state.selectedCategory!!)
    } else {
        DisciplineCategory.ordered()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Discipline Inspection",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DateUtils.formatFullDate(state.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!state.isLockedReadOnly) {
                    OutlinedButton(
                        onClick = { showAddRuleDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add custom rule"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rule")
                    }
                }
            }
        }

        // Clock Tamper Alert
        if (state.clockStatus.isTampered && !state.clockStatus.message.isNullOrBlank()) {
            item {
                ClockTamperBanner(message = state.clockStatus.message!!)
            }
        }

        // Locked Status Banner (when submitted today)
        if (state.isLockedReadOnly && state.submittedInspection != null) {
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Locked",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Inspection Submitted & Locked",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "One inspection per calendar day is enforced. Recorded on ${DateUtils.formatTimestamp(state.submittedInspection!!.submittedAtMillis)}. Edits made: ${state.submittedInspection!!.editCount}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenDailyReport(state.date.toEpochDay()) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Daily Report")
                            }
                            OutlinedButton(
                                onClick = { viewModel.beginEditingLockedInspection() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit (Audited)")
                            }
                        }
                    }
                }
            }
        }

        // Live Score Calculation Card
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (state.isLockedReadOnly) "Final Score" else "Live Score Preview",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${String.format(Locale.ENGLISH, "%.1f", liveScore.score)} / 100",
                                style = MaterialTheme.typography.headlineMedium,
                                color = assessmentColor(liveScore.assessment),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = liveScore.assessment.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = assessmentColor(liveScore.assessment),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Done ${liveScore.completedCount} · Missed ${liveScore.missedCount} · N/A ${liveScore.naCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DisciplineProgressBar(
                        progress = if (liveScore.applicableCount > 0) {
                            (liveScore.completedCount.toFloat() / liveScore.applicableCount.toFloat())
                        } else {
                            0f
                        },
                        accentColor = assessmentColor(liveScore.assessment)
                    )
                    Text(
                        text = "Manual verification only. N/A items are excluded from the denominator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Category Filter Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { viewModel.selectCategoryFilter(null) },
                        label = { Text("All (${evaluations.size})") }
                    )
                }
                items(DisciplineCategory.ordered()) { category ->
                    val count = evaluations.count { it.category == category }
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { viewModel.selectCategoryFilter(category) },
                        label = { Text("${category.code}. ${category.shortName} ($count)") }
                    )
                }
            }
        }

        // Rules Grouped by Discipline Category
        displayedCategories.forEach { category ->
            val categoryRules = evaluations.filter { it.category == category }
            if (categoryRules.isNotEmpty()) {
                item(key = "header_${category.name}") {
                    val catPerf = liveScore.categoryBreakdown.firstOrNull { it.category == category }
                    SectionHeading(
                        title = "${category.code}. ${category.displayName.uppercase(Locale.ENGLISH)}",
                        subtitle = catPerf?.let {
                            "Completed ${it.completedCount}/${it.applicableCount} applicable · N/A ${it.naCount}"
                        }
                    )
                }

                items(
                    items = categoryRules,
                    key = { "${category.name}_${it.ruleId}" }
                ) { eval ->
                    InspectionRuleRow(
                        evaluation = eval,
                        readOnly = state.isLockedReadOnly,
                        onToggleCompleted = { viewModel.toggleRuleCompleted(eval.ruleId) },
                        onToggleNa = { viewModel.toggleRuleNotApplicable(eval.ruleId) }
                    )
                }
            }
        }

        // Personal Notes & Tomorrow's Improvement Points
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading(
                        title = "After-Action Reflection",
                        subtitle = "Recorded in your Daily Report and historical exports"
                    )
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { viewModel.updateNotes(it) },
                        label = { Text("Personal Notes") },
                        placeholder = { Text("Key observations on today's conduct and execution...") },
                        enabled = !state.isLockedReadOnly,
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.improvementPoints,
                        onValueChange = { viewModel.updateImprovementPoints(it) },
                        label = { Text("Improvement Points for Tomorrow") },
                        placeholder = { Text("Specific corrective actions for missed standards...") },
                        enabled = !state.isLockedReadOnly,
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Required correction reason when unlocking & editing a submitted day
                    if (state.isEditingLocked) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        OutlinedTextField(
                            value = state.correctionReason,
                            onValueChange = { viewModel.updateCorrectionReason(it) },
                            label = { Text("Correction Reason (Required for Audit Log)") },
                            placeholder = { Text("Explain why this locked inspection is being corrected...") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Feedback Banner
        if (!state.feedbackMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.feedbackMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Submit / Save Correction Actions
        if (!state.isLockedReadOnly) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.submitOrSaveCorrection() },
                        enabled = !state.isSubmitting && !state.clockStatus.isTampered,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = if (state.isEditingLocked) {
                                "Save Correction & Re-Lock Inspection"
                            } else {
                                "Submit & Lock Today's Inspection"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (state.isEditingLocked) {
                        OutlinedButton(
                            onClick = { viewModel.cancelEditingLockedInspection() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel Edit")
                        }
                    }
                }
            }
        }

        // Audit Correction History preview if edits exist
        val history = state.submittedInspection?.correctionHistory.orEmpty()
        if (history.isNotEmpty()) {
            item {
                TacticalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(
                            title = "Correction History (${history.size})",
                            subtitle = "Permanent log of post-submission adjustments"
                        )
                        history.forEach { entry ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "${DateUtils.formatTimestamp(entry.editedAtMillis)}  ·  Score ${String.format(Locale.ENGLISH, "%.1f", entry.previousScore)} → ${String.format(Locale.ENGLISH, "%.1f", entry.newScore)} (${entry.changedRulesCount} rules changed)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Reason: ${entry.reason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddRuleDialog) {
        AddRuleDialog(
            initialCategory = state.selectedCategory ?: DisciplineCategory.PERSONAL_CONDUCT,
            onDismiss = { showAddRuleDialog = false },
            onConfirm = { category, title ->
                viewModel.addCustomRule(category, title)
                showAddRuleDialog = false
            }
        )
    }
}

@Composable
private fun InspectionRuleRow(
    evaluation: RuleEvaluation,
    readOnly: Boolean,
    onToggleCompleted: () -> Unit,
    onToggleNa: () -> Unit
) {
    val isCompleted = evaluation.status == RuleStatus.COMPLETED
    val isNa = evaluation.status == RuleStatus.NOT_APPLICABLE

    val borderColor = when (evaluation.status) {
        RuleStatus.COMPLETED -> StatusCompletedGreen.copy(alpha = 0.7f)
        RuleStatus.NOT_APPLICABLE -> StatusFutureGrey.copy(alpha = 0.6f)
        RuleStatus.INCOMPLETE -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { if (!readOnly) onToggleCompleted() },
                enabled = !readOnly && !isNa,
                colors = CheckboxDefaults.colors(
                    checkedColor = StatusCompletedGreen,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = evaluation.ruleTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isNa) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = when (evaluation.status) {
                        RuleStatus.COMPLETED -> "Completed"
                        RuleStatus.INCOMPLETE -> "Incomplete"
                        RuleStatus.NOT_APPLICABLE -> "Excluded (N/A)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (evaluation.status) {
                        RuleStatus.COMPLETED -> StatusCompletedGreen
                        RuleStatus.NOT_APPLICABLE -> StatusFutureGrey
                        RuleStatus.INCOMPLETE -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            OutlinedButton(
                onClick = onToggleNa,
                enabled = !readOnly,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                border = BorderStroke(
                    1.dp,
                    if (isNa) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isNa) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (isNa) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Text(
                    text = "N/A",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AddRuleDialog(
    initialCategory: DisciplineCategory,
    onDismiss: () -> Unit,
    onConfirm: (DisciplineCategory, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Discipline Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DisciplineCategory.ordered().forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text("${category.code}. ${category.displayName}") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Rule Description") },
                    placeholder = { Text("e.g., Complete 5 km timed run before 06:30.") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCategory, title) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("Add Rule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
