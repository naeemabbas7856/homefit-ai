package com.example.ui.screens

import androidx.lifecycle.viewModelScope
import com.example.domain.repository.HomeFitRepository
import com.example.ui.base.BaseViewModel
import com.example.ui.base.UiEffect
import com.example.ui.base.UiEvent
import com.example.ui.base.UiState
import com.example.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * High-fidelity model representing a recently completed bodyweight workout.
 */
data class RecentWorkout(
    val title: String,
    val timeAgo: String,
    val duration: String
)

/**
 * UI State representing state for the premium dashboard screen.
 */
data class DashboardUiState(
    val userName: String = "Naeem",
    val age: Int = 26,
    val currentWeightKg: Double = 103.0,
    val targetWeightKg: Double = 90.0,
    val heightCm: Double = 175.0, // Used for BMI calculations
    val bodyFatPercentage: Double = 24.5,
    val currentLevel: Int = 4,
    val currentXp: Int = 320,
    val targetXp: Int = 500,
    val currentStreak: Int = 7,
    
    // Nutrition / Calories
    val loggedCaloriesKcal: Int = 1420,
    val targetCaloriesKcal: Int = 2150,
    val burnedCaloriesKcal: Int = 380,
    val proteinLoggedGrams: Int = 115,
    val proteinTargetGrams: Int = 160,
    
    // Core Trackers
    val waterIntakeGlasses: Int = 8,
    val targetWaterGlasses: Int = 12,
    val sleepDurationHours: Double = 7.5,
    val completedHabits: Int = 3,
    val totalHabits: Int = 5,
    
    // Gamification & Insights
    val greeting: String = "Assalamu Alaikum",
    val currentDate: String = "",
    val motivationalQuote: String = "The only bad workout is the one that didn't happen.",
    val currentChallengeTitle: String = "30-Day Bodyweight Hero",
    val currentChallengeProgress: Float = 0.65f,
    val weeklyWorkoutDaysCompleted: Int = 4, // out of 7
    val coachTip: String = "Your recovery score is 92%. Focus on deep range-of-motion squats today to preserve lean mass. Keep drinking water!",
    val isWaterAdding: Boolean = false,
    val workoutStatus: String = "Pending", // Pending, Completed
    
    // Charts & Lists
    val weightHistory: List<Pair<String, Double>> = listOf(
        "Mon" to 104.2,
        "Tue" to 103.8,
        "Wed" to 103.5,
        "Thu" to 103.4,
        "Fri" to 103.0,
        "Sat" to 103.0,
        "Sun" to 103.0
    ),
    val recentWorkouts: List<RecentWorkout> = listOf(
        RecentWorkout("Full Body Blast", "Yesterday", "35 mins"),
        RecentWorkout("Core Deficit Workout", "3 days ago", "20 mins"),
        RecentWorkout("Leg Endurance Blast", "5 days ago", "45 mins")
    )
) : UiState {
    // Calculated Properties
    val caloriesRemaining: Int get() = (targetCaloriesKcal - loggedCaloriesKcal + burnedCaloriesKcal).coerceAtLeast(0)
    val bmi: Double get() = {
        val heightM = heightCm / 100.0
        if (heightM > 0) currentWeightKg / (heightM * heightM) else 0.0
    }()
}

/**
 * Intents representing user actions on the Dashboard.
 */
sealed class DashboardUiEvent : UiEvent {
    object AddWaterGlass : DashboardUiEvent()
    object CompleteTodayWorkout : DashboardUiEvent()
    object RefreshCoachTip : DashboardUiEvent()
    data class LogWeight(val weight: Double) : DashboardUiEvent()
    data class LogMeal(val calories: Int, val protein: Int) : DashboardUiEvent()
    data class LogSleep(val hours: Double) : DashboardUiEvent()
    object ToggleHabit : DashboardUiEvent()
    object ClaimStreakReward : DashboardUiEvent()
}

/**
 * Side-effects emitted from the Dashboard (e.g. Navigation, Notifications).
 */
sealed class DashboardUiEffect : UiEffect {
    data class ShowToast(val message: String) : DashboardUiEffect()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: HomeFitRepository
) : BaseViewModel<DashboardUiState, DashboardUiEvent, DashboardUiEffect>(
    DashboardUiState()
) {
    init {
        initializeDashboardData()
    }

    private fun initializeDashboardData() {
        val today = DateTimeUtils.formatDisplayDate(DateTimeUtils.getCurrentDateString())
        val greetingStr = getDynamicGreeting()
        val quote = getRandomQuote()
        
        updateState {
            copy(
                currentDate = today,
                greeting = greetingStr,
                motivationalQuote = quote
            )
        }

        // Try to load any persistent metrics from the Room repository
        viewModelScope.launch {
            // Check if there is a saved user profile or settings
            val user = repository.getUserProfile().firstOrNull()
            user?.let {
                updateState {
                    copy(
                        userName = it.name,
                        age = it.age,
                        currentWeightKg = it.weightKg,
                        heightCm = it.heightCm
                    )
                }
            }
        }
    }

    private fun getDynamicGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
        return "Assalamu Alaikum, $timeGreeting"
    }

    private fun getRandomQuote(): String {
        val quotes = listOf(
            "The only bad workout is the one that didn't happen.",
            "Success isn't always about greatness. It's about consistency.",
            "Energy flows where attention goes. Keep your focus on your goals.",
            "Your body can stand almost anything. It's your mind that you have to convince.",
            "Small daily improvements over time lead to stunning results.",
            "Strength does not come from physical capacity. It comes from an indomitable will."
        )
        return quotes.random()
    }

    override fun handleEvent(event: DashboardUiEvent) {
        when (event) {
            is DashboardUiEvent.AddWaterGlass -> {
                if (currentState.waterIntakeGlasses < currentState.targetWaterGlasses) {
                    viewModelScope.launch {
                        updateState { copy(isWaterAdding = true) }
                        delay(200) // Fast, snappy response delay
                        val nextWater = currentState.waterIntakeGlasses + 1
                        val addedXp = 15
                        val nextXp = currentState.currentXp + addedXp
                        
                        updateState { 
                            copy(
                                waterIntakeGlasses = nextWater,
                                currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                                currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel,
                                isWaterAdding = false
                            )
                        }
                        sendEffect(DashboardUiEffect.ShowToast("Hydration Logged! +15 XP earned."))
                    }
                } else {
                    sendEffect(DashboardUiEffect.ShowToast("Daily water intake goal fully completed!"))
                }
            }
            is DashboardUiEvent.CompleteTodayWorkout -> {
                if (currentState.workoutStatus == "Pending") {
                    viewModelScope.launch {
                        val addedXp = 150
                        val nextXp = currentState.currentXp + addedXp
                        val updatedWorkouts = listOf(
                            RecentWorkout("Fat Shred Bodyweight Blast", "Just now", "35 mins")
                        ) + currentState.recentWorkouts
                        
                        updateState {
                            copy(
                                workoutStatus = "Completed",
                                burnedCaloriesKcal = burnedCaloriesKcal + 350,
                                currentStreak = currentStreak + 1,
                                weeklyWorkoutDaysCompleted = (weeklyWorkoutDaysCompleted + 1).coerceAtMost(7),
                                currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                                currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel,
                                recentWorkouts = updatedWorkouts.take(4)
                            )
                        }
                        sendEffect(DashboardUiEffect.ShowToast("Workout Completed! +150 XP. Weekly Streak Extended! 🔥"))
                    }
                } else {
                    sendEffect(DashboardUiEffect.ShowToast("You've already crushed today's workout!"))
                }
            }
            is DashboardUiEvent.RefreshCoachTip -> {
                val tips = listOf(
                    "Bodyweight tempo manipulation is your best friend. Slow down the eccentric phase (lowering) to double your fatigue!",
                    "Protein is crucial. Try adding 2 boiled eggs (Pakistani breakfast style) to hit your lean mass target today.",
                    "At 103 kg, high-impact jumping is hard on your joints. Emphasize standard slow squats over jump squats to protect your knees.",
                    "Your consistency is outstanding this week. Keep up the 30-45 minute workout discipline, Naeem!",
                    "Rest is as important as training. Ensure you target 7-8 hours of sound sleep tonight."
                )
                updateState { 
                    copy(
                        coachTip = tips.random(),
                        motivationalQuote = getRandomQuote()
                    ) 
                }
            }
            is DashboardUiEvent.LogWeight -> {
                val newWeight = event.weight
                viewModelScope.launch {
                    val updatedHistory = currentState.weightHistory.mapIndexed { index, pair ->
                        if (index == currentState.weightHistory.lastIndex) {
                            "Sun" to newWeight
                        } else {
                            pair
                        }
                    }
                    updateState {
                        copy(
                            currentWeightKg = newWeight,
                            weightHistory = updatedHistory
                        )
                    }
                    sendEffect(DashboardUiEffect.ShowToast("Weight updated to $newWeight kg! Chart refreshed."))
                }
            }
            is DashboardUiEvent.LogMeal -> {
                val nextCalories = currentState.loggedCaloriesKcal + event.calories
                val nextProtein = currentState.proteinLoggedGrams + event.protein
                val addedXp = 20
                val nextXp = currentState.currentXp + addedXp
                updateState {
                    copy(
                        loggedCaloriesKcal = nextCalories,
                        proteinLoggedGrams = nextProtein,
                        currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                        currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel
                    )
                }
                sendEffect(DashboardUiEffect.ShowToast("Meal Logged! +${event.calories} kcal, +${event.protein}g protein. +20 XP!"))
            }
            is DashboardUiEvent.LogSleep -> {
                val nextXp = currentState.currentXp + 25
                updateState {
                    copy(
                        sleepDurationHours = event.hours,
                        currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                        currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel
                    )
                }
                sendEffect(DashboardUiEffect.ShowToast("Sleep duration updated to ${event.hours}h! +25 XP!"))
            }
            is DashboardUiEvent.ToggleHabit -> {
                val newCompleted = if (currentState.completedHabits < currentState.totalHabits) {
                    currentState.completedHabits + 1
                } else {
                    0
                }
                val addedXp = if (newCompleted > 0) 10 else 0
                val nextXp = currentState.currentXp + addedXp
                updateState {
                    copy(
                        completedHabits = newCompleted,
                        currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                        currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel
                    )
                }
                if (newCompleted > 0) {
                    sendEffect(DashboardUiEffect.ShowToast("Habit completed! Keep building your routine. +10 XP!"))
                } else {
                    sendEffect(DashboardUiEffect.ShowToast("Habits progress reset for simulation."))
                }
            }
            is DashboardUiEvent.ClaimStreakReward -> {
                val addedXp = 100
                val nextXp = currentState.currentXp + addedXp
                updateState {
                    copy(
                        currentXp = if (nextXp >= targetXp) nextXp - targetXp else nextXp,
                        currentLevel = if (nextXp >= targetXp) currentLevel + 1 else currentLevel
                    )
                }
                sendEffect(DashboardUiEffect.ShowToast("Streak reward claimed! +100 XP gained! 🎁"))
            }
        }
    }
}
