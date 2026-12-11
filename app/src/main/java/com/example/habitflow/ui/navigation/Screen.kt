package com.example.habitflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed class defining all navigation destinations in HabitFlow.
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.BarChart)
    object AddEdit : Screen("add_edit?taskId={taskId}", "Add/Edit") {
        fun createRoute(taskId: Long? = null): String {
            return if (taskId != null && taskId > 0L) "add_edit?taskId=$taskId" else "add_edit"
        }
    }
}
