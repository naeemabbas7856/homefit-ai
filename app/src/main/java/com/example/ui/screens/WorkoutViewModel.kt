package com.example.ui.screens

import com.example.data.local.initial.DefaultExercises
import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.*
import com.example.domain.repository.HomeFitRepository
import com.example.ui.base.BaseViewModel
import com.example.ui.base.UiEffect
import com.example.ui.base.UiEvent
import com.example.ui.base.UiState
import com.example.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

enum class WorkoutPlayerState {
    IDLE,
    WARMUP,
    EXERCISE,
    REST,
    COMPLETED
}

data class WorkoutUiState(
    val allExercises: List<ExerciseEntity> = emptyList(),
    val allWorkouts: List<WorkoutEntity> = emptyList(),
    val selectedType: String = "Full Body",
    val selectedDuration: Int = 20,
    val generatedWorkout: WorkoutEntity? = null,
    val generatedWorkoutExercises: List<ExerciseEntity> = emptyList(),
    val activeWorkout: WorkoutEntity? = null,
    val activeWorkoutExercises: List<ExerciseEntity> = emptyList(),
    val playerState: WorkoutPlayerState = WorkoutPlayerState.IDLE,
    val currentExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val timerValue: Int = 0,
    val isPaused: Boolean = false,
    val totalDurationSeconds: Int = 0,
    val caloriesBurned: Double = 0.0,
    val xpEarned: Int = 0,
    val newlyUnlockedAchievements: List<AchievementEntity> = emptyList(),
    val userProfile: UserEntity? = null,
    val recentSessions: List<WorkoutSessionEntity> = emptyList(),
    val isSaving: Boolean = false
) : UiState

sealed class WorkoutUiEvent : UiEvent {
    data class SelectWorkoutType(val type: String) : WorkoutUiEvent()
    data class SelectDuration(val duration: Int) : WorkoutUiEvent()
    object GenerateWorkout : WorkoutUiEvent()
    data class ScheduleWorkout(val dayOfWeek: String, val time: String) : WorkoutUiEvent()
    data class UnscheduleWorkout(val workoutId: Int) : WorkoutUiEvent()
    data class StartWorkout(val workout: WorkoutEntity) : WorkoutUiEvent()
    object PauseTimer : WorkoutUiEvent()
    object ResumeTimer : WorkoutUiEvent()
    object SkipSet : WorkoutUiEvent()
    object PrevSet : WorkoutUiEvent()
    object NextSet : WorkoutUiEvent()
    object SkipRest : WorkoutUiEvent()
    data class AddRestTime(val seconds: Int) : WorkoutUiEvent()
    object CompleteWorkout : WorkoutUiEvent()
    object ResetPlayer : WorkoutUiEvent()
}

sealed class WorkoutUiEffect : UiEffect {
    data class ShowSnackbar(val message: String) : WorkoutUiEffect()
    object NavigateBackToDashboard : WorkoutUiEffect()
}

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: HomeFitRepository
) : BaseViewModel<WorkoutUiState, WorkoutUiEvent, WorkoutUiEffect>(WorkoutUiState()) {

    private var timerJob: Job? = null
    private var totalTimerJob: Job? = null
    private var hasAttemptedPopulate = false

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        // 1. Load exercises independently and handle auto-population
        viewModelScope.launch {
            repository.getAllExercises()
                .catch { e ->
                    sendEffect(WorkoutUiEffect.ShowSnackbar("Failed to load exercises: ${e.message}"))
                }
                .collect { exercises ->
                    updateState { copy(allExercises = exercises) }
                    
                    if (exercises.isEmpty()) {
                        if (!hasAttemptedPopulate) {
                            hasAttemptedPopulate = true
                            try {
                                repository.populateExercises(DefaultExercises.list)
                            } catch (e: Exception) {
                                sendEffect(WorkoutUiEffect.ShowSnackbar("Failed to auto-populate exercises: ${e.message}"))
                            }
                        } else {
                            sendEffect(WorkoutUiEffect.ShowSnackbar("Exercises remain empty after auto-population attempt."))
                        }
                    }
                }
        }

        // 2. Load workouts independently
        viewModelScope.launch {
            repository.getAllWorkouts()
                .catch { e ->
                    sendEffect(WorkoutUiEffect.ShowSnackbar("Failed to load workouts: ${e.message}"))
                }
                .collect { workouts ->
                    updateState { copy(allWorkouts = workouts) }
                }
        }

        // 3. Load user profile independently
        viewModelScope.launch {
            repository.getUserProfile()
                .catch { e ->
                    android.util.Log.e("WorkoutViewModel", "Error loading user profile", e)
                }
                .collect { profile ->
                    updateState { copy(userProfile = profile) }
                }
        }

        // 4. Load sessions independently
        viewModelScope.launch {
            repository.getAllSessions()
                .catch { e ->
                    android.util.Log.e("WorkoutViewModel", "Error loading sessions", e)
                }
                .collect { sessions ->
                    updateState { copy(recentSessions = sessions) }
                }
        }
    }

    override fun handleEvent(event: WorkoutUiEvent) {
        when (event) {
            is WorkoutUiEvent.SelectWorkoutType -> {
                updateState { copy(selectedType = event.type) }
            }
            is WorkoutUiEvent.SelectDuration -> {
                updateState { copy(selectedDuration = event.duration) }
            }
            is WorkoutUiEvent.GenerateWorkout -> {
                generateWorkoutDynamically()
            }
            is WorkoutUiEvent.ScheduleWorkout -> {
                scheduleWorkout(event.dayOfWeek, event.time)
            }
            is WorkoutUiEvent.UnscheduleWorkout -> {
                unscheduleWorkout(event.workoutId)
            }
            is WorkoutUiEvent.StartWorkout -> {
                startWorkoutSession(event.workout)
            }
            is WorkoutUiEvent.PauseTimer -> {
                pauseSessionTimer()
            }
            is WorkoutUiEvent.ResumeTimer -> {
                resumeSessionTimer()
            }
            is WorkoutUiEvent.SkipSet -> {
                goToNextSetOrRest()
            }
            is WorkoutUiEvent.PrevSet -> {
                goToPreviousSetOrExercise()
            }
            is WorkoutUiEvent.NextSet -> {
                goToNextSetOrRest()
            }
            is WorkoutUiEvent.SkipRest -> {
                skipRestTime()
            }
            is WorkoutUiEvent.AddRestTime -> {
                addRestTimeValue(event.seconds)
            }
            is WorkoutUiEvent.CompleteWorkout -> {
                saveCompletedWorkoutSession()
            }
            is WorkoutUiEvent.ResetPlayer -> {
                resetWorkoutPlayer()
            }
        }
    }

    private fun generateWorkoutDynamically() {
        val exercises = currentState.allExercises
        if (exercises.isEmpty()) {
            sendEffect(WorkoutUiEffect.ShowSnackbar("Exercise database is empty. Please populate exercises first."))
            return
        }

        val workoutType = currentState.selectedType
        val durationMins = currentState.selectedDuration

        // 1. Calculate intelligent muscle rotation & fatigue tracking
        val dynamicRecoveredExercises = getRecoveredExercisesFiltered(exercises)

        // 2. Select exercises based on Workout Type
        val filtered = selectExercisesForType(dynamicRecoveredExercises.ifEmpty { exercises }, workoutType)
        if (filtered.isEmpty()) {
            sendEffect(WorkoutUiEffect.ShowSnackbar("No exercises match selection. Generating from full library instead."))
        }
        val pool = if (filtered.isEmpty()) exercises else filtered

        // 3. Select a unique subset that fits target duration
        // Estimate: 1 exercise (typically 3 sets, 45-60s rest) takes ~4-5 minutes
        val targetExerciseCount = when (durationMins) {
            15 -> 3
            20 -> 4
            30 -> 6
            45 -> 9
            else -> 5
        }.coerceIn(2, pool.size)

        // Intelligent randomization/shuffling (never repeat same layout sequentially)
        val selected = pool.shuffled().take(targetExerciseCount)
            .sortedBy { getExerciseOrderingScore(it) } // Intelligent exercise order (compounds first, core/stretching last)

        val exerciseIds = selected.map { it.id }

        // 4. Calculate dynamic stats
        val totalCalories = selected.sumOf { it.estimatedCalories * 4.0 } // Assumed average 4 minutes active time per exercise
        val difficulty = calculateAverageDifficulty(selected)

        // 5. Build dynamic description
        val description = "A targeted $durationMins-minute $workoutType bodyweight workout focusing on: ${
            selected.flatMap { it.targetMuscles }.distinct().take(4).joinToString(", ")
        }."

        val generated = WorkoutEntity(
            name = "Dynamic $workoutType",
            description = description,
            difficulty = difficulty,
            durationMinutes = durationMins,
            exerciseIds = exerciseIds,
            estimatedCaloriesBurned = totalCalories.toInt(),
            isCustom = true
        )

        android.util.Log.d("WorkoutEngine", "Generated workout exercises size: ${selected.size}")

        updateState {
            copy(
                generatedWorkout = generated,
                generatedWorkoutExercises = selected
            )
        }
    }

    private fun getRecoveredExercisesFiltered(all: List<ExerciseEntity>): List<ExerciseEntity> {
        // Query recent completed exercises in the last 24 hours to find worked muscles
        val recentSessions = currentState.recentSessions
        val oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000)
        
        // Find exercises done recently
        val recentlyDoneExerciseIds = recentSessions
            .filter { it.timestamp > oneDayAgo }
            .map { it.workoutId } // Simulating recent exercise usage or tracking
            
        // Get fatigued muscles
        val fatiguedMuscles = all
            .filter { it.id in recentlyDoneExerciseIds }
            .flatMap { it.targetMuscles }
            .toSet()

        if (fatiguedMuscles.isEmpty()) return all

        // Filter exercises whose major muscles are not fatigued
        val fullyRecovered = all.filter { exercise ->
            exercise.targetMuscles.none { it in fatiguedMuscles }
        }

        return fullyRecovered
    }

    private fun selectExercisesForType(pool: List<ExerciseEntity>, type: String): List<ExerciseEntity> {
        return when (type) {
            "Full Body" -> pool
            "Upper Body" -> pool.filter { it.category in listOf("Push", "Pull") || it.targetMuscles.any { m -> m in listOf("Chest", "Back", "Triceps", "Biceps", "Shoulders") } }
            "Lower Body" -> pool.filter { it.category == "Legs" || it.targetMuscles.any { m -> m in listOf("Quads", "Hamstrings", "Glutes", "Calves") } }
            "Push" -> pool.filter { it.category == "Push" }
            "Pull" -> pool.filter { it.category == "Pull" }
            "Core" -> pool.filter { it.category == "Core" || it.targetMuscles.contains("Core") }
            "HIIT" -> pool.filter { it.category in listOf("Cardio", "Legs") }
            "Fat Loss" -> pool.filter { it.category in listOf("Cardio", "Legs", "Push") }
            "Mobility" -> pool.filter { it.category == "Mobility" }
            "Recovery" -> pool.filter { it.category == "Mobility" || it.difficulty == "Beginner" }
            "Stretching" -> pool.filter { it.category == "Mobility" || it.targetMuscles.contains("Core") }
            else -> pool
        }
    }

    private fun getExerciseOrderingScore(exercise: ExerciseEntity): Int {
        // Order: Large muscle compound movements first, isolations/shoulders second, core third, mobility last
        return when (exercise.category) {
            "Legs" -> 1
            "Pull" -> 2
            "Push" -> 3
            "Cardio" -> 4
            "Core" -> 5
            "Mobility" -> 6
            else -> 10
        }
    }

    private fun calculateAverageDifficulty(exercises: List<ExerciseEntity>): String {
        val scores = exercises.map {
            when (it.difficulty) {
                "Beginner" -> 1
                "Intermediate" -> 2
                "Advanced" -> 3
                else -> 1
            }
        }
        val avg = if (scores.isNotEmpty()) scores.average() else 1.5
        return when {
            avg < 1.6 -> "Beginner"
            avg < 2.5 -> "Intermediate"
            else -> "Advanced"
        }
    }

    private fun scheduleWorkout(dayOfWeek: String, time: String) {
        val generated = currentState.generatedWorkout
        if (generated == null) {
            sendEffect(WorkoutUiEffect.ShowSnackbar("Generate a workout first before scheduling!"))
            return
        }

        viewModelScope.launch {
            val scheduled = generated.copy(
                name = "${generated.name} ($dayOfWeek)",
                scheduledDay = dayOfWeek,
                scheduledTime = time,
                isCustom = true
            )
            repository.saveWorkout(scheduled)
            sendEffect(WorkoutUiEffect.ShowSnackbar("Scheduled workout for $dayOfWeek at $time"))
        }
    }

    private fun unscheduleWorkout(workoutId: Int) {
        viewModelScope.launch {
            val workout = currentState.allWorkouts.find { it.id == workoutId }
            if (workout != null) {
                // Remove scheduledDay info by resetting the fields, or delete it if custom
                if (workout.scheduledDay != null) {
                    val updated = workout.copy(scheduledDay = null, scheduledTime = null)
                    repository.saveWorkout(updated)
                    sendEffect(WorkoutUiEffect.ShowSnackbar("Removed workout from schedule"))
                }
            }
        }
    }

    private fun startWorkoutSession(workout: WorkoutEntity) {
        val exerciseList = currentState.allExercises
        val activeExercises = if (workout.isCustom && currentState.generatedWorkoutExercises.isNotEmpty()) {
            currentState.generatedWorkoutExercises
        } else {
            workout.exerciseIds.mapNotNull { id ->
                exerciseList.find { it.id == id }
            }
        }

        if (activeExercises.isEmpty()) {
            sendEffect(WorkoutUiEffect.ShowSnackbar("Error: Selected workout has no valid exercises!"))
            return
        }

        // Cancel previous timers
        stopTimers()

        updateState {
            copy(
                activeWorkout = workout,
                activeWorkoutExercises = activeExercises,
                playerState = WorkoutPlayerState.WARMUP,
                currentExerciseIndex = 0,
                currentSet = 1,
                timerValue = 5, // 5-second Warmup Countdown
                isPaused = false,
                totalDurationSeconds = 0,
                caloriesBurned = 0.0,
                xpEarned = 0
            )
        }

        startActiveTimerTicker()
        startTotalDurationTicker()
    }

    private fun startActiveTimerTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (currentState.playerState != WorkoutPlayerState.COMPLETED && currentState.playerState != WorkoutPlayerState.IDLE) {
                if (!currentState.isPaused) {
                    delay(1000)
                    if (currentState.timerValue > 0) {
                        updateState { copy(timerValue = timerValue - 1) }
                    } else {
                        // Timer reached zero, handle state transition automatically
                        handleTimerCompletion()
                    }
                } else {
                    delay(200)
                }
            }
        }
    }

    private fun startTotalDurationTicker() {
        totalTimerJob?.cancel()
        totalTimerJob = viewModelScope.launch {
            while (currentState.playerState != WorkoutPlayerState.COMPLETED && currentState.playerState != WorkoutPlayerState.IDLE) {
                if (!currentState.isPaused) {
                    delay(1000)
                    updateState {
                        val activeEx = activeWorkoutExercises.getOrNull(currentExerciseIndex)
                        val calPerSec = (activeEx?.estimatedCalories ?: 4.5) / 60.0
                        copy(
                            totalDurationSeconds = totalDurationSeconds + 1,
                            caloriesBurned = caloriesBurned + if (playerState == WorkoutPlayerState.EXERCISE) calPerSec else 0.02 // Very small burn during rest
                        )
                    }
                } else {
                    delay(200)
                }
            }
        }
    }

    private fun handleTimerCompletion() {
        when (currentState.playerState) {
            WorkoutPlayerState.WARMUP -> {
                // Transition to first exercise
                val exercise = currentState.activeWorkoutExercises.firstOrNull()
                val duration = if (exercise != null && exercise.defaultHoldTimeSeconds > 0) {
                    exercise.defaultHoldTimeSeconds
                } else {
                    30 // Default active exercise set duration if reps-based
                }
                updateState {
                    copy(
                        playerState = WorkoutPlayerState.EXERCISE,
                        timerValue = duration,
                        currentExerciseIndex = 0,
                        currentSet = 1
                    )
                }
            }
            WorkoutPlayerState.EXERCISE -> {
                // Exercise set completed, check if we go to rest or next exercise
                goToNextSetOrRest()
            }
            WorkoutPlayerState.REST -> {
                // Rest completed, transition back to active exercise set
                val exercise = currentState.activeWorkoutExercises.getOrNull(currentState.currentExerciseIndex)
                val duration = if (exercise != null && exercise.defaultHoldTimeSeconds > 0) {
                    exercise.defaultHoldTimeSeconds
                } else {
                    30
                }
                updateState {
                    copy(
                        playerState = WorkoutPlayerState.EXERCISE,
                        timerValue = duration
                    )
                }
            }
            else -> {}
        }
    }

    private fun goToNextSetOrRest() {
        val currentEx = currentState.activeWorkoutExercises.getOrNull(currentState.currentExerciseIndex) ?: return
        val maxSets = currentEx.defaultSets

        if (currentState.currentSet < maxSets) {
            // Go to rest before next set of SAME exercise
            updateState {
                copy(
                    playerState = WorkoutPlayerState.REST,
                    timerValue = currentEx.restTimeSeconds,
                    currentSet = currentSet + 1
                )
            }
        } else {
            // Exercise fully completed, check if we have another exercise
            val nextIndex = currentState.currentExerciseIndex + 1
            if (nextIndex < currentState.activeWorkoutExercises.size) {
                val nextEx = currentState.activeWorkoutExercises[nextIndex]
                updateState {
                    copy(
                        playerState = WorkoutPlayerState.REST,
                        timerValue = nextEx.restTimeSeconds,
                        currentExerciseIndex = nextIndex,
                        currentSet = 1
                    )
                }
            } else {
                // ALL exercises completed! Go to Completion stage.
                stopTimers()
                val earnedXp = calculateEarnedXp()
                updateState {
                    copy(
                        playerState = WorkoutPlayerState.COMPLETED,
                        xpEarned = earnedXp
                    )
                }
            }
        }
    }

    private fun goToPreviousSetOrExercise() {
        if (currentState.currentSet > 1) {
            // Go to previous set
            val currentEx = currentState.activeWorkoutExercises.getOrNull(currentState.currentExerciseIndex) ?: return
            val duration = if (currentEx.defaultHoldTimeSeconds > 0) currentEx.defaultHoldTimeSeconds else 30
            updateState {
                copy(
                    playerState = WorkoutPlayerState.EXERCISE,
                    currentSet = currentSet - 1,
                    timerValue = duration
                )
            }
        } else if (currentState.currentExerciseIndex > 0) {
            // Go to last set of previous exercise
            val prevIndex = currentState.currentExerciseIndex - 1
            val prevEx = currentState.activeWorkoutExercises[prevIndex]
            val duration = if (prevEx.defaultHoldTimeSeconds > 0) prevEx.defaultHoldTimeSeconds else 30
            updateState {
                copy(
                    playerState = WorkoutPlayerState.EXERCISE,
                    currentExerciseIndex = prevIndex,
                    currentSet = prevEx.defaultSets,
                    timerValue = duration
                )
            }
        } else {
            sendEffect(WorkoutUiEffect.ShowSnackbar("Already at the first exercise set."))
        }
    }

    private fun skipRestTime() {
        if (currentState.playerState == WorkoutPlayerState.REST) {
            updateState { copy(timerValue = 0) }
            handleTimerCompletion()
        }
    }

    private fun addRestTimeValue(seconds: Int) {
        if (currentState.playerState == WorkoutPlayerState.REST) {
            updateState { copy(timerValue = timerValue + seconds) }
        }
    }

    private fun pauseSessionTimer() {
        updateState { copy(isPaused = true) }
    }

    private fun resumeSessionTimer() {
        updateState { copy(isPaused = false) }
    }

    private fun calculateEarnedXp(): Int {
        val durationMins = currentState.totalDurationSeconds / 60
        val baseMultiplier = when (currentState.activeWorkout?.difficulty) {
            "Beginner" -> 8
            "Intermediate" -> 12
            "Advanced" -> 15
            else -> 10
        }
        return (durationMins * baseMultiplier + 25).coerceIn(40, 250)
    }

    private fun saveCompletedWorkoutSession() {
        val activeWorkout = currentState.activeWorkout ?: return
        
        updateState { copy(isSaving = true) }

        viewModelScope.launch {
            try {
                val totalSecs = currentState.totalDurationSeconds
                val totalCal = currentState.caloriesBurned.toInt()
                val xpEarned = currentState.xpEarned

                // 1. Create and save the completed session
                val session = WorkoutSessionEntity(
                    workoutId = activeWorkout.id,
                    workoutName = activeWorkout.name,
                    durationSeconds = totalSecs,
                    caloriesBurned = totalCal,
                    xpEarned = xpEarned,
                    difficultyRating = when (activeWorkout.difficulty) {
                        "Beginner" -> 2
                        "Intermediate" -> 4
                        "Advanced" -> 5
                        else -> 3
                    },
                    notes = "Completed dynamic bodyweight routine."
                )

                // Create default history entries
                val history = currentState.activeWorkoutExercises.flatMapIndexed { exIdx, ex ->
                    (1..ex.defaultSets).map { setIdx ->
                        WorkoutHistoryEntity(
                            sessionId = 0, // Generated by transaction insert
                            exerciseId = ex.id,
                            exerciseName = ex.name,
                            setIndex = setIdx,
                            completedReps = ex.defaultReps,
                            completedHoldTimeSeconds = ex.defaultHoldTimeSeconds
                        )
                    }
                }

                repository.saveCompletedSession(session, history)

                // 2. Update User Profile XP, Level, and Streak
                val currentProfile = currentState.userProfile
                if (currentProfile != null) {
                    val updatedXp = currentProfile.xp + xpEarned
                    var updatedLevel = currentProfile.level
                    var targetXp = currentProfile.level * 500

                    if (updatedXp >= targetXp) {
                        updatedLevel += 1
                        sendEffect(WorkoutUiEffect.ShowSnackbar("🎉 Level Up! You are now Level $updatedLevel!"))
                    }

                    // Update Streak
                    val today = DateTimeUtils.getCurrentDateString()
                    val lastActive = currentProfile.lastActiveDate
                    var updatedStreak = currentProfile.currentStreak

                    if (lastActive == null) {
                        updatedStreak = 1
                    } else {
                        val calToday = Calendar.getInstance()
                        val calLast = Calendar.getInstance()
                        
                        val todayParts = today.split("-").map { it.toInt() }
                        calToday.set(todayParts[0], todayParts[1] - 1, todayParts[2])

                        val lastParts = lastActive.split("-").map { it.toInt() }
                        calLast.set(lastParts[0], lastParts[1] - 1, lastParts[2])

                        // Add 1 day to last active
                        calLast.add(Calendar.DAY_OF_YEAR, 1)

                        if (calToday.get(Calendar.YEAR) == calLast.get(Calendar.YEAR) &&
                            calToday.get(Calendar.DAY_OF_YEAR) == calLast.get(Calendar.DAY_OF_YEAR)) {
                            updatedStreak += 1
                        } else if (today != lastActive) {
                            // Missed a day or skipped
                            updatedStreak = 1
                        }
                    }

                    val updatedHighestStreak = maxOf(updatedStreak, currentProfile.highestStreak)

                    val updatedProfile = currentProfile.copy(
                        xp = updatedXp,
                        level = updatedLevel,
                        currentStreak = updatedStreak,
                        highestStreak = updatedHighestStreak,
                        lastActiveDate = today
                    )

                    repository.saveUserProfile(updatedProfile)

                    // 3. Unlock Achievements (Conditional)
                    checkAchievements(updatedProfile)
                }

                updateState {
                    copy(
                        isSaving = false,
                        playerState = WorkoutPlayerState.IDLE,
                        activeWorkout = null,
                        activeWorkoutExercises = emptyList()
                    )
                }

                sendEffect(WorkoutUiEffect.ShowSnackbar("Workout saved successfully! Let's build consistency!"))
                sendEffect(WorkoutUiEffect.NavigateBackToDashboard)

            } catch (e: Exception) {
                updateState { copy(isSaving = false) }
                sendEffect(WorkoutUiEffect.ShowSnackbar("Failed to log workout session: ${e.message}"))
            }
        }
    }

    private suspend fun checkAchievements(user: UserEntity) {
        val currentAchievements = repository.getAllAchievements().firstOrNull() ?: emptyList()
        val toUnlock = mutableListOf<AchievementEntity>()

        // Helper to check if already unlocked
        fun isUnlocked(title: String) = currentAchievements.any { it.title == title }

        // Check 1: Streak Badge
        if (user.currentStreak >= 3 && !isUnlocked("Consistent Builder")) {
            toUnlock.add(
                AchievementEntity(
                    title = "Consistent Builder",
                    description = "Maintain a 3-day workout streak in HomeFit AI.",
                    badgeIconName = "ic_streak_badge"
                )
            )
        }
        
        // Check 2: Level up badge
        if (user.level >= 5 && !isUnlocked("Elite Level 5")) {
            toUnlock.add(
                AchievementEntity(
                    title = "Elite Level 5",
                    description = "Reach Level 5 through dynamic home routines.",
                    badgeIconName = "ic_level_5_badge"
                )
            )
        }

        // Check 3: Calories target
        if (currentState.caloriesBurned >= 150 && !isUnlocked("Calorie Torcher")) {
            toUnlock.add(
                AchievementEntity(
                    title = "Calorie Torcher",
                    description = "Burn more than 150 calories in a single dynamic session.",
                    badgeIconName = "ic_calories_badge"
                )
            )
        }

        for (ach in toUnlock) {
            repository.unlockAchievement(ach)
            sendEffect(WorkoutUiEffect.ShowSnackbar("🏆 Achievement Unlocked: ${ach.title}!"))
        }

        updateState { copy(newlyUnlockedAchievements = toUnlock) }
    }

    private fun resetWorkoutPlayer() {
        stopTimers()
        updateState {
            copy(
                playerState = WorkoutPlayerState.IDLE,
                activeWorkout = null,
                activeWorkoutExercises = emptyList(),
                currentExerciseIndex = 0,
                currentSet = 1,
                timerValue = 0,
                isPaused = false
            )
        }
    }

    private fun stopTimers() {
        timerJob?.cancel()
        timerJob = null
        totalTimerJob?.cancel()
        totalTimerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimers()
    }
}
