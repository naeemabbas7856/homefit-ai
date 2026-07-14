package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.ExerciseEntity
import com.example.ui.theme.*
import kotlin.math.sin

@Composable
fun ExerciseLibraryScreen(
    viewModel: ExerciseLibraryViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Listen to Toast side effects
    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ExerciseLibraryUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Intercept back presses to exit details screen smoothly
    BackHandler(enabled = state.selectedExerciseId != null) {
        viewModel.handleEvent(ExerciseLibraryUiEvent.OpenExerciseDetails(null))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        AnimatedContent(
            targetState = state.selectedExerciseId,
            transitionSpec = {
                if (targetState != null) {
                    // Slide in details screen from right
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width } + fadeOut()
                    )
                } else {
                    // Slide list screen back from left
                    (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> width } + fadeOut()
                    )
                }
            },
            label = "ScreenTransition"
        ) { exerciseId ->
            if (exerciseId != null) {
                val selectedExercise = state.selectedExercise
                if (selectedExercise != null) {
                    ExerciseDetailScreen(
                        exercise = selectedExercise,
                        isFavorite = state.favoriteIds.contains(selectedExercise.id),
                        onBack = {
                            viewModel.handleEvent(ExerciseLibraryUiEvent.OpenExerciseDetails(null))
                        },
                        onToggleFavorite = {
                            viewModel.handleEvent(ExerciseLibraryUiEvent.ToggleExerciseFavorite(selectedExercise.id))
                        }
                    )
                } else {
                    // Fallback to list if not found
                    ExerciseListContent(state = state, viewModel = viewModel)
                }
            } else {
                ExerciseListContent(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ExerciseListContent(
    state: ExerciseLibraryUiState,
    viewModel: ExerciseLibraryViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // --- Header Section ---
        Text(
            text = "Exercise Library",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "40 expert-curated bodyweight exercises for Naeem",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // --- Search bar ---
        TextField(
            value = state.searchQuery,
            onValueChange = { viewModel.handleEvent(ExerciseLibraryUiEvent.Search(it)) },
            placeholder = { Text("Search exercises, muscles, etc.", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = NeonGreenPrimary) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.handleEvent(ExerciseLibraryUiEvent.Search("")) },
                        modifier = Modifier.testTag("clear_search_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = DarkCharcoal,
                unfocusedContainerColor = DarkCharcoal,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = NeonGreenPrimary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- Active Filter Summary & Clear Option ---
        val isAnyFilterActive = state.selectedCategory != null ||
                state.selectedDifficulty != null ||
                state.selectedMuscleGroup != null ||
                state.showFavoritesOnly

        if (isAnyFilterActive) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Active Filters",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreenPrimary
                )
                Text(
                    text = "Clear All",
                    color = StatusError,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { viewModel.handleEvent(ExerciseLibraryUiEvent.ClearFilters) }
                        .testTag("clear_all_filters")
                        .padding(4.dp)
                )
            }
        }

        // --- Horizontal Scrolling Filter Rows ---
        // 1. Categories
        FilterRow(
            items = state.categories,
            selectedItem = state.selectedCategory,
            onSelect = { viewModel.handleEvent(ExerciseLibraryUiEvent.SelectCategory(it)) },
            tagPrefix = "cat"
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        // 2. Difficulties & Favorites Switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Favorites Filter Chip
            FilterChip(
                selected = state.showFavoritesOnly,
                onClick = { viewModel.handleEvent(ExerciseLibraryUiEvent.ToggleFavoriteFilter(!state.showFavoritesOnly)) },
                label = { Text("Favorites ❤️", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = StatusError.copy(alpha = 0.25f),
                    selectedLabelColor = Color.White,
                    containerColor = DarkCharcoal,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = state.showFavoritesOnly,
                    borderColor = if (state.showFavoritesOnly) StatusError else Color.Transparent,
                    selectedBorderColor = StatusError,
                    borderWidth = 1.dp
                ),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("filter_favorites")
            )

            // Difficulties Scrollable List
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.difficulties) { difficulty ->
                    val selected = state.selectedDifficulty == difficulty
                    FilterChip(
                        selected = selected,
                        onClick = {
                            viewModel.handleEvent(
                                ExerciseLibraryUiEvent.SelectDifficulty(if (selected) null else difficulty)
                            )
                        },
                        label = { Text(difficulty, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonGreenPrimary,
                            selectedLabelColor = PureBlack,
                            containerColor = DarkCharcoal,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("filter_difficulty_$difficulty")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Muscle Groups
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(state.muscleGroups) { muscle ->
                val selected = state.selectedMuscleGroup == muscle
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.handleEvent(
                            ExerciseLibraryUiEvent.SelectMuscleGroup(if (selected) null else muscle)
                        )
                    },
                    label = { Text(muscle, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonGreenSecondary,
                        selectedLabelColor = PureBlack,
                        containerColor = DarkCharcoal,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("filter_muscle_$muscle")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- List Content / Loading / Empty State ---
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonGreenPrimary)
            }
        } else {
            val list = state.filteredExercises
            if (list.isEmpty()) {
                EmptyStateView(onResetFilters = { viewModel.handleEvent(ExerciseLibraryUiEvent.ClearFilters) })
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(list, key = { it.id }) { exercise ->
                        ExerciseItemCard(
                            exercise = exercise,
                            isFavorite = state.favoriteIds.contains(exercise.id),
                            onClick = {
                                viewModel.handleEvent(ExerciseLibraryUiEvent.OpenExerciseDetails(exercise.id))
                            },
                            onFavoriteToggle = {
                                viewModel.handleEvent(ExerciseLibraryUiEvent.ToggleExerciseFavorite(exercise.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterRow(
    items: List<String>,
    selectedItem: String?,
    onSelect: (String?) -> Unit,
    tagPrefix: String
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items) { item ->
            val selected = selectedItem == item
            FilterChip(
                selected = selected,
                onClick = { onSelect(if (selected) null else item) },
                label = { Text(item, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonGreenPrimary,
                    selectedLabelColor = PureBlack,
                    containerColor = DarkCharcoal,
                    labelColor = TextSecondary
                ),
                modifier = Modifier.testTag("filter_${tagPrefix}_$item")
            )
        }
    }
}

@Composable
fun ExerciseItemCard(
    exercise: ExerciseEntity,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = 0.5.dp,
                color = if (isFavorite) StatusError.copy(alpha = 0.4f) else ElevatedBackground,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("exercise_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stylized category icon circle
            val iconInfo = getCategoryIcon(exercise.category)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconInfo.second.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconInfo.first,
                    contentDescription = exercise.category,
                    tint = iconInfo.second,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Difficulty level indicator pill
                    Box(
                        modifier = Modifier
                            .background(
                                color = getDifficultyColor(exercise.difficulty).copy(alpha = 0.12f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = exercise.difficulty,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = getDifficultyColor(exercise.difficulty)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = exercise.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Target muscles horizontal pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    exercise.targetMuscles.take(3).forEach { muscle ->
                        Box(
                            modifier = Modifier
                                .background(GlassWhite, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = muscle,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    if (exercise.targetMuscles.size > 3) {
                        Text(
                            text = "+${exercise.targetMuscles.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = NeonGreenPrimary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Favorite Heart Action (Min 48x48dp touch target)
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("exercise_favorite_toggle_${exercise.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (isFavorite) StatusError else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(onResetFilters: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(DarkCharcoal, RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = "No Exercises",
                tint = TextSecondary,
                modifier = Modifier.size(56.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "No Exercises Found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Try adjusting your search keywords, category filters, or target muscles.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onResetFilters,
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("reset_filters_button")
            ) {
                Text("Reset Filters", color = PureBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- DETAIL VIEW COMPONENT ---
@Composable
fun ExerciseDetailScreen(
    exercise: ExerciseEntity,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("exercise_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Exercise Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("exercise_detail_fav_btn")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFavorite) StatusError else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        containerColor = PureBlack
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Name & Description Banner
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Category pill
                        Box(
                            modifier = Modifier
                                .background(NeonGreenPrimary.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = exercise.category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeonGreenPrimary
                            )
                        }

                        // Difficulty pill
                        Box(
                            modifier = Modifier
                                .background(getDifficultyColor(exercise.difficulty).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = exercise.difficulty,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = getDifficultyColor(exercise.difficulty)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = exercise.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                }
            }

            // 2. Beautiful Circular Technique Visualizer (GIF Placeholder)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Technique Visualizer (Biomechanical Loop)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreenPrimary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        BiomechanicalVisualizerCanvas(
                            category = exercise.category,
                            modifier = Modifier
                                .size(180.dp)
                                .clip(CircleShape)
                                .background(PureBlack)
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Showing dynamic target activation loop for ${exercise.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3. Recommended KPI Metrics (Sets, Reps, Rest, Calories)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sets KPI
                    KpiCard(
                        title = "Sets",
                        value = "${exercise.defaultSets}",
                        unit = "rounds",
                        icon = Icons.Default.Accessibility,
                        modifier = Modifier.weight(1f)
                    )

                    // Reps KPI
                    KpiCard(
                        title = "Reps / Hold",
                        value = if (exercise.defaultHoldTimeSeconds > 0) "${exercise.defaultHoldTimeSeconds}s" else "${exercise.defaultReps}",
                        unit = if (exercise.defaultHoldTimeSeconds > 0) "isometric" else "repetitions",
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )

                    // Rest KPI
                    KpiCard(
                        title = "Rest",
                        value = "${exercise.restTimeSeconds}s",
                        unit = "recovery",
                        icon = Icons.Default.HourglassEmpty,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Target Muscles Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Target Muscles",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        FlowRow(
                            horizontalGap = 8.dp,
                            verticalGap = 8.dp
                        ) {
                            exercise.targetMuscles.forEach { muscle ->
                                Box(
                                    modifier = Modifier
                                        .background(NeonGreenPrimary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .border(0.5.dp, NeonGreenPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = muscle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Calorie Burn Pill
                            Box(
                                modifier = Modifier
                                    .background(StatusWarning.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .border(0.5.dp, StatusWarning.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.FlashOn, contentDescription = "Calories", tint = StatusWarning, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${exercise.estimatedCalories} kcal/min",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StatusWarning,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Detailed Step-by-Step Instructions
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Execution Steps",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    exercise.instructions.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(NeonGreenPrimary.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, NeonGreenPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = NeonGreenPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                lineHeight = 20.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. Common Mistakes Section (Critical Warning Style)
            if (exercise.commonMistakes.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusError.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StatusError.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Common Mistakes",
                                    tint = StatusError
                                )
                                Text(
                                    text = "Common Mistakes to Avoid",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusError
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            exercise.commonMistakes.forEach { mistake ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        color = StatusError,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = mistake,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Progressions & Safety Alternatives
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title
                        Text(
                            text = "Scaling & Progressions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        // Beginner progression
                        if (exercise.beginnerVersion.isNotEmpty()) {
                            ProgressionItem(
                                title = "Beginner Variation",
                                description = exercise.beginnerVersion,
                                icon = Icons.Default.ArrowDownward,
                                iconColor = NeonGreenPrimary
                            )
                        }

                        // Advanced progression
                        if (exercise.advancedVersion.isNotEmpty()) {
                            ProgressionItem(
                                title = "Advanced Challenge",
                                description = exercise.advancedVersion,
                                icon = Icons.Default.ArrowUpward,
                                iconColor = StatusWarning
                            )
                        }

                        // Injury safe alternative
                        if (exercise.injurySafeAlternative.isNotEmpty()) {
                            HorizontalDivider(color = ElevatedBackground, thickness = 0.5.dp)
                            ProgressionItem(
                                title = "Injury-Safe Alternative",
                                description = exercise.injurySafeAlternative,
                                icon = Icons.Default.Security,
                                iconColor = StatusInfo
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(0.5.dp, ElevatedBackground, RoundedCornerShape(12.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Text(
                text = unit,
                fontSize = 8.sp,
                color = TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ProgressionItem(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(iconColor.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                lineHeight = 16.sp
            )
        }
    }
}

/**
 * A beautiful, highly performant dynamic biomechanical looping canvas
 * representing muscles contract-release waves.
 */
@Composable
fun BiomechanicalVisualizerCanvas(
    category: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Biomechanics")
    
    // Animate a phase offset between 0 and 2*PI for looping sine waves
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )

    // Animate radial pulse of active muscle fibers
    val musclePulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MusclePulse"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2, height / 2)
        val outerRadius = width / 2.3f

        // 1. Draw grid backdrop (radar scan style)
        drawCircle(
            color = ElevatedBackground.copy(alpha = 0.2f),
            radius = outerRadius,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = ElevatedBackground.copy(alpha = 0.1f),
            radius = outerRadius * 0.6f,
            style = Stroke(width = 1.dp.toPx())
        )
        drawLine(
            color = ElevatedBackground.copy(alpha = 0.15f),
            start = Offset(center.x - outerRadius, center.y),
            end = Offset(center.x + outerRadius, center.y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = ElevatedBackground.copy(alpha = 0.15f),
            start = Offset(center.x, center.y - outerRadius),
            end = Offset(center.x, center.y + outerRadius),
            strokeWidth = 1.dp.toPx()
        )

        // 2. Draw dynamic contract/release biomechanical paths based on exercise category
        when (category) {
            "Push" -> {
                // Draw pushing pistons or concentric pectorals rings
                val pulseColor = NeonGreenPrimary.copy(alpha = 0.15f * musclePulse)
                drawCircle(color = pulseColor, radius = outerRadius * 0.75f * musclePulse)

                // Biomechanical lines representing chest load
                val pathStroke = Stroke(width = 2.dp.toPx())
                drawCircle(
                    color = NeonGreenPrimary.copy(alpha = 0.8f),
                    radius = outerRadius * 0.4f + 10f * sin(wavePhase),
                    style = pathStroke
                )
                drawCircle(
                    color = NeonGreenSecondary.copy(alpha = 0.4f),
                    radius = outerRadius * 0.65f + 15f * sin(wavePhase + 1.5f),
                    style = pathStroke
                )
            }
            "Pull" -> {
                // Wave paths representing pulling fibers
                val points = 60
                val pathY = height * 0.5f
                val amplitude = 25f * musclePulse
                
                for (i in 0 until points) {
                    val x = (width / points) * i
                    val relativeX = x / width
                    val sineVal = sin(relativeX * 3 * Math.PI.toFloat() + wavePhase)
                    val y = pathY + amplitude * sineVal
                    
                    drawCircle(
                        color = NeonGreenSecondary.copy(alpha = 0.7f),
                        radius = 3.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
            "Legs" -> {
                // Expanding rings of lower body quad activation
                val strokeWidth = 3.dp.toPx()
                drawCircle(
                    color = NeonGreenPrimary.copy(alpha = 0.8f * (1f - musclePulse)),
                    radius = outerRadius * musclePulse,
                    style = Stroke(width = strokeWidth)
                )
                drawCircle(
                    color = NeonGreenSecondary.copy(alpha = 0.4f * musclePulse),
                    radius = outerRadius * (1f - musclePulse + 0.3f).coerceAtMost(1f),
                    style = Stroke(width = strokeWidth)
                )
            }
            else -> {
                // Core, Cardio or Warmup generic biomechanical waves
                val points = 36
                for (i in 0 until points) {
                    val angle = (2 * Math.PI / points) * i
                    val radiusVariation = 15f * sin(i * 0.5f + wavePhase) * musclePulse
                    val r = outerRadius * 0.6f + radiusVariation
                    val x = center.x + r * Math.cos(angle).toFloat()
                    val y = center.y + r * Math.sin(angle).toFloat()

                    drawCircle(
                        color = NeonGreenPrimary,
                        radius = 2.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                    
                    // Connecting lines to center for tech appearance
                    drawLine(
                        color = GlassWhite,
                        start = center,
                        end = Offset(x, y),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }
            }
        }

        // Draw center radar hub
        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = center)
        drawCircle(
            color = NeonGreenPrimary,
            radius = 8.dp.toPx(),
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Super lightweight Custom FlowRow implementation to avoid external library constraints
 */
@Composable
fun FlowRow(
    horizontalGap: androidx.compose.ui.unit.Dp = 8.dp,
    verticalGap: androidx.compose.ui.unit.Dp = 8.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val layoutWidth = constraints.maxWidth
        
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentRowWidth = 0
        
        val horizontalGapPx = horizontalGap.roundToPx()
        val verticalGapPx = verticalGap.roundToPx()

        placeables.forEach { placeable ->
            if (currentRowWidth + placeable.width + horizontalGapPx > layoutWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + horizontalGapPx
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        val height = rows.sumOf { row -> row.maxOf { it.height } } + (rows.size - 1).coerceAtLeast(0) * verticalGapPx
        
        layout(layoutWidth, height) {
            var y = 0
            rows.forEach { row ->
                var x = 0
                val rowHeight = row.maxOf { it.height }
                row.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + horizontalGapPx
                }
                y += rowHeight + verticalGapPx
            }
        }
    }
}

// Helpers
fun getCategoryIcon(category: String): Pair<ImageVector, Color> {
    return when (category.lowercase()) {
        "push" -> Icons.Default.FitnessCenter to NeonGreenPrimary
        "pull" -> Icons.Default.TrendingUp to NeonGreenSecondary
        "legs" -> Icons.Default.Accessibility to StatusInfo
        "core" -> Icons.Default.Security to StatusWarning
        "cardio" -> Icons.Default.DirectionsRun to StatusError
        else -> Icons.Default.Info to TextSecondary
    }
}

fun getDifficultyColor(difficulty: String): Color {
    return when (difficulty.lowercase()) {
        "beginner" -> NeonGreenPrimary
        "intermediate" -> StatusWarning
        "advanced" -> StatusError
        else -> TextSecondary
    }
}
