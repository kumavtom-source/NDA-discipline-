package com.ndadiscipline.tracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ndadiscipline.tracker.di.AppContainer
import com.ndadiscipline.tracker.ui.screens.CalendarScreen
import com.ndadiscipline.tracker.ui.screens.DailyReportScreen
import com.ndadiscipline.tracker.ui.screens.HomeScreen
import com.ndadiscipline.tracker.ui.screens.InspectScreen
import com.ndadiscipline.tracker.ui.screens.ReportsScreen
import com.ndadiscipline.tracker.ui.screens.SettingsScreen
import com.ndadiscipline.tracker.ui.viewmodel.AppViewModelFactory
import com.ndadiscipline.tracker.ui.viewmodel.CalendarViewModel
import com.ndadiscipline.tracker.ui.viewmodel.HomeViewModel
import com.ndadiscipline.tracker.ui.viewmodel.InspectionViewModel
import com.ndadiscipline.tracker.ui.viewmodel.ReportsViewModel
import com.ndadiscipline.tracker.ui.viewmodel.SettingsViewModel

@Composable
fun NdaDisciplineAppRoot(
    container: AppContainer
) {
    val navController = rememberNavController()
    val factory = AppViewModelFactory(container)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelTab = BottomNavTab.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    fun navigateToTab(tab: BottomNavTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTopLevelTab) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == tab.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavTab.HOME.route) {
                val homeViewModel: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateInspect = { navigateToTab(BottomNavTab.INSPECT) },
                    onNavigateCalendar = { navigateToTab(BottomNavTab.CALENDAR) },
                    onNavigateReports = { navigateToTab(BottomNavTab.REPORTS) },
                    onNavigateSettings = { navigateToTab(BottomNavTab.SETTINGS) },
                    onOpenDailyReport = { epochDay ->
                        navController.navigate(AppRoutes.dailyReport(epochDay))
                    }
                )
            }

            composable(BottomNavTab.INSPECT.route) {
                val inspectionViewModel: InspectionViewModel = viewModel(factory = factory)
                InspectScreen(
                    viewModel = inspectionViewModel,
                    onOpenDailyReport = { epochDay ->
                        navController.navigate(AppRoutes.dailyReport(epochDay))
                    }
                )
            }

            composable(BottomNavTab.CALENDAR.route) {
                val calendarViewModel: CalendarViewModel = viewModel(factory = factory)
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onOpenDailyReport = { epochDay ->
                        navController.navigate(AppRoutes.dailyReport(epochDay))
                    },
                    onNavigateInspect = { navigateToTab(BottomNavTab.INSPECT) }
                )
            }

            composable(BottomNavTab.REPORTS.route) {
                val reportsViewModel: ReportsViewModel = viewModel(factory = factory)
                ReportsScreen(
                    viewModel = reportsViewModel,
                    onOpenDailyReport = { epochDay ->
                        navController.navigate(AppRoutes.dailyReport(epochDay))
                    }
                )
            }

            composable(BottomNavTab.SETTINGS.route) {
                val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(viewModel = settingsViewModel)
            }

            composable(
                route = AppRoutes.DAILY_REPORT_PATTERN,
                arguments = listOf(
                    navArgument(AppRoutes.ARG_EPOCH_DAY) { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val epochDay = backStackEntry.arguments?.getLong(AppRoutes.ARG_EPOCH_DAY) ?: 0L
                val reportsViewModel: ReportsViewModel = viewModel(factory = factory)
                DailyReportScreen(
                    epochDay = epochDay,
                    reportsViewModel = reportsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
