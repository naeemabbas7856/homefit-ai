package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DashboardViewModel
import com.example.ui.screens.ExerciseLibraryScreen
import com.example.ui.screens.ExerciseLibraryViewModel
import com.example.ui.screens.DietScreen
import com.example.ui.screens.DietViewModel
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.CoachViewModel
import com.example.ui.screens.WorkoutScreen
import com.example.ui.screens.WorkoutViewModel
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.ElevatedBackground
import com.example.ui.theme.HomeFitTheme
import com.example.ui.theme.NeonGreenPrimary
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextSecondary

@Composable
fun AppContent() {
    val navController = rememberNavController()
    
    HomeFitTheme {
        Scaffold(
            bottomBar = {
                HomeFitBottomNavigation(navController = navController)
            },
            containerColor = PureBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun HomeFitBottomNavigation(navController: NavHostController) {
    val screens = listOf(
        Screen.Dashboard,
        Screen.Workout,
        Screen.Diet,
        Screen.Coach,
        Screen.Trackers,
        Screen.Profile
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    NavigationBar(
        containerColor = PureBlack,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.border(0.5.dp, ElevatedBackground, MaterialTheme.shapes.extraSmall)
    ) {
        screens.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title,
                        tint = if (selected) PureBlack else TextSecondary
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) NeonGreenPrimary else TextSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = NeonGreenPrimary,
                    selectedIconColor = PureBlack,
                    unselectedIconColor = TextSecondary
                ),
                modifier = Modifier.testTag("nav_item_${screen.route}")
            )
        }
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = hiltViewModel()
            DashboardScreen(viewModel = dashboardViewModel)
        }
        
        composable(Screen.Workout.route) {
            val workoutViewModel: WorkoutViewModel = hiltViewModel()
            WorkoutScreen(viewModel = workoutViewModel)
        }
        
        composable(Screen.Diet.route) {
            val dietViewModel: DietViewModel = hiltViewModel()
            DietScreen(viewModel = dietViewModel)
        }

        composable(Screen.Coach.route) {
            val coachViewModel: CoachViewModel = hiltViewModel()
            CoachScreen(viewModel = coachViewModel)
        }
        
        composable(Screen.Trackers.route) {
            PlaceholderScreen(
                title = "Analytical Trackers",
                subtitle = "Your weight progression chart (targeting 103 kg reduction), sleep charts, and offline water analytics logs are syncing locally."
            )
        }
        
        composable(Screen.Profile.route) {
            PlaceholderScreen(
                title = "Naeem's Profile HUD",
                subtitle = "Level progression (Level 4, 320/500 XP), customized body dimensions tracker, backup-restore files, and sound/haptic toggles are loading."
            )
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(NeonGreenPrimary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Screen.Workout.icon, // Generic icon indicator
                        contentDescription = "Feature Loading",
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
