package com.ndadiscipline.tracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "HOME", Icons.Outlined.Home),
    INSPECT("inspect", "INSPECT", Icons.Outlined.Checklist),
    CALENDAR("calendar", "CALENDAR", Icons.Outlined.CalendarMonth),
    REPORTS("reports", "REPORTS", Icons.Outlined.Assessment),
    SETTINGS("settings", "SETTINGS", Icons.Outlined.Settings)
}

object AppRoutes {
    const val DAILY_REPORT_PATTERN = "daily_report/{epochDay}"
    const val ARG_EPOCH_DAY = "epochDay"

    fun dailyReport(epochDay: Long): String = "daily_report/$epochDay"
}
