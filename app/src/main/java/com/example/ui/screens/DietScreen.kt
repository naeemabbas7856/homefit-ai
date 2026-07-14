package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.MealEntity
import com.example.data.local.entities.PakistaniFoodEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DietScreen(viewModel: DietViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Observe side effects for Toasts
    LaunchedEffect(key1 = true) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DietUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Main Canvas
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // 1. App Header & Date Navigator
        DietHeaderSection(
            selectedDate = uiState.selectedDate,
            onDateChanged = { newDate ->
                viewModel.handleEvent(DietUiEvent.ChangeDate(newDate))
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Navigation Tabs Row
        DietNavigationTabsRow(
            activeTab = uiState.activeTab,
            onTabSelected = { tab ->
                viewModel.handleEvent(DietUiEvent.ChangeTab(tab))
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Render Active Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (uiState.activeTab) {
                "Dashboard" -> {
                    DietDashboardContent(
                        uiState = uiState,
                        onWaterDelta = { delta ->
                            viewModel.handleEvent(DietUiEvent.UpdateWaterIntake(delta))
                        }
                    )
                }
                "Planner" -> {
                    DietPlannerContent(
                        uiState = uiState,
                        onSearchQueryChanged = { q ->
                            viewModel.handleEvent(DietUiEvent.SearchFood(q))
                        },
                        onCategorySelected = { cat ->
                            viewModel.handleEvent(DietUiEvent.SelectCategory(cat))
                        },
                        onFoodSelected = { food ->
                            viewModel.handleEvent(DietUiEvent.OpenFoodDetails(food))
                        },
                        onToggleFavorite = { id ->
                            viewModel.handleEvent(DietUiEvent.ToggleFavorite(id))
                        }
                    )
                }
                "History" -> {
                    DietHistoryContent(
                        uiState = uiState,
                        onDeleteMeal = { mealId ->
                            viewModel.handleEvent(DietUiEvent.DeleteMeal(mealId))
                        }
                    )
                }
                "Favorites" -> {
                    DietFavoritesContent(
                        uiState = uiState,
                        onFoodSelected = { food ->
                            viewModel.handleEvent(DietUiEvent.OpenFoodDetails(food))
                        },
                        onToggleFavorite = { id ->
                            viewModel.handleEvent(DietUiEvent.ToggleFavorite(id))
                        }
                    )
                }
            }
        }
    }

    // 4. Food Details & Logging Dialog
    uiState.selectedFood?.let { food ->
        FoodDetailsLoggingDialog(
            food = food,
            portionsInput = uiState.portionsInput,
            selectedMealType = uiState.selectedMealType,
            onPortionsChanged = { p ->
                viewModel.handleEvent(DietUiEvent.UpdatePortionsInput(p))
            },
            onMealTypeSelected = { m ->
                viewModel.handleEvent(DietUiEvent.SelectMealType(m))
            },
            onDismiss = {
                viewModel.handleEvent(DietUiEvent.OpenFoodDetails(null))
            },
            onLogMeal = { mealType, portions ->
                viewModel.handleEvent(DietUiEvent.LogMeal(food, mealType, portions))
            }
        )
    }
}

// ==========================================
// COMPOSABLES: HEADER & DATE NAVIGATOR
// ==========================================
@Composable
fun DietHeaderSection(
    selectedDate: String,
    onDateChanged: (String) -> Unit
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val parsedDate = sdf.parse(selectedDate) ?: Date()
    val displayFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    val cal = Calendar.getInstance()
                    cal.time = parsedDate
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                    onDateChanged(sdf.format(cal.time))
                },
                modifier = Modifier.testTag("date_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Date",
                    tint = NeonGreenPrimary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "PAKISTANI DIET ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = displayFormat.format(parsedDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = {
                    val cal = Calendar.getInstance()
                    cal.time = parsedDate
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    onDateChanged(sdf.format(cal.time))
                },
                modifier = Modifier.testTag("date_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Date",
                    tint = NeonGreenPrimary
                )
            }
        }
    }
}

// ==========================================
// COMPOSABLES: NAVIGATION TABS ROW
// ==========================================
@Composable
fun DietNavigationTabsRow(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf("Dashboard", "Planner", "History", "Favorites")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { tab ->
            val isSelected = activeTab == tab
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) NeonGreenPrimary else DarkCharcoal,
                label = "containerColor"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) PureBlack else TextSecondary,
                label = "contentColor"
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = containerColor),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, if (isSelected) NeonGreenPrimary else ElevatedBackground),
                modifier = Modifier
                    .clickable { onTabSelected(tab) }
                    .testTag("diet_tab_$tab")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (tab) {
                                "Dashboard" -> Icons.Default.Dashboard
                                "Planner" -> Icons.Default.Restaurant
                                "History" -> Icons.Default.History
                                else -> Icons.Default.Favorite
                            },
                            contentDescription = tab,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLES: DASHBOARD CONTENT
// ==========================================
@Composable
fun DietDashboardContent(
    uiState: DietUiState,
    onWaterDelta: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: Remaining Calories & Budget
        item {
            CalorieBudgetMeterCard(uiState = uiState)
        }

        // Section: Nutrition Macro Progress bars
        item {
            MacroNutritionSection(uiState = uiState)
        }

        // Section: Water Log Card
        item {
            WaterTrackerCard(
                glassesCount = uiState.waterIntake?.glassesCount ?: 0,
                target = uiState.waterTargetGlasses,
                progress = uiState.progressWater,
                onDelta = onWaterDelta
            )
        }

        // Section: Weight Loss Coaching Recommendations
        item {
            CoachingRecommendationsCard(uiState = uiState)
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CalorieBudgetMeterCard(uiState: DietUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.5.dp, ElevatedBackground),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CALORIE ENERGY BALANCE",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Eaten Calories
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.loggedCalories.toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Eaten",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                // Remaining Dial Placeholder styled beautifully
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(110.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { uiState.progressCalories },
                        modifier = Modifier.fillMaxSize(),
                        color = NeonGreenPrimary,
                        strokeWidth = 8.dp,
                        trackColor = GlassWhite,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.remainingCalories.toInt()}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NeonGreenPrimary,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "kcal left",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                // Target Calories
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.calorieTarget.toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Target",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun MacroNutritionSection(uiState: DietUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.5.dp, ElevatedBackground),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "DAILY MACRONUTRIENTS",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Protein Bar
            MacroProgressItem(
                label = "Protein",
                current = uiState.loggedProteinGrams,
                target = uiState.proteinTargetGrams,
                progress = uiState.progressProtein,
                color = NeonGreenPrimary,
                unit = "g"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Carbs Bar
            MacroProgressItem(
                label = "Carbohydrates",
                current = uiState.loggedCarbsGrams,
                target = uiState.carbTargetGrams,
                progress = uiState.progressCarbs,
                color = Color(0xFF00BFFF), // Deep Sky Blue
                unit = "g"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Fat Bar
            MacroProgressItem(
                label = "Fat",
                current = uiState.loggedFatGrams,
                target = uiState.fatTargetGrams,
                progress = uiState.progressFat,
                color = Color(0xFFFF9F0A), // Orange
                unit = "g"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Fiber Indicator (no target required but good info)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Dietary Fiber",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "${uiState.loggedFiberGrams.toInt()}g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MacroProgressItem(
    label: String,
    current: Double,
    target: Double,
    progress: Float,
    color: Color,
    unit: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${current.toInt()} / ${target.toInt()} $unit",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = GlassWhite
        )
    }
}

@Composable
fun WaterTrackerCard(
    glassesCount: Int,
    target: Int,
    progress: Float,
    onDelta: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.5.dp, ElevatedBackground),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Water Intake",
                        tint = Color(0xFF0A84FF),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "WATER TRACKER",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$glassesCount / $target Glasses (${glassesCount * 250}ml)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Minus Button
                    IconButton(
                        onClick = { onDelta(-1) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(GlassWhite, CircleShape)
                            .testTag("water_minus_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Remove water glass",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Plus Button
                    IconButton(
                        onClick = { onDelta(1) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(NeonGreenPrimary.copy(alpha = 0.15f), CircleShape)
                            .testTag("water_plus_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add water glass",
                            tint = NeonGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF0A84FF),
                trackColor = GlassWhite
            )
        }
    }
}

@Composable
fun CoachingRecommendationsCard(uiState: DietUiState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassGreen.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Weight-loss recommendation",
                tint = NeonGreenPrimary,
                modifier = Modifier
                    .size(24.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "LOCAL NUTRITION COACH",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.weightLossRecommendations,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

// ==========================================
// COMPOSABLES: PLANNER CONTENT (SEARCH & LOG)
// ==========================================
@Composable
fun DietPlannerContent(
    uiState: DietUiState,
    onSearchQueryChanged: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onFoodSelected: (PakistaniFoodEntity) -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search text field
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text("Search 150+ Pakistani foods...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkCharcoal,
                unfocusedContainerColor = DarkCharcoal,
                focusedBorderColor = NeonGreenPrimary,
                unfocusedBorderColor = ElevatedBackground,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("food_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal scroll category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // "All" Category Chip
            val isAllSelected = uiState.selectedCategory == null
            FilterChip(
                selected = isAllSelected,
                onClick = { onCategorySelected(null) },
                label = { Text("All Categories") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonGreenPrimary,
                    selectedLabelColor = PureBlack,
                    containerColor = DarkCharcoal,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isAllSelected,
                    selectedBorderColor = NeonGreenPrimary,
                    borderColor = ElevatedBackground,
                    selectedBorderWidth = 1.dp
                )
            )

            uiState.categories.forEach { category ->
                val isSelected = uiState.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonGreenPrimary,
                        selectedLabelColor = PureBlack,
                        containerColor = DarkCharcoal,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        selectedBorderColor = NeonGreenPrimary,
                        borderColor = ElevatedBackground,
                        selectedBorderWidth = 1.dp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Foods list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.filteredFoods) { food ->
                PakistaniFoodListItem(
                    food = food,
                    onFoodSelected = onFoodSelected,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
fun PakistaniFoodListItem(
    food: PakistaniFoodEntity,
    onFoodSelected: (PakistaniFoodEntity) -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, ElevatedBackground),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onFoodSelected(food) }
            .testTag("food_item_${food.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Healthy Score Pill
                    HealthyScorePill(score = food.healthyScore)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${food.portionDescription} • ${food.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${food.calories.toInt()} kcal",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "P: ${food.proteinGrams.toInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "C: ${food.carbsGrams.toInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "F: ${food.fatGrams.toInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            IconButton(
                onClick = { onToggleFavorite(food.id) },
                modifier = Modifier.testTag("favorite_toggle_${food.id}")
            ) {
                Icon(
                    imageVector = if (food.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (food.isFavorite) StatusError else TextSecondary
                )
            }
        }
    }
}

@Composable
fun HealthyScorePill(score: Int) {
    val color = when {
        score >= 85 -> StatusSuccess
        score >= 60 -> StatusWarning
        else -> StatusError
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Score $score",
            fontSize = 10.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// COMPOSABLES: MEAL HISTORY CONTENT
// ==========================================
@Composable
fun DietHistoryContent(
    uiState: DietUiState,
    onDeleteMeal: (Int) -> Unit
) {
    if (uiState.meals.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = "No logged meals",
                    tint = TextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No meals logged for this date.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Group logged meals by mealType
            val types = listOf("Breakfast", "Lunch", "Dinner", "Snacks")
            types.forEach { type ->
                val typeMeals = uiState.meals.filter { it.mealType.equals(type, ignoreCase = true) }
                if (typeMeals.isNotEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.5.dp, ElevatedBackground)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = type.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonGreenPrimary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    val typeCalories = typeMeals.sumOf { it.totalCalories }.toInt()
                                    Text(
                                        text = "$typeCalories kcal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = ElevatedBackground
                                )

                                typeMeals.forEach { meal ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = meal.foodName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${meal.servings} Servings • ${meal.totalCalories.toInt()} kcal",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeleteMeal(meal.id) },
                                            modifier = Modifier.testTag("delete_meal_${meal.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete logged meal",
                                                tint = StatusError
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLES: FAVORITES CONTENT
// ==========================================
@Composable
fun DietFavoritesContent(
    uiState: DietUiState,
    onFoodSelected: (PakistaniFoodEntity) -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    if (uiState.favoriteFoods.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "No favorites",
                    tint = TextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No favorite foods saved yet.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Go to the Planner tab, find your regular foods (like Roti, Chapati, or Chai) and tap the heart icon to save them here.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.favoriteFoods) { food ->
                PakistaniFoodListItem(
                    food = food,
                    onFoodSelected = onFoodSelected,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

// ==========================================
// COMPOSABLES: FOOD DETAILS LOGGING DIALOG
// ==========================================
@Composable
fun FoodDetailsLoggingDialog(
    food: PakistaniFoodEntity,
    portionsInput: String,
    selectedMealType: String,
    onPortionsChanged: (String) -> Unit,
    onMealTypeSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    onLogMeal: (String, Double) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ElevatedBackground),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("food_details_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Title and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${food.portionDescription} • ${food.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Nutrition Fact grid
                Text(
                    text = "NUTRITIONAL FACTS (Per serving)",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                NutritionFactsGrid(food = food)

                Spacer(modifier = Modifier.height(16.dp))

                // Select Meal Type Section
                Text(
                    text = "SELECT MEAL TIME",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val meals = listOf("Breakfast", "Lunch", "Dinner", "Snacks")
                    meals.forEach { meal ->
                        val isSel = selectedMealType == meal
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSel) NeonGreenPrimary else DarkCharcoal
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isSel) NeonGreenPrimary else ElevatedBackground),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onMealTypeSelected(meal) }
                                .testTag("meal_type_btn_$meal")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = meal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) PureBlack else TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Servings / Portions count input
                Text(
                    text = "NUMBER OF SERVINGS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = portionsInput,
                        onValueChange = onPortionsChanged,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonGreenPrimary,
                            unfocusedBorderColor = ElevatedBackground
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("servings_input_field")
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Quick buttons (+0.5, +1.0, -0.5)
                    Button(
                        onClick = {
                            val curVal = portionsInput.toDoubleOrNull() ?: 1.0
                            val next = (curVal + 0.5).coerceAtLeast(0.1)
                            onPortionsChanged(next.toString())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("+0.5", color = Color.White)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Button(
                        onClick = {
                            val curVal = portionsInput.toDoubleOrNull() ?: 1.0
                            val next = (curVal - 0.5).coerceAtLeast(0.1)
                            onPortionsChanged(next.toString())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("-0.5", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Submit Button
                Button(
                    onClick = {
                        val servings = portionsInput.toDoubleOrNull() ?: 1.0
                        onLogMeal(selectedMealType, servings)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("log_meal_submit_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Log", tint = PureBlack)
                        Text(
                            text = "Log Meal to $selectedMealType",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PureBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NutritionFactsGrid(food: PakistaniFoodEntity) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            FactItem(label = "Calories", value = "${food.calories.toInt()} kcal", color = NeonGreenPrimary, modifier = Modifier.weight(1f))
            FactItem(label = "Protein", value = "${food.proteinGrams.toInt()} g", color = Color.White, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            FactItem(label = "Carbohydrates", value = "${food.carbsGrams.toInt()} g", color = Color.White, modifier = Modifier.weight(1f))
            FactItem(label = "Fat", value = "${food.fatGrams.toInt()} g", color = Color.White, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            FactItem(label = "Dietary Fiber", value = "${food.fiberGrams.toInt()} g", color = TextSecondary, modifier = Modifier.weight(1f))
            FactItem(label = "Sugar", value = "${food.sugarGrams.toInt()} g", color = TextSecondary, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            FactItem(label = "Sodium", value = "${food.sodiumMg.toInt()} mg", color = TextSecondary, modifier = Modifier.weight(1f))
            FactItem(label = "Healthy Score", value = "${food.healthyScore}/100", color = if (food.healthyScore >= 70) StatusSuccess else StatusWarning, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun FactItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, ElevatedBackground),
        modifier = modifier.padding(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = label, fontSize = 11.sp, color = TextSecondary)
            Text(text = value, fontSize = 14.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
