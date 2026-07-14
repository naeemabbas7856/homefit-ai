package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.draw.scale
import com.example.data.local.entities.ExerciseEntity
import com.example.data.local.entities.WorkoutEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Listen to effects
    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is WorkoutUiEffect.ShowSnackbar -> {
                    // Simple Toast for light notifications
                    android.widget.Toast.makeText(context, effect.message, android.widget.Toast.LENGTH_LONG).show()
                }
                is WorkoutUiEffect.NavigateBackToDashboard -> {
                    // Inside App.kt, our navigation is controlled by bottom bar, we can just reset state
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state.playerState) {
                WorkoutPlayerState.IDLE -> {
                    WorkoutDashboard(viewModel = viewModel, state = state)
                }
                WorkoutPlayerState.WARMUP -> {
                    WarmupScreen(viewModel = viewModel, state = state)
                }
                WorkoutPlayerState.EXERCISE -> {
                    ExercisePlayerScreen(viewModel = viewModel, state = state)
                }
                WorkoutPlayerState.REST -> {
                    RestPlayerScreen(viewModel = viewModel, state = state)
                }
                WorkoutPlayerState.COMPLETED -> {
                    WorkoutCompletionScreen(viewModel = viewModel, state = state)
                }
            }
        }
    }
}

@Composable
fun WorkoutDashboard(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Generator", "Weekly Scheduler", "Exercise Library")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        // App Title Section
        Text(
            text = "WORKOUT ENGINE",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("workout_title")
        )

        // Custom Styled Tab Layout
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkCharcoal,
            contentColor = NeonGreenPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = NeonGreenPrimary
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.testTag("tab_$index")
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (selectedTab) {
                0 -> WorkoutGeneratorTab(viewModel = viewModel, state = state)
                1 -> WorkoutSchedulerTab(viewModel = viewModel, state = state)
                2 -> {
                    val exerciseViewModel: ExerciseLibraryViewModel = hiltViewModel()
                    ExerciseLibraryScreen(viewModel = exerciseViewModel)
                }
            }
        }
    }
}

@Composable
fun WorkoutGeneratorTab(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    val workoutTypes = listOf(
        "Full Body", "Upper Body", "Lower Body", "Push", "Pull", 
        "Core", "HIIT", "Fat Loss", "Mobility", "Recovery", "Stretching"
    )
    val durations = listOf(15, 20, 30, 45)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header Info
            Text(
                text = "Dynamic Workout Creator",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "Automatically generate custom workouts using bodyweight exercises. Recovered muscle groups are prioritized.",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            // Workout Type Selection
            Text(
                text = "Select Routine Type",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(workoutTypes) { type ->
                    val isSelected = state.selectedType == type
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) NeonGreenPrimary else CardBackground)
                            .clickable { viewModel.handleEvent(WorkoutUiEvent.SelectWorkoutType(type)) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("workout_type_select_$type"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type,
                            color = if (isSelected) PureBlack else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            // Duration Selection
            Text(
                text = "Select Target Duration",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                durations.forEach { duration ->
                    val isSelected = state.selectedDuration == duration
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonGreenPrimary else CardBackground)
                            .clickable { viewModel.handleEvent(WorkoutUiEvent.SelectDuration(duration)) }
                            .padding(vertical = 12.dp)
                            .testTag("duration_select_$duration"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$duration",
                                color = if (isSelected) PureBlack else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Mins",
                                color = if (isSelected) PureBlack else TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            // Action Button
            Button(
                onClick = { viewModel.handleEvent(WorkoutUiEvent.GenerateWorkout) },
                enabled = state.allExercises.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreenSecondary,
                    contentColor = PureBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_workout_button")
            ) {
                Icon(Icons.Default.Autorenew, contentDescription = "Generate")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Custom Workout", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        if (state.generatedWorkout != null) {
            val exercisesList = if (state.generatedWorkoutExercises.isNotEmpty()) {
                state.generatedWorkoutExercises
            } else {
                state.generatedWorkout.exerciseIds.mapNotNull { id ->
                    state.allExercises.find { it.id == id }
                }
            }

            android.util.Log.d("WorkoutScreen", "exercisesList size: ${exercisesList.size}, generatedWorkoutExercises size: ${state.generatedWorkoutExercises.size}, allExercises size: ${state.allExercises.size}")

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Divider(color = TextTertiary, modifier = Modifier.padding(vertical = 4.dp))
                    
                    // Card Display of generated routine
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.generatedWorkout.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StatusSuccess.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = state.generatedWorkout.difficulty,
                                        color = StatusSuccess,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.generatedWorkout.description,
                                color = TextSecondary,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                WorkoutStatBadge(icon = Icons.Default.Timer, value = "${state.generatedWorkout.durationMinutes} mins", label = "Time")
                                WorkoutStatBadge(icon = Icons.Default.LocalFireDepartment, value = "~${state.generatedWorkout.estimatedCaloriesBurned} kcal", label = "Calories")
                                WorkoutStatBadge(icon = Icons.Default.Bolt, value = "+${state.generatedWorkout.durationMinutes * 10 + 25} XP", label = "XP")
                            }
                        }
                    }

                    // Exercises Header
                    Text(
                        text = "Exercises Included (${exercisesList.size})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )

                    // Exercise Cards
                    exercisesList.forEach { ex ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .testTag("exercise_card_${ex.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = ex.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (ex.difficulty) {
                                                    "Beginner" -> StatusSuccess.copy(alpha = 0.15f)
                                                    "Intermediate" -> NeonGreenPrimary.copy(alpha = 0.15f)
                                                    else -> Color.Red.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = ex.difficulty,
                                            color = when (ex.difficulty) {
                                                "Beginner" -> StatusSuccess
                                                "Intermediate" -> NeonGreenPrimary
                                                else -> Color.Red
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Target Muscles: ${ex.targetMuscles.joinToString(", ")}",
                                    color = NeonGreenPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = ex.description,
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Sets badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GlassWhite)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Sets: ${ex.defaultSets}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    // Reps or Time badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GlassWhite)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (ex.defaultHoldTimeSeconds > 0) "${ex.defaultHoldTimeSeconds}s hold" else "${ex.defaultReps} reps",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    // Rest Time badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GlassWhite)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Rest: ${ex.restTimeSeconds}s",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                androidx.compose.material3.HorizontalDivider(color = GlassWhite, thickness = 0.5.dp)
                                Spacer(modifier = Modifier.height(8.dp))

                                // Step-by-step Instructions
                                Text(
                                    text = "Instructions:",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                ex.instructions.forEachIndexed { index, step ->
                                    Text(
                                        text = "${index + 1}. $step",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }

                                // Common Mistakes
                                if (ex.commonMistakes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Common Mistakes to Avoid:",
                                        color = Color(0xFFEF5350), // Nice Material Soft Red
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ex.commonMistakes.forEach { mistake ->
                                        Text(
                                            text = "• $mistake",
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                }

                                // Progressions/Variations
                                if (ex.beginnerVersion.isNotEmpty() || ex.advancedVersion.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Variations & Progressions:",
                                        color = NeonGreenPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (ex.beginnerVersion.isNotEmpty()) {
                                        Text(
                                            text = "• Beginner: ${ex.beginnerVersion}",
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                    if (ex.advancedVersion.isNotEmpty()) {
                                        Text(
                                            text = "• Advanced: ${ex.advancedVersion}",
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Action Buttons at the bottom
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        Button(
                            onClick = { viewModel.handleEvent(WorkoutUiEvent.StartWorkout(state.generatedWorkout)) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("start_workout_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Workout", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }

                        // Dynamic scheduling button
                        var showScheduleDialog by remember { mutableStateOf(false) }
                        Button(
                            onClick = { showScheduleDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CardBackground, contentColor = NeonGreenPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(0.8f)
                                .height(48.dp)
                                .border(1.dp, NeonGreenPrimary, RoundedCornerShape(8.dp))
                                .testTag("schedule_workout_option")
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Schedule")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        if (showScheduleDialog) {
                            ScheduleDialog(
                                onDismiss = { showScheduleDialog = false },
                                onSchedule = { day, time ->
                                    viewModel.handleEvent(WorkoutUiEvent.ScheduleWorkout(day, time))
                                    showScheduleDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutStatBadge(icon: ImageVector, value: String, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GlassWhite)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(label, color = TextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
fun ScheduleDialog(
    onDismiss: () -> Unit,
    onSchedule: (String, String) -> Unit
) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    var selectedDay by remember { mutableStateOf("Monday") }
    val hours = listOf("06:00 AM", "07:30 AM", "08:00 AM", "12:00 PM", "05:30 PM", "06:30 PM", "08:00 PM")
    var selectedTime by remember { mutableStateOf("08:00 AM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Workout", color = Color.White, fontWeight = FontWeight.Bold) },
        containerColor = CardBackground,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Day of Week", color = TextSecondary, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(days) { day ->
                        val active = selectedDay == day
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) NeonGreenPrimary else ElevatedBackground)
                                .clickable { selectedDay = day }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(day, color = if (active) PureBlack else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text("Select Target Time", color = TextSecondary, fontSize = 12.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(hours) { time ->
                        val active = selectedTime == time
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) NeonGreenPrimary else ElevatedBackground)
                                .clickable { selectedTime = time }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(time, color = if (active) PureBlack else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSchedule(selectedDay, selectedTime) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack),
                modifier = Modifier.testTag("schedule_workout_button")
            ) {
                Text("Confirm Schedule", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}

@Composable
fun WorkoutSchedulerTab(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    var selectedDay by remember { mutableStateOf("Monday") }

    val scheduledWorkouts = state.allWorkouts.filter { it.scheduledDay == selectedDay }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Weekly Workout Schedule",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Review and plan your bodyweight routine schedules to hit your fitness streak goals.",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Calendar row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            days.forEach { day ->
                val isSelected = selectedDay == day
                val hasWorkout = state.allWorkouts.any { it.scheduledDay == day }
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NeonGreenPrimary else CardBackground)
                        .clickable { selectedDay = day }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = day.take(3),
                            color = if (isSelected) PureBlack else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        if (hasWorkout) PureBlack else Color.Transparent
                                    } else {
                                        if (hasWorkout) NeonGreenPrimary else Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Scheduled for $selectedDay",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (scheduledWorkouts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No workouts scheduled", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Go to the Generator tab, design a custom routine, and schedule it here.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(scheduledWorkouts) { workout ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(workout.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(workout.scheduledTime ?: "08:00 AM", color = NeonGreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StatusInfo.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(workout.difficulty, color = StatusInfo, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { viewModel.handleEvent(WorkoutUiEvent.StartWorkout(workout)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(38.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Start Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.handleEvent(WorkoutUiEvent.UnscheduleWorkout(workout.id)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElevatedBackground, contentColor = StatusError),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .height(38.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remove", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WarmupScreen(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GET READY!",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Preparing bodyweight routine for Naeem...",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Huge pulsating countdown circle
            val infiniteTransition = rememberInfiniteTransition(label = "Warmup")
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.8f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "Pulse"
            )

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .border(2.dp, NeonGreenPrimary, CircleShape)
                    .clip(CircleShape)
                    .background(NeonGreenPrimary.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${state.timerValue}",
                    color = NeonGreenPrimary,
                    fontSize = 80.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.scale(scale)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            TextButton(
                onClick = { viewModel.handleEvent(WorkoutUiEvent.ResetPlayer) },
                colors = ButtonDefaults.textButtonColors(contentColor = StatusError)
            ) {
                Text("Cancel Session", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ExercisePlayerScreen(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    val exercise = state.activeWorkoutExercises.getOrNull(state.currentExerciseIndex) ?: return
    val progress = (state.currentExerciseIndex.toFloat() / state.activeWorkoutExercises.size.toFloat())
    
    val totalSeconds = if (exercise.defaultHoldTimeSeconds > 0) exercise.defaultHoldTimeSeconds else 30
    val timerProgress = state.timerValue.toFloat() / totalSeconds.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(16.dp)
    ) {
        // Progress Bars Section
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Exercise ${state.currentExerciseIndex + 1} of ${state.activeWorkoutExercises.size}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = "Set ${state.currentSet} of ${exercise.defaultSets}",
                color = NeonGreenPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = NeonGreenPrimary,
            trackColor = TextTertiary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Active Exercise Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = exercise.name,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonGreenPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = exercise.category,
                            color = NeonGreenPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                
                // Target Muscles chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    exercise.targetMuscles.take(3).forEach { muscle ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GlassWhite)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(muscle, color = TextSecondary, fontSize = 9.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Divider(color = TextTertiary)

                Spacer(modifier = Modifier.height(12.dp))
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Text(
                            text = "INSTRUCTIONS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    items(exercise.instructions) { inst ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "• ",
                                color = NeonGreenPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = inst,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    if (exercise.commonMistakes.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "COMMON MISTAKES",
                                color = Color(0xFFEF5350),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        items(exercise.commonMistakes) { mistake ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "• ",
                                    color = Color(0xFFEF5350),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mistake,
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    if (exercise.beginnerVersion.isNotEmpty() || exercise.advancedVersion.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "VARIATIONS & PROGRESSIONS",
                                color = NeonGreenPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        if (exercise.beginnerVersion.isNotEmpty()) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Beginner: ",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = exercise.beginnerVersion,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                        if (exercise.advancedVersion.isNotEmpty()) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Advanced: ",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = exercise.advancedVersion,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Timer Row & Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Stats (Calories)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.1f", state.caloriesBurned),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Text(text = "Est. Kcal", color = TextSecondary, fontSize = 10.sp)
            }

            // Circular Countdown Timer
            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Track
                    drawCircle(
                        color = TextTertiary,
                        style = Stroke(width = 6.dp.toPx()),
                        radius = size.minDimension / 2 - 6.dp.toPx()
                    )
                    // Progress
                    drawArc(
                        color = NeonGreenPrimary,
                        startAngle = -90f,
                        sweepAngle = timerProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        size = androidx.compose.ui.geometry.Size(this.size.width - 24.dp.toPx(), this.size.height - 24.dp.toPx()),
                        topLeft = Offset(12.dp.toPx(), 12.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (exercise.defaultHoldTimeSeconds > 0) "${state.timerValue}s" else "${exercise.defaultReps}",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (exercise.defaultHoldTimeSeconds > 0) "Remaining" else "Reps To Do",
                        color = TextSecondary,
                        fontSize = 9.sp
                    )
                }
            }

            // Stats (Total Duration)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val mins = state.totalDurationSeconds / 60
                val secs = state.totalDurationSeconds % 60
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Text(text = "Time Elapsed", color = TextSecondary, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Controller Navigation Bar
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Previous
            IconButton(
                onClick = { viewModel.handleEvent(WorkoutUiEvent.PrevSet) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardBackground)
                    .testTag("player_prev_button")
            ) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White)
            }

            // Pause / Play
            IconButton(
                onClick = { 
                    if (state.isPaused) viewModel.handleEvent(WorkoutUiEvent.ResumeTimer)
                    else viewModel.handleEvent(WorkoutUiEvent.PauseTimer)
                },
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(NeonGreenPrimary)
                    .testTag(if (state.isPaused) "player_resume_button" else "player_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = PureBlack,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Skip/Next
            IconButton(
                onClick = { viewModel.handleEvent(WorkoutUiEvent.SkipSet) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardBackground)
                    .testTag("player_skip_button")
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = "Skip", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        
        TextButton(
            onClick = { viewModel.handleEvent(WorkoutUiEvent.ResetPlayer) },
            colors = ButtonDefaults.textButtonColors(contentColor = StatusError),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Stop Routine", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RestPlayerScreen(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    val timerProgress = if (state.timerValue > 0) state.timerValue.toFloat() else 0.01f
    val nextExercise = state.activeWorkoutExercises.getOrNull(state.currentExerciseIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = "TAKE A REST",
                color = NeonGreenPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = "Keep breathing, focus on recovery.",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Huge rest circular timer
            Box(
                modifier = Modifier.size(170.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = TextTertiary,
                        style = Stroke(width = 8.dp.toPx()),
                        radius = size.minDimension / 2 - 8.dp.toPx()
                    )
                    drawArc(
                        color = NeonGreenSecondary,
                        startAngle = -90f,
                        sweepAngle = (timerProgress / 60f).coerceIn(0f, 1f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        size = androidx.compose.ui.geometry.Size(this.size.width - 32.dp.toPx(), this.size.height - 32.dp.toPx()),
                        topLeft = Offset(16.dp.toPx(), 16.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.timerValue}",
                        color = Color.White,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(text = "Seconds", color = TextSecondary, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // REST Control actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.handleEvent(WorkoutUiEvent.AddRestTime(10)) },
                    colors = ButtonDefaults.buttonColors(containerColor = CardBackground, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+10s Rest", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.handleEvent(WorkoutUiEvent.SkipRest) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("skip_rest_button")
                ) {
                    Text("Skip Rest", fontWeight = FontWeight.Bold)
                }
            }

            if (nextExercise != null) {
                Spacer(modifier = Modifier.height(40.dp))
                // Up next preview card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NeonGreenPrimary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("UP NEXT", color = NeonGreenPrimary, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Text(nextExercise.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Set ${state.currentSet} of ${nextExercise.defaultSets} • ${nextExercise.category}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    val color: Color,
    val speed: Float,
    val size: Float,
    val angle: Float
)

@Composable
fun WorkoutCompletionScreen(
    viewModel: WorkoutViewModel,
    state: WorkoutUiState
) {
    // Confetti particles local animation states
    val particles = remember {
        List(120) {
            ConfettiParticle(
                x = (0..1080).random().toFloat(),
                y = (-600..0).random().toFloat(),
                color = listOf(NeonGreenPrimary, NeonGreenSecondary, StatusSuccess, StatusInfo, Color.Yellow, Color.Cyan, Color.Magenta).random(),
                speed = (6..16).random().toFloat(),
                size = (8..24).random().toFloat(),
                angle = (0..360).random().toFloat()
            )
        }
    }

    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (state.playerState == WorkoutPlayerState.COMPLETED) {
            delay(16) // ~60fps animations
            particles.forEach { p ->
                p.y += p.speed
                p.x += sin(p.angle.toDouble()).toFloat() * 1.5f
                if (p.y > 2200) {
                    p.y = -50f
                    p.x = (0..1080).random().toFloat()
                }
            }
            tick++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        // Draw the drifting Confetti in background Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            tick.let {
                particles.forEach { p ->
                    drawCircle(color = p.color, radius = p.size, center = Offset(p.x, p.y))
                }
            }
        }

        // Active congratulatory dashboard overlay
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(NeonGreenPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = "Trophy",
                    tint = NeonGreenPrimary,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ROUTINE COMPLETED!",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Congratulations, Naeem! You crushed this session.",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Stats Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Session Summary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%.0f", state.caloriesBurned),
                                color = NeonGreenPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("Calories (kcal)", color = TextSecondary, fontSize = 10.sp)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val mins = state.totalDurationSeconds / 60
                            val secs = state.totalDurationSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                color = NeonGreenPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("Total Duration", color = TextSecondary, fontSize = 10.sp)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${state.xpEarned}",
                                color = NeonGreenPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("XP Gained", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (state.newlyUnlockedAchievements.isNotEmpty()) {
                Text(
                    text = "🏆 NEW ACHIEVEMENTS UNLOCKED!",
                    color = StatusWarning,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(state.newlyUnlockedAchievements) { ach ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardBackground)
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(StatusWarning.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Stars, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(ach.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(ach.description, color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Save and Complete Action Button
            Button(
                onClick = { viewModel.handleEvent(WorkoutUiEvent.CompleteWorkout) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = PureBlack),
                shape = RoundedCornerShape(12.dp),
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("player_complete_button")
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(color = PureBlack, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Check")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save & Complete Session", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
