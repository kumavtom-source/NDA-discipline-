package com.ndadiscipline.tracker.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ndadiscipline.tracker.BuildConfig
import com.ndadiscipline.tracker.domain.model.AppThemeMode
import com.ndadiscipline.tracker.domain.model.DisciplineCategory
import com.ndadiscipline.tracker.domain.model.DisciplineRule
import com.ndadiscipline.tracker.domain.util.DateUtils
import com.ndadiscipline.tracker.notifications.NotificationHelper
import com.ndadiscipline.tracker.ui.components.SectionHeading
import com.ndadiscipline.tracker.ui.components.TacticalCard
import com.ndadiscipline.tracker.ui.viewmodel.SettingsViewModel

private enum class ActiveTimePickerTarget {
    MORNING, EVENING, MISSED
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val exportIntent by viewModel.exportIntent.collectAsStateWithLifecycle()

    var selectedRuleCategory by remember { mutableStateOf(DisciplineCategory.PERSONAL_CONDUCT) }
    var showAddRuleDialog by remember { mutableStateOf(false) }
    var ruleToEdit by remember { mutableStateOf<DisciplineRule?>(null) }
    var ruleToDelete by remember { mutableStateOf<DisciplineRule?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetConfirmationText by remember { mutableStateOf("") }
    var activeTimePicker by remember { mutableStateOf<ActiveTimePickerTarget?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.updateReminderSettings(
                state.reminderSettings.copy(notificationsEnabled = true)
            )
        }
    }

    LaunchedEffect(exportIntent) {
        val intent = exportIntent ?: return@LaunchedEffect
        context.startActivity(Intent.createChooser(intent, "Export Discipline Data"))
        viewModel.consumeExportIntent()
    }

    val filteredRules = remember(state.activeRules, selectedRuleCategory) {
        state.activeRules.filter { it.category == selectedRuleCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings & Rules",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Manage discipline standards, reminders, theme, and offline backups",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.clearStatusMessage() }) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        // 1. Custom & Standard Rules Manager
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeading(
                            title = "Discipline Rules (${state.activeRules.size})",
                            subtitle = "Add custom rules, edit wording, or delete rules",
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { showAddRuleDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DisciplineCategory.ordered()) { category ->
                            FilterChip(
                                selected = selectedRuleCategory == category,
                                onClick = { selectedRuleCategory = category },
                                label = { Text("${category.code}. ${category.shortName}") }
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        filteredRules.forEach { rule ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (rule.isCustom) {
                                            Text(
                                                text = "Custom rule",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { ruleToEdit = rule }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit rule",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { ruleToDelete = rule }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete rule",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Notification Reminders
        item {
            val reminders = state.reminderSettings
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeading(
                            title = "Discipline Reminders",
                            subtitle = "Optional local notifications (can be turned off anytime)",
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = reminders.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.updateReminderSettings(
                                        reminders.copy(notificationsEnabled = enabled)
                                    )
                                }
                            }
                        )
                    }

                    if (reminders.notificationsEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        ReminderScheduleRow(
                            title = "Morning Target Review",
                            timeText = DateUtils.formatTime24h(reminders.morningHour, reminders.morningMinute),
                            enabled = reminders.morningEnabled,
                            onToggle = {
                                viewModel.updateReminderSettings(reminders.copy(morningEnabled = it))
                            },
                            onPickTime = { activeTimePicker = ActiveTimePickerTarget.MORNING }
                        )

                        ReminderScheduleRow(
                            title = "Evening Inspection Reminder",
                            timeText = DateUtils.formatTime24h(reminders.eveningHour, reminders.eveningMinute),
                            enabled = reminders.eveningEnabled,
                            onToggle = {
                                viewModel.updateReminderSettings(reminders.copy(eveningEnabled = it))
                            },
                            onPickTime = { activeTimePicker = ActiveTimePickerTarget.EVENING }
                        )

                        ReminderScheduleRow(
                            title = "Missed Inspection Alert",
                            timeText = DateUtils.formatTime24h(reminders.missedHour, reminders.missedMinute),
                            enabled = reminders.missedEnabled,
                            onToggle = {
                                viewModel.updateReminderSettings(reminders.copy(missedEnabled = it))
                            },
                            onPickTime = { activeTimePicker = ActiveTimePickerTarget.MISSED }
                        )
                    }
                }
            }
        }

        // 3. Appearance / Theme Settings
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeading(
                        title = "Theme Settings",
                        subtitle = "Select visual contrast mode"
                    )
                    AppThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) }
                            )
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Data Export & Reset
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = "Data Export & Reset",
                        subtitle = "All records are stored locally on your device (${state.totalInspections} inspections)"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.exportAllDataCsv() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.TableChart, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("All Data CSV")
                        }
                        OutlinedButton(
                            onClick = { viewModel.exportMonthlySummaryPdf() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Monthly PDF")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedButton(
                        onClick = {
                            resetConfirmationText = ""
                            showResetDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Text("Reset All Data", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 5. App Version & Independent Information
        item {
            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeading(title = "Application Information")
                    Text(
                        text = "NDA Discipline Tracker · Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Package: com.ndadiscipline.tracker · Offline-first · No account · No ads",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Independent self-discipline tool designed for personal routine tracking. Not affiliated with or endorsed by the Indian Army, National Defence Academy, or any government body.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Add Custom Rule Dialog
    if (showAddRuleDialog) {
        AddRuleDialog(
            initialCategory = selectedRuleCategory,
            onDismiss = { showAddRuleDialog = false },
            onConfirm = { category, title ->
                viewModel.addCustomRule(category, title)
                showAddRuleDialog = false
            }
        )
    }

    // Edit Rule Dialog
    ruleToEdit?.let { editing ->
        EditRuleDialog(
            rule = editing,
            onDismiss = { ruleToEdit = null },
            onConfirm = { category, newTitle ->
                viewModel.editRule(editing.id, category, newTitle)
                ruleToEdit = null
            }
        )
    }

    // Delete Rule Confirmation
    ruleToDelete?.let { deleting ->
        AlertDialog(
            onDismissRequest = { ruleToDelete = null },
            title = { Text("Delete Rule?") },
            text = {
                Text(
                    "Remove \"${deleting.title}\" from future inspections? Historical daily reports remain preserved."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRule(deleting.id)
                        ruleToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { ruleToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset All Data Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Discipline Data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "This permanently deletes all submitted inspections, streaks, notes, and custom rules, and restores the 34 default rules. Type RESET to confirm."
                    )
                    OutlinedTextField(
                        value = resetConfirmationText,
                        onValueChange = { resetConfirmationText = it },
                        label = { Text("Type RESET") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetDialog = false
                    },
                    enabled = resetConfirmationText.trim().equals("RESET", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Erase Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reminder Time Picker Dialog
    activeTimePicker?.let { target ->
        val reminders = state.reminderSettings
        val (initHour, initMinute) = when (target) {
            ActiveTimePickerTarget.MORNING -> reminders.morningHour to reminders.morningMinute
            ActiveTimePickerTarget.EVENING -> reminders.eveningHour to reminders.eveningMinute
            ActiveTimePickerTarget.MISSED -> reminders.missedHour to reminders.missedMinute
        }
        ReminderTimePickerDialog(
            initialHour = initHour,
            initialMinute = initMinute,
            onDismiss = { activeTimePicker = null },
            onConfirm = { hour, minute ->
                val updated = when (target) {
                    ActiveTimePickerTarget.MORNING -> reminders.copy(morningHour = hour, morningMinute = minute)
                    ActiveTimePickerTarget.EVENING -> reminders.copy(eveningHour = hour, eveningMinute = minute)
                    ActiveTimePickerTarget.MISSED -> reminders.copy(missedHour = hour, missedMinute = minute)
                }
                viewModel.updateReminderSettings(updated)
                activeTimePicker = null
            }
        )
    }
}

@Composable
private fun ReminderScheduleRow(
    title: String,
    timeText: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = onPickTime,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(timeText)
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun EditRuleDialog(
    rule: DisciplineRule,
    onDismiss: () -> Unit,
    onConfirm: (DisciplineCategory, String) -> Unit
) {
    var category by remember { mutableStateOf(rule.category) }
    var title by remember { mutableStateOf(rule.title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Discipline Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DisciplineCategory.ordered().forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text("${item.code}. ${item.displayName}") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Rule Description") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(category, title) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val pickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Reminder Time") },
        text = {
            TimePicker(state = pickerState)
        },
        confirmButton = {
            Button(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) {
                Text("Set Time")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
