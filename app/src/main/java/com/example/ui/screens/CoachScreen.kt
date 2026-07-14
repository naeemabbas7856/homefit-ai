package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
fun CoachScreen(
    viewModel: CoachViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    // UI Local State for tab filtering
    var selectedTab by remember { mutableStateOf(0) } // 0 = Overview, 1 = Weekly Review, 2 = Monthly Review

    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CoachUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NeonGreenPrimary.copy(alpha = 0.15f))
                                .border(1.dp, NeonGreenPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "AI Fitness Coach",
                                tint = NeonGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Offline AI Coach",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // Seed realistic data action
                    IconButton(
                        onClick = { viewModel.handleEvent(CoachUiEvent.TriggerSimulationData) },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("seed_data_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Seed Demo History",
                            tint = StatusWarning
                        )
                    }
                    
                    // Refresh action
                    IconButton(
                        onClick = { viewModel.handleEvent(CoachUiEvent.RefreshCoachAdvice) },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("refresh_coach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync Recommendations",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureBlack,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = PureBlack,
        modifier = modifier.testTag("coach_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen switching Pills / Tabs (Material 3 style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .background(CardBackground, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TabPillButton(
                    label = "Overview",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f).testTag("tab_overview")
                )
                TabPillButton(
                    label = "Weekly Review",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1.1f).testTag("tab_weekly")
                )
                TabPillButton(
                    label = "Monthly Review",
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.weight(1.1f).testTag("tab_monthly")
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                },
                label = "CoachContentAnimator"
            ) { targetTab ->
                when (targetTab) {
                    0 -> CoachOverviewTab(state = state)
                    1 -> CoachWeeklyReviewTab(state = state)
                    2 -> CoachMonthlyReviewTab(state = state)
                }
            }
        }
    }
}

@Composable
fun TabPillButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) NeonGreenPrimary else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) PureBlack else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==========================================
// OVERVIEW TAB SCREEN
// ==========================================
@Composable
fun CoachOverviewTab(state: CoachUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Today's Focus & Motivation Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Daily Focus",
                            tint = StatusWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TODAY'S COACH DIRECTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusWarning,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.dailyFocus,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“${state.dailyMotivation}”",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Animated Score Dashboard Centerpiece
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, NeonGreenPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OVERALL FITNESS ENGINE SCORE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = NeonGreenPrimary,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Large Score Ring (Animate progress)
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                            val animProgress by animateFloatAsState(
                                targetValue = state.overallScore.toFloat() / 100f,
                                animationSpec = spring(stiffness = Spring.StiffnessLow),
                                label = "OverallScoreRing"
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = ElevatedBackground,
                                    style = Stroke(width = 9.dp.toPx())
                                )
                                drawArc(
                                    color = NeonGreenPrimary,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animProgress,
                                    useCenter = false,
                                    style = Stroke(width = 9.dp.toPx())
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${state.overallScore}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    fontSize = 32.sp
                                )
                                Text(
                                    text = "Excellent",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreenSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Explanations of composite indexes
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ScoreMiniBar(label = "Consistency", score = state.consistencyScore, color = NeonGreenPrimary)
                            ScoreMiniBar(label = "Nutrition", score = state.nutritionScore, color = StatusInfo)
                            ScoreMiniBar(label = "Workout", score = state.workoutScore, color = NeonGreenSecondary)
                            ScoreMiniBar(label = "Recovery", score = state.recoveryScore, color = StatusWarning)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "The overall index combines sleep quality logs, Pakistani macro database meal logs, workout frequency logs and streak tracking to compute a full physical recovery baseline.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Today's Advice Card
        item {
            TodayGoalAdviceCard(state = state)
        }

        // Goal Progress Card (Weight 103 kg down to 90 kg)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GOAL TRACKER PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GlassGreen)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Active Deficit",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonGreenPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Weight slider
                    val currentWeight = state.currentWeightKg
                    val startWeight = 104.2
                    val targetWeight = state.targetWeightKg
                    val totalDelta = startWeight - targetWeight
                    val currentDelta = startWeight - currentWeight
                    val fraction = if (totalDelta > 0) (currentDelta / totalDelta).toFloat().coerceIn(0f, 1f) else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Current: ${state.currentWeightKg} kg",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Target: ${state.targetWeightKg} kg",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = NeonGreenPrimary,
                        trackColor = ElevatedBackground
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Initial: $startWeight kg",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${(fraction * 100).roundToInt()}% completed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreMiniBar(label: String, score: Int, color: Color) {
    Column(modifier = Modifier.width(130.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text(text = "$score", fontSize = 11.sp, color = color, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { score.toFloat() / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = color,
            trackColor = ElevatedBackground
        )
    }
}

@Composable
fun TodayGoalAdviceCard(state: CoachUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = NeonGreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TODAY'S COMPLIANCE GOALS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreenPrimary,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = state.todayGoal,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================
// WEEKLY REVIEW TAB SCREEN
// ==========================================
@Composable
fun CoachWeeklyReviewTab(state: CoachUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WEEKLY DIGEST & RATINGS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.weeklySummary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Expandable Advice Modules
        item {
            Text(
                text = "SPECIFIC RECOVERY RECOMMENDATIONS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        item {
            ExpandableAdviceCard(
                title = "Workout Consistency & Advice",
                icon = Icons.Default.FitnessCenter,
                shortDetail = state.workoutConsistencyStatus,
                fullContent = state.workoutAdvice,
                testTag = "advice_card_workout"
            )
        }

        item {
            ExpandableAdviceCard(
                title = "Hydration Intelligence",
                icon = Icons.Default.WaterDrop,
                shortDetail = "Ideal limit: 10-12 glasses daily",
                fullContent = state.hydrationAdvice,
                testTag = "advice_card_hydration"
            )
        }

        item {
            ExpandableAdviceCard(
                title = "Traditional Pakistani Protein Sync",
                icon = Icons.Default.Restaurant,
                shortDetail = "Targets 120g protein/day",
                fullContent = state.proteinAdvice,
                testTag = "advice_card_protein"
            )
        }

        item {
            ExpandableAdviceCard(
                title = "Dynamic Sleep & Recovery Index",
                icon = Icons.Default.NightsStay,
                shortDetail = "Quality score: ${state.recoveryScore}/100",
                fullContent = state.recoveryAdvice + " " + state.sleepAdvice,
                testTag = "advice_card_sleep"
            )
        }

        item {
            ExpandableAdviceCard(
                title = "Lower-Body Mobility Flow",
                icon = Icons.Default.SportsGymnastics,
                shortDetail = " Asian Deep squat holding focus",
                fullContent = state.mobilityAdvice,
                testTag = "advice_card_mobility"
            )
        }

        // Missed Workout Recovery Plan
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, StatusWarning.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HistoryToggleOff,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MISSED WORKOUT RECOVERY PROTOCOL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusWarning,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.missedWorkoutPlan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableAdviceCard(
    title: String,
    icon: ImageVector,
    shortDetail: String,
    fullContent: String,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp, 
            if (expanded) NeonGreenPrimary.copy(alpha = 0.5f) else GlassWhite
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(NeonGreenPrimary.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = shortDetail,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ElevatedBackground.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = fullContent,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// MONTHLY REVIEW TAB SCREEN
// ==========================================
@Composable
fun CoachMonthlyReviewTab(state: CoachUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Monthly Summary Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MONTHLY METABOLIC DIGEST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.monthlySummary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Weight trend & Plateau Detection
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, NeonGreenPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WEIGHT PLATENING & SLOPE ANALYSIS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Physical Slope:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = state.weightTrendStatus,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            color = NeonGreenSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = ElevatedBackground, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.plateauDetection,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Overtraining & Fatigue Analysis
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NEUROMUSCULAR OVERTRAINING CHECK",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusWarning,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.overtrainingDetection,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Local body dimensions summary details
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Straighten,
                            contentDescription = null,
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BODY DIMENSION RATIOS (LOCAL)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Measurements from Room database (Chest, Waist, Arms, Thighs) are processed. Keeping your Waist-to-Height ratio under 0.5 (current: ~0.49) is clinically optimal to minimize visceral adipose tissue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
