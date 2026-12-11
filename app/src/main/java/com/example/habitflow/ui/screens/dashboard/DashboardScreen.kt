package com.example.habitflow.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.habitflow.ui.components.StatsCard
import com.example.habitflow.ui.components.WeeklyProgressChart
import com.example.habitflow.ui.theme.HabitBadgeColor
import com.example.habitflow.ui.theme.StreakFireColor
import com.example.habitflow.ui.theme.TaskBadgeColor
import java.util.Locale

/**
 * Dashboard Screen displaying statistics cards and weekly progress Canvas chart.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dashboard & Analytics",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Insights & streak performance",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Metric Cards Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val formattedRate = String.format(Locale.getDefault(), "%.1f%%", uiState.overallCompletionRate)
                    StatsCard(
                        title = "Completion Rate",
                        value = formattedRate,
                        subtitle = "Overall today",
                        icon = Icons.Default.PieChart,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    StatsCard(
                        title = "Total Trackers",
                        value = "${uiState.totalItems}",
                        subtitle = "${uiState.totalTasks} Tasks • ${uiState.totalHabits} Habits",
                        icon = Icons.Default.FormatListBulleted,
                        accentColor = TaskBadgeColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Metric Cards Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatsCard(
                        title = "Completed Today",
                        value = "${uiState.completedTodayCount}",
                        subtitle = "Out of ${uiState.totalItems} total items",
                        icon = Icons.Default.CheckCircle,
                        accentColor = HabitBadgeColor,
                        modifier = Modifier.weight(1f)
                    )

                    StatsCard(
                        title = "Best Active Streak",
                        value = "${uiState.bestActiveStreak} Days",
                        subtitle = "Current longest streak",
                        icon = Icons.Default.LocalFireDepartment,
                        accentColor = StreakFireColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Custom Compose Canvas Chart
                WeeklyProgressChart(
                    weeklyProgress = uiState.weeklyProgress
                )
            }
        }
    }
}
