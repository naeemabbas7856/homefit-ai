package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation destination configurations representing major screens in HomeFit AI.
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Workout : Screen("workout", "Workout", Icons.Default.FitnessCenter)
    object Diet : Screen("diet", "Diet", Icons.Default.Restaurant)
    object Coach : Screen("coach", "AI Coach", Icons.Default.Psychology)
    object Trackers : Screen("trackers", "Trackers", Icons.Default.Timeline)
    object Profile : Screen("profile", "Profile", Icons.Default.AccountCircle)
}
