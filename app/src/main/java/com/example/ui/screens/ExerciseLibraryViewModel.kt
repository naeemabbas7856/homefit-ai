package com.example.ui.screens

import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.ExerciseEntity
import com.example.data.local.entities.FavoriteExerciseEntity
import com.example.data.local.initial.DefaultExercises
import com.example.domain.repository.HomeFitRepository
import com.example.ui.base.BaseViewModel
import com.example.ui.base.UiEffect
import com.example.ui.base.UiEvent
import com.example.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State representing state for the offline exercise library list and detailed sheet view.
 */
data class ExerciseLibraryUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedDifficulty: String? = null,
    val selectedMuscleGroup: String? = null,
    val showFavoritesOnly: Boolean = false,
    val selectedExerciseId: Int? = null, // If set, opens the detailed sheet
    val isLoading: Boolean = true,
    val categories: List<String> = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Mobility"),
    val difficulties: List<String> = listOf("Beginner", "Intermediate", "Advanced"),
    val muscleGroups: List<String> = listOf(
        "Chest", "Back", "Legs", "Abs", "Shoulders", "Triceps", "Biceps", "Lats", "Upper Back", "Hamstrings", "Quads", "Glutes", "Calves", "Core"
    )
) : UiState {
    
    // Dynamic filtered projection based on active state criteria
    val filteredExercises: List<ExerciseEntity>
        get() {
            return exercises.filter { exercise ->
                val matchesSearch = searchQuery.isEmpty() ||
                        exercise.name.contains(searchQuery, ignoreCase = true) ||
                        exercise.description.contains(searchQuery, ignoreCase = true) ||
                        exercise.targetMuscles.any { it.contains(searchQuery, ignoreCase = true) }

                val matchesCategory = selectedCategory == null || exercise.category.equals(selectedCategory, ignoreCase = true)
                val matchesDifficulty = selectedDifficulty == null || exercise.difficulty.equals(selectedDifficulty, ignoreCase = true)
                val matchesMuscleGroup = selectedMuscleGroup == null || exercise.targetMuscles.contains(selectedMuscleGroup)
                val matchesFavorites = !showFavoritesOnly || favoriteIds.contains(exercise.id)

                matchesSearch && matchesCategory && matchesDifficulty && matchesMuscleGroup && matchesFavorites
            }
        }

    val selectedExercise: ExerciseEntity?
        get() = exercises.find { it.id == selectedExerciseId }
}

/**
 * User Intents (Events) for the Exercise Library
 */
sealed class ExerciseLibraryUiEvent : UiEvent {
    object LoadData : ExerciseLibraryUiEvent()
    data class Search(val query: String) : ExerciseLibraryUiEvent()
    data class SelectCategory(val category: String?) : ExerciseLibraryUiEvent()
    data class SelectDifficulty(val difficulty: String?) : ExerciseLibraryUiEvent()
    data class SelectMuscleGroup(val muscleGroup: String?) : ExerciseLibraryUiEvent()
    data class ToggleFavoriteFilter(val enabled: Boolean) : ExerciseLibraryUiEvent()
    data class ToggleExerciseFavorite(val exerciseId: Int) : ExerciseLibraryUiEvent()
    data class OpenExerciseDetails(val exerciseId: Int?) : ExerciseLibraryUiEvent()
    object ClearFilters : ExerciseLibraryUiEvent()
}

/**
 * One-shot UI effects emitted from the Exercise Library
 */
sealed class ExerciseLibraryUiEffect : UiEffect {
    data class ShowToast(val message: String) : ExerciseLibraryUiEffect()
}

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val repository: HomeFitRepository
) : BaseViewModel<ExerciseLibraryUiState, ExerciseLibraryUiEvent, ExerciseLibraryUiEffect>(
    ExerciseLibraryUiState()
) {

    init {
        seedAndLoadDatabase()
    }

    private fun seedAndLoadDatabase() {
        viewModelScope.launch {
            // Load and automatically seed if empty
            repository.getAllExercises().collect { exercisesList ->
                if (exercisesList.isEmpty()) {
                    repository.populateExercises(DefaultExercises.list)
                } else {
                    updateState {
                        copy(
                            exercises = exercisesList,
                            isLoading = false
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            // Listen reactively to changes in favorites list
            repository.getFavoriteExercises().collect { favorites ->
                val favIds = favorites.map { it.id }.toSet()
                updateState {
                    copy(favoriteIds = favIds)
                }
            }
        }
    }

    override fun handleEvent(event: ExerciseLibraryUiEvent) {
        when (event) {
            is ExerciseLibraryUiEvent.LoadData -> {
                seedAndLoadDatabase()
            }
            is ExerciseLibraryUiEvent.Search -> {
                updateState { copy(searchQuery = event.query) }
            }
            is ExerciseLibraryUiEvent.SelectCategory -> {
                updateState { copy(selectedCategory = event.category) }
            }
            is ExerciseLibraryUiEvent.SelectDifficulty -> {
                updateState { copy(selectedDifficulty = event.difficulty) }
            }
            is ExerciseLibraryUiEvent.SelectMuscleGroup -> {
                updateState { copy(selectedMuscleGroup = event.muscleGroup) }
            }
            is ExerciseLibraryUiEvent.ToggleFavoriteFilter -> {
                updateState { copy(showFavoritesOnly = event.enabled) }
            }
            is ExerciseLibraryUiEvent.ToggleExerciseFavorite -> {
                toggleFavorite(event.exerciseId)
            }
            is ExerciseLibraryUiEvent.OpenExerciseDetails -> {
                updateState { copy(selectedExerciseId = event.exerciseId) }
            }
            is ExerciseLibraryUiEvent.ClearFilters -> {
                updateState {
                    copy(
                        searchQuery = "",
                        selectedCategory = null,
                        selectedDifficulty = null,
                        selectedMuscleGroup = null,
                        showFavoritesOnly = false
                    )
                }
            }
        }
    }

    private fun toggleFavorite(exerciseId: Int) {
        viewModelScope.launch {
            val isFavorite = currentState.favoriteIds.contains(exerciseId)
            if (isFavorite) {
                repository.removeFavoriteExercise(exerciseId)
                sendEffect(ExerciseLibraryUiEffect.ShowToast("Removed from Favorites"))
            } else {
                repository.addFavoriteExercise(FavoriteExerciseEntity(id = exerciseId))
                sendEffect(ExerciseLibraryUiEffect.ShowToast("Added to Favorites! ❤️"))
            }
        }
    }
}
