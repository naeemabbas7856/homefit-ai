package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.utils.UnitConverter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Dialog state for Quick Logging
    var showWeightDialog by remember { mutableStateOf(false) }
    var showMealDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    // Handle single-shot side effects
    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DashboardUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NeonGreenPrimary.copy(alpha = 0.15f))
                                .border(1.dp, NeonGreenPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.OfflineBolt,
                                contentDescription = "HomeFit AI",
                                tint = NeonGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "HomeFit AI",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // Daily Streak Indicator Action
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardBackground)
                            .border(0.5.dp, GlassWhite, RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.handleEvent(DashboardUiEvent.ClaimStreakReward)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .minimumInteractiveComponentSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Active Streak",
                                tint = StatusWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.currentStreak} 🔥",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = StatusWarning
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureBlack,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = PureBlack,
        modifier = modifier.testTag("dashboard_root")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Section 1: User Profile Header + Level progress
            item {
                UserProfileCard(state = state)
            }

            // Section 2: Quick Actions HUD
            item {
                QuickActionsHub(
                    onLogWeightClick = { showWeightDialog = true },
                    onLogMealClick = { showMealDialog = true },
                    onLogSleepClick = { showSleepDialog = true },
                    onLogWaterClick = { viewModel.handleEvent(DashboardUiEvent.AddWaterGlass) }
                )
            }

            // Section 3: Today's Target Core Workout Launcher & Progress Rings
            item {
                WorkoutWithProgressSection(
                    state = state,
                    onComplete = { viewModel.handleEvent(DashboardUiEvent.CompleteTodayWorkout) }
                )
            }

            // Section 4: AI Coach Recommendation Card & Motivational Quote
            item {
                CoachAndQuoteSection(
                    state = state,
                    onRefresh = { viewModel.handleEvent(DashboardUiEvent.RefreshCoachTip) }
                )
            }

            // Section 5: Weight Tracker & Weekly Weight Canvas Chart
            item {
                WeightTrackerWithChartSection(
                    state = state,
                    onUpdateWeight = { showWeightDialog = true }
                )
            }

            // Section 6: BMI & Body Fat Metric Cards
            item {
                BodyCompositionSection(state = state)
            }

            // Section 7: Nutrition, Calories & Protein Cockpit
            item {
                NutritionCockpitSection(
                    state = state,
                    onAddMeal = { showMealDialog = true }
                )
            }

            // Section 8: Core Trackers Grid (Hydration, Sleep, Habit Progress)
            item {
                CoreTrackersSection(
                    state = state,
                    onAddWater = { viewModel.handleEvent(DashboardUiEvent.AddWaterGlass) },
                    onToggleHabit = { viewModel.handleEvent(DashboardUiEvent.ToggleHabit) },
                    onSleepAdjust = { showSleepDialog = true }
                )
            }

            // Section 9: Gamification Active Challenge
            item {
                ActiveChallengeWidget(state = state)
            }

            // Section 10: Recent Workout History Timeline
            item {
                RecentWorkoutHistorySection(state = state)
            }
        }
    }

    // --- Interactive Dialogue Components for Quick Logging ---

    if (showWeightDialog) {
        var weightInput by remember { mutableStateOf(state.currentWeightKg.toString()) }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            containerColor = CardBackground,
            title = {
                Text("Update Current Weight", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "Track your fat loss progress. Current: ${state.currentWeightKg} kg",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight (kg)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreenPrimary,
                            unfocusedBorderColor = TextSecondary,
                            focusedLabelColor = NeonGreenPrimary,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = weightInput.toDoubleOrNull()
                        if (parsed != null && parsed > 30.0) {
                            viewModel.handleEvent(DashboardUiEvent.LogWeight(parsed))
                            showWeightDialog = false
                        } else {
                            Toast.makeText(context, "Please enter a valid weight in kg", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showMealDialog) {
        var kcalInput by remember { mutableStateOf("500") }
        var proteinInput by remember { mutableStateOf("25") }
        AlertDialog(
            onDismissRequest = { showMealDialog = false },
            containerColor = CardBackground,
            title = {
                Text("Log Pakistani Meal", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "Log macro stats for local foods (e.g. Chapati, Egg, Chicken, Daal).",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = kcalInput,
                        onValueChange = { kcalInput = it },
                        label = { Text("Calories (kcal)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreenPrimary,
                            unfocusedBorderColor = TextSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = proteinInput,
                        onValueChange = { proteinInput = it },
                        label = { Text("Protein (grams)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreenPrimary,
                            unfocusedBorderColor = TextSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val kcal = kcalInput.toIntOrNull()
                        val protein = proteinInput.toIntOrNull()
                        if (kcal != null && protein != null) {
                            viewModel.handleEvent(DashboardUiEvent.LogMeal(kcal, protein))
                            showMealDialog = false
                        } else {
                            Toast.makeText(context, "Please enter valid numeric values", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack)
                ) {
                    Text("Log Meal", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMealDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showSleepDialog) {
        var hoursInput by remember { mutableStateOf(state.sleepDurationHours.toString()) }
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            containerColor = CardBackground,
            title = {
                Text("Log Sleep Duration", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "Record your deep recovery hours. Ideal goal is 7-8 hours.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = hoursInput,
                        onValueChange = { hoursInput = it },
                        label = { Text("Duration (hours)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreenPrimary,
                            unfocusedBorderColor = TextSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hours = hoursInput.toDoubleOrNull()
                        if (hours != null && hours > 0 && hours <= 24) {
                            viewModel.handleEvent(DashboardUiEvent.LogSleep(hours))
                            showSleepDialog = false
                        } else {
                            Toast.makeText(context, "Enter a valid duration (0-24 hours)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack)
                ) {
                    Text("Update", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSleepDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

// --- COMPOSE UI SECTION MODULES ---

@Composable
fun UserProfileCard(state: DashboardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonGreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = state.currentDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonGreenPrimary)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "LEVEL ${state.currentLevel}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = PureBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // XP Progression state
            val progressProgress by animateFloatAsState(
                targetValue = state.currentXp.toFloat() / state.targetXp.toFloat(),
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "XpProgress"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "XP: ${state.currentXp} / ${state.targetXp}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Keep grinding for Level ${state.currentLevel + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = NeonGreenPrimary,
                trackColor = ElevatedBackground
            )
        }
    }
}

@Composable
fun QuickActionsHub(
    onLogWeightClick: () -> Unit,
    onLogMealClick: () -> Unit,
    onLogSleepClick: () -> Unit,
    onLogWaterClick: () -> Unit
) {
    Column {
        Text(
            text = "QUICK OFFLINE LOGS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                icon = Icons.Default.Scale,
                label = "Weight",
                onClick = onLogWeightClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Default.Restaurant,
                label = "Meal",
                onClick = onLogMealClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Default.NightsStay,
                label = "Sleep",
                onClick = onLogSleepClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Default.WaterDrop,
                label = "Water",
                onClick = onLogWaterClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .border(0.5.dp, GlassWhite, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = NeonGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun WorkoutWithProgressSection(
    state: DashboardUiState,
    onComplete: () -> Unit
) {
    val completed = state.workoutStatus == "Completed"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Workout card launcher (Take up remaining width)
        Card(
            modifier = Modifier
                .weight(1.5f)
                .shadow(
                    elevation = if (completed) 0.dp else 12.dp,
                    shape = MaterialTheme.shapes.medium,
                    ambientColor = NeonGreenPrimary,
                    spotColor = NeonGreenPrimary
                ),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (completed) GlassWhite else NeonGreenPrimary.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TODAY'S TARGET",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (completed) TextSecondary else NeonGreenPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Fat Shred Bodyweight Blast",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("35 Mins", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("No Equip.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("quick_workout_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (completed) ElevatedBackground else NeonGreenPrimary,
                        contentColor = if (completed) TextSecondary else PureBlack
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !completed
                ) {
                    Text(
                        text = if (completed) "CRUSHED TODAY!" else "START WORKOUT",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Weekly Progress Ring (Circular display)
        Card(
            modifier = Modifier
                .weight(1f)
                .height(162.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "WEEKLY GOAL",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
                    // Custom drawn glowing progress arc
                    val progressValue = state.weeklyWorkoutDaysCompleted.toFloat() / 7f
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Track background
                        drawCircle(
                            color = ElevatedBackground,
                            style = Stroke(width = 6.dp.toPx())
                        )
                        // Active Neon progress
                        drawArc(
                            color = NeonGreenPrimary,
                            startAngle = -90f,
                            sweepAngle = 360f * progressValue,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx())
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.weeklyWorkoutDaysCompleted}/7",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Days",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CoachAndQuoteSection(
    state: DashboardUiState,
    onRefresh: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // AI Coach Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, NeonGreenPrimary.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "AI Fitness Coach",
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OFFLINE AI COACH",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = NeonGreenPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Recommendation",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "“${state.coachTip}”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = ElevatedBackground, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = NeonGreenSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Go to 'AI Coach' tab for physical indices & full weekly/monthly reviews",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Motivational Quote Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(ElevatedBackground, PureBlack)))
                .border(0.5.dp, GlassWhite, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.motivationalQuote,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun WeightTrackerWithChartSection(
    state: DashboardUiState,
    onUpdateWeight: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WEIGHT REPROGESS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${state.currentWeightKg} kg",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${UnitConverter.kgToLbs(state.currentWeightKg).roundToInt()} lbs)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                Button(
                    onClick = onUpdateWeight,
                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedBackground, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Update", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Custom canvas line chart drawing weekly progression!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(ElevatedBackground.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val entries = state.weightHistory
                    if (entries.isNotEmpty()) {
                        val maxWeight = entries.maxOf { it.second }
                        val minWeight = entries.minOf { it.second }
                        val range = if (maxWeight == minWeight) 1.0 else maxWeight - minWeight
                        val paddingRatio = 0.15f
                        val graphMin = minWeight - range * paddingRatio
                        val graphMax = maxWeight + range * paddingRatio
                        val graphRange = graphMax - graphMin

                        val width = size.width
                        val height = size.height
                        val stepX = width / (entries.size - 1)

                        val points = entries.mapIndexed { idx, pair ->
                            val x = idx * stepX
                            val y = height - ((pair.second - graphMin) / graphRange * height).toFloat()
                            Offset(x, y)
                        }

                        // Draw path line
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = NeonGreenPrimary,
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Draw grid dot markers
                        points.forEachIndexed { _, point ->
                            drawCircle(
                                color = PureBlack,
                                radius = 5.dp.toPx(),
                                center = point
                            )
                            drawCircle(
                                color = NeonGreenSecondary,
                                radius = 3.dp.toPx(),
                                center = point
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Week Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                state.weightHistory.forEach {
                    Text(
                        text = it.first,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.width(32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun BodyCompositionSection(state: DashboardUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // BMI Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BMI SCORE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = String.format("%.1f", state.bmi),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                val classification = if (state.bmi >= 30.0) "Obese" else if (state.bmi >= 25.0) "Overweight" else "Normal"
                Text(
                    text = classification,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (classification == "Normal") NeonGreenPrimary else StatusWarning,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Body Fat Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BODY FAT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${state.bodyFatPercentage}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Target: < 20%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun NutritionCockpitSection(
    state: DashboardUiState,
    onAddMeal: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Nutrition",
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PAKISTANI DIET COCKPIT",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                IconButton(onClick = onAddMeal, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Log Meal", tint = NeonGreenPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cockpit Grid Values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.loggedCaloriesKcal}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text("Logged (kcal)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Text("-", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.burnedCaloriesKcal}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreenPrimary
                    )
                    Text("Burnt (kcal)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Text("=", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.caloriesRemaining}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = NeonGreenSecondary
                    )
                    Text("Remaining", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Protein Gauge
            val proteinPercent = (state.proteinLoggedGrams.toFloat() / state.proteinTargetGrams.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROTEIN TARGET: ${state.proteinLoggedGrams}g / ${state.proteinTargetGrams}g",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${(proteinPercent * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { proteinPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = NeonGreenPrimary,
                trackColor = ElevatedBackground
            )
        }
    }
}

@Composable
fun CoreTrackersSection(
    state: DashboardUiState,
    onAddWater: () -> Unit,
    onToggleHabit: () -> Unit,
    onSleepAdjust: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Water Progress Box
            Card(
                modifier = Modifier.weight(1f).height(140.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = "Water",
                                tint = StatusInfo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WATER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextSecondary)
                        }
                        IconButton(onClick = onAddWater, modifier = Modifier.size(24.dp)) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Water", tint = StatusInfo)
                        }
                    }
                    Column {
                        Text(
                            text = "${state.waterIntakeGlasses} / ${state.targetWaterGlasses}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text("Glasses logged", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        val waterProgress = (state.waterIntakeGlasses.toFloat() / state.targetWaterGlasses.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { waterProgress },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = StatusInfo,
                            trackColor = ElevatedBackground
                        )
                    }
                }
            }

            // Sleep Box
            Card(
                modifier = Modifier.weight(1f).height(140.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NightsStay,
                                contentDescription = "Sleep",
                                tint = Color(0xFFA2A2FF),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SLEEP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextSecondary)
                        }
                        IconButton(onClick = onSleepAdjust, modifier = Modifier.size(24.dp)) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Adjust Sleep", tint = Color(0xFFA2A2FF), modifier = Modifier.size(14.dp))
                        }
                    }
                    Column {
                        Text(
                            text = "${state.sleepDurationHours} Hrs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text("Recovery Sleep", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        val sleepProgress = (state.sleepDurationHours.toFloat() / 8.0f).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { sleepProgress },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = Color(0xFFA2A2FF),
                            trackColor = ElevatedBackground
                        )
                    }
                }
            }
        }

        // Habit Progress Block
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(StatusSuccess.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("DAILY HABIT TRACKER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextSecondary)
                        Text(
                            text = "${state.completedHabits} of ${state.totalHabits} habits done",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Button(
                    onClick = onToggleHabit,
                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedBackground, contentColor = Color.White),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Check Off", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ActiveChallengeWidget(state: DashboardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Challenge",
                    tint = StatusWarning,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ACTIVE CHALLENGE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = state.currentChallengeTitle,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Challenge Progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = "${(state.currentChallengeProgress * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusWarning,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { state.currentChallengeProgress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = StatusWarning,
                trackColor = ElevatedBackground
            )
        }
    }
}

@Composable
fun RecentWorkoutHistorySection(state: DashboardUiState) {
    Column {
        Text(
            text = "RECENT WORKOUTS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (state.recentWorkouts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(CardBackground)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No workouts recorded yet.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.recentWorkouts.forEach { workout ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(CardBackground)
                            .border(0.5.dp, GlassWhite, MaterialTheme.shapes.medium)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NeonGreenPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = null,
                                tint = NeonGreenPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = workout.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${workout.timeAgo} • ${workout.duration}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = StatusSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
