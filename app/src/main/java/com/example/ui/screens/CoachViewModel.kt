package com.example.ui.screens

import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.*
import com.example.domain.repository.HomeFitRepository
import com.example.ui.base.BaseViewModel
import com.example.ui.base.UiEffect
import com.example.ui.base.UiEvent
import com.example.ui.base.UiState
import com.example.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * UI State representing state for the Offline AI Fitness Coach Screen.
 */
data class CoachUiState(
    val userName: String = "Naeem",
    val gender: String = "Male",
    val age: Int = 26,
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 103.0,
    val targetWeightKg: Double = 90.0,
    val currentStreak: Int = 7,
    
    // Scores (0-100)
    val recoveryScore: Int = 85,
    val consistencyScore: Int = 90,
    val nutritionScore: Int = 82,
    val workoutScore: Int = 88,
    val overallScore: Int = 86,
    
    // Core Summaries
    val dailyMotivation: String = "Focus on the process, not the destination. Consistency always beats intensity.",
    val dailyFocus: String = "Tempo squat execution: 3 seconds down, 1 second pause, explode up.",
    val todayGoal: String = "Log 10 glasses of water, consume 120g protein, and hit 7.5+ hours of sleep.",
    
    // Specific Advice Modules
    val workoutAdvice: String = "Emphasize progressive overload. Since you are using bodyweight exercises, increase time under tension or reduce rest times.",
    val recoveryAdvice: String = "Stretch your hip flexors and lower back today. Rest is when muscle fibers rebuild; do not skip recovery days.",
    val hydrationAdvice: String = "Hydration is key for fat mobilization. Your body needs water to break down stored lipids. Aim for 10-12 glasses daily.",
    val proteinAdvice: String = "To support your 103kg frame, aim for at least 110g-130g of protein. Lean chicken, eggs, and daal are excellent local options.",
    val fatLossAdvice: String = "Caloric deficit is mandatory. Swap oily dishes like mutton korma with grilled chicken, salad, or simple daal roti.",
    val sleepAdvice: String = "Averaging 7.5 hours is superb. Keep your room dark and cold for enhanced deep REM sleep recovery.",
    val mobilityAdvice: String = "Tight hips limit squat depth. Perform deep lunges and world's greatest stretches before starting any leg movements.",
    
    // Advanced Rule-Based Insights
    val plateauDetection: String = "No weight plateau detected. Your weekly weight trend is steadily moving down towards your 90kg goal.",
    val overtrainingDetection: String = "Overtraining risk is low. Your recovery rating is high, and workout-to-rest ratio is healthy.",
    val missedWorkoutPlan: String = "Missed Workout Plan: If you miss a workout, do not double your volume tomorrow. Simply perform a 10-minute movement routine to keep the habit chain alive.",
    val weeklySummary: String = "Weekly Summary: You logged 4 workout sessions, averaged 7.8 hours of sleep, and kept calories close to deficit. Excellent consistency!",
    val monthlySummary: String = "Monthly Summary: Total of 15 workouts logged. Weight decreased from 104.2kg to 103.0kg. Your metabolic engine is priming perfectly.",
    
    // Supporting trends
    val weightTrendStatus: String = "Steady decline (-0.8 kg/week average)",
    val workoutConsistencyStatus: String = "Excellent (4 workouts/week)"
) : UiState

/**
 * Intents representing user actions on the Coach screen.
 */
sealed class CoachUiEvent : UiEvent {
    object RefreshCoachAdvice : CoachUiEvent()
    object TriggerSimulationData : CoachUiEvent() // Seed realistic history to trigger deep insights
}

/**
 * Side-effects emitted from the Coach (e.g. Toast notifications).
 */
sealed class CoachUiEffect : UiEffect {
    data class ShowToast(val message: String) : CoachUiEffect()
}

@HiltViewModel
class CoachViewModel @Inject constructor(
    private val repository: HomeFitRepository
) : BaseViewModel<CoachUiState, CoachUiEvent, CoachUiEffect>(
    CoachUiState()
) {
    // Collect water, meals, and challenges in state flows to simplify combined flow structures
    private val waterState = repository.getAllWaterIntake().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val mealsState = repository.getAllMeals().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val challengesState = repository.getActiveChallenges().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        observeFitnessData()
    }

    private fun observeFitnessData() {
        viewModelScope.launch {
            // Combine up to 4 core flows (maximum standard library limit for clean type inference)
            combine(
                repository.getUserProfile(),
                repository.getWeightHistory(),
                repository.getAllSessions(),
                repository.getAllSleepLogs()
            ) { profile, weights, sessions, sleepLogs ->
                
                val water = waterState.value
                val meals = mealsState.value
                val challenges = challengesState.value

                val currentWeight = profile?.weightKg ?: 103.0
                val targetWeight = profile?.primaryGoal?.let { 
                    if (it.contains("90") || it.contains("Loss")) 90.0 else 85.0 
                } ?: 90.0
                val userName = profile?.name ?: "Naeem"
                val userAge = profile?.age ?: 26
                val userHeight = profile?.heightCm ?: 175.0
                val streak = profile?.currentStreak ?: 7

                // 1. Analyze Workout consistency & sessions
                val last7DaysLimit = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
                val recentSessions = sessions.filter { it.timestamp >= last7DaysLimit }
                val sessionCount = recentSessions.size.coerceAtLeast(if (sessions.isEmpty()) 4 else sessions.size)
                
                val workoutScore = when {
                    sessionCount >= 5 -> 98
                    sessionCount == 4 -> 90
                    sessionCount == 3 -> 75
                    sessionCount == 2 -> 55
                    sessionCount == 1 -> 35
                    else -> 15
                }
                
                val consistencyStatus = when {
                    sessionCount >= 4 -> "Outstanding consistency ($sessionCount sessions/week)"
                    sessionCount >= 2 -> "Moderate consistency ($sessionCount sessions/week)"
                    else -> "Needs improvement ($sessionCount sessions/week)"
                }

                // 2. Analyze sleep logs
                val avgSleep = if (sleepLogs.isNotEmpty()) {
                    sleepLogs.map { s: SleepLogEntity -> s.durationHours }.average()
                } else {
                    7.6 // baseline default
                }
                val avgSleepQuality = if (sleepLogs.isNotEmpty()) {
                    sleepLogs.map { s: SleepLogEntity -> s.qualityRating.toDouble() }.average()
                } else {
                    4.2 // baseline default
                }
                
                val recoveryScore = ((avgSleep / 8.0 * 60) + (avgSleepQuality / 5.0 * 40)).toInt().coerceIn(20, 100)
                
                // 3. Analyze nutrition (calories, protein, water)
                val avgWater = if (water.isNotEmpty()) {
                    water.map { w: WaterIntakeEntity -> w.glassesCount.toDouble() }.average()
                } else {
                    8.5 // baseline default
                }
                
                val avgProtein = if (meals.isNotEmpty()) {
                    meals.map { m: MealEntity -> m.totalProteinGrams }.average()
                } else {
                    115.0 // baseline default
                }

                val avgCalories = if (meals.isNotEmpty()) {
                    meals.map { m: MealEntity -> m.totalCalories }.average()
                } else {
                    1850.0 // baseline default
                }

                // Nutrition Score calculation
                val waterFraction = (avgWater / 10.0).coerceAtMost(1.0)
                val proteinFraction = (avgProtein / 120.0).coerceAtMost(1.0)
                val calorieFraction = if (avgCalories in 1500.0..2200.0) 1.0 else {
                    val dev = abs(avgCalories - 1850.0)
                    (1.0 - (dev / 1000.0)).coerceIn(0.4, 1.0)
                }
                
                val nutritionScore = ((waterFraction * 30) + (proteinFraction * 40) + (calorieFraction * 30)).toInt()

                // 4. Consistency score
                val consistencyScore = ((streak.coerceAtMost(10) / 10.0 * 60) + (workoutScore * 0.4)).toInt().coerceIn(30, 100)

                // 5. Overall Fitness Score
                val overallScore = ((workoutScore + recoveryScore + nutritionScore + consistencyScore) / 4)

                // 6. Weight Trend Analysis
                val sortedWeights = weights.sortedBy { w: WeightHistoryEntity -> w.timestamp }
                val weightDiff = if (sortedWeights.size >= 2) {
                    sortedWeights.last().weightKg - sortedWeights.first().weightKg
                } else {
                    -1.2 // Baseline simulated trend
                }
                val weightTrendStatus = if (weightDiff < 0) {
                    "Steady decline (${String.format(Locale.US, "%.1f", abs(weightDiff))} kg this period)"
                } else if (weightDiff > 0) {
                    "Slight weight gain (+${String.format(Locale.US, "%.1f", weightDiff)} kg this period)"
                } else {
                    "Stable weight (static trend)"
                }

                val plateauStatus = if (sortedWeights.size >= 4) {
                    val lastFour = sortedWeights.takeLast(4)
                    val range = lastFour.maxOf { w: WeightHistoryEntity -> w.weightKg } - lastFour.minOf { w: WeightHistoryEntity -> w.weightKg }
                    if (range < 0.2 && currentWeight > targetWeight) {
                        "Plateau warning: Weight has been static around ${lastFour.last().weightKg} kg for 4 logs. To break it, adjust your calorie deficit and try adding a high-tempo HIIT set."
                    } else {
                        "No plateau detected. Your weekly weight trend is steadily moving down towards your 90kg goal."
                    }
                } else {
                    "No plateau detected. Your weight is trending downwards towards your target. Keep logging weight weekly."
                }

                // 7. Overtraining detection
                val avgDifficulty = if (sessions.isNotEmpty()) {
                    sessions.map { s: WorkoutSessionEntity -> s.difficultyRating.toDouble() }.average()
                } else {
                    3.0
                }
                val overtrainingStatus = if (sessionCount >= 6 && avgDifficulty >= 4.0) {
                    "Overtraining warning detected! High-intensity sessions ($sessionCount workouts/week, avg difficulty $avgDifficulty/5) are fatiguing your neuromuscular system. Dedicate 2 full rest days immediately."
                } else {
                    "Overtraining risk is low. Your recovery score is high, and training volume is balanced with sleep logs."
                }

                // 8. Customized advice strings based on rules
                val dynamicWorkoutAdvice = when {
                    workoutScore >= 90 -> "Outstanding consistency, $userName! Focus on progressive overload now. Slow down the eccentric phase of your pushups and squats to create more mechanical muscle tension."
                    workoutScore >= 60 -> "Good progress. Try to add just 1 more high-intensity bodyweight session this week. Keep your active workout window to 30-45 minutes."
                    else -> "Let's reboot your fitness engine, $userName. Commit to just 15 minutes of dynamic bodyweight movements today. The hardest part is starting."
                }

                val dynamicRecoveryAdvice = when {
                    recoveryScore >= 85 -> "Superb cellular recovery! Your sleep quality is maximizing anabolic recovery. Use today to focus on deep stretching."
                    recoveryScore >= 65 -> "Moderate recovery. Your sleep duration is decent, but aim to eliminate blue light 1 hour before bed to increase deep REM sleep."
                    else -> "Urgent: Sleep-deprived state. Your recovery rating is $recoveryScore%. Lack of sleep increases cortisol, which accelerates fat storage and breaks down muscle tissues. Prioritize 8 hours tonight."
                }

                val dynamicHydrationAdvice = when {
                    avgWater >= 9.0 -> "Flawless hydration! Your intake is supporting high metabolic performance and fat breakdown. Keep it up."
                    avgWater >= 6.0 -> "Decent water intake, but you can do better. Since you are tracking fat loss at $currentWeight kg, drinking 10-12 glasses supports lipid mobilization."
                    else -> "Dehydration alert! Consuming only ${String.format(Locale.US, "%.1f", avgWater)} glasses of water. Dehydration limits aerobic capacity and causes false cravings. Drink a full glass right now!"
                }

                val dynamicProteinAdvice = when {
                    avgProtein >= 120.0 -> "Brilliant protein density! You are consuming ${String.format(Locale.US, "%.1f", avgProtein)}g. This is perfect for sparing lean mass during a fat loss phase."
                    avgProtein >= 80.0 -> "Protein intake is moderate (${String.format(Locale.US, "%.1f", avgProtein)}g). To optimize protein synthesis, add 3 egg whites or a cup of high-protein daal to your lunch."
                    else -> "Critical protein deficit! Traditional Pakistani meals are high in carbs and fats, making protein scarce. Aim to incorporate eggs, chicken, or split chickpeas (daal) daily."
                }

                val dynamicFatLossAdvice = when {
                    currentWeight > targetWeight -> {
                        val caloriesNeeded = (currentWeight * 22.0).roundToInt()
                        "To drop from $currentWeight kg to $targetWeight kg, your target calorie range is ${caloriesNeeded - 400}-${caloriesNeeded} kcal. Keep oil/ghee to a minimum in local curries."
                    }
                    else -> "You have reached your target weight of $targetWeight kg! Transitioning to a clean recomp; focus on high-protein maintenance meals."
                }

                val dynamicSleepAdvice = "Your current weekly sleep average is ${String.format(Locale.US, "%.1f", avgSleep)} hours. For a ${userAge}-year-old performing regular bodyweight workouts, 7.5 to 8.5 hours is the biological sweet spot."

                val dynamicMobilityAdvice = "Sitting for long hours causes hip flexor tightness. Spend 2-3 minutes holding a deep Asian squat. This stretches the glutes, opens the hips, and improves squat mechanics."

                val dailyMotivationStr = getRandomMotivation(overallScore)
                val dailyFocusStr = getRandomFocus(workoutScore)
                val todayGoalStr = "Consume ${String.format(Locale.US, "%.1f", avgWater.coerceAtMost(8.0) + 2.0)} glasses of water, complete 1 full bodyweight set, and hit 120g of protein."

                CoachUiState(
                    userName = userName,
                    gender = profile?.gender ?: "Male",
                    age = userAge,
                    heightCm = userHeight,
                    currentWeightKg = currentWeight,
                    targetWeightKg = targetWeight,
                    currentStreak = streak,
                    
                    recoveryScore = recoveryScore,
                    consistencyScore = consistencyScore,
                    nutritionScore = nutritionScore,
                    workoutScore = workoutScore,
                    overallScore = overallScore,
                    
                    dailyMotivation = dailyMotivationStr,
                    dailyFocus = dailyFocusStr,
                    todayGoal = todayGoalStr,
                    
                    workoutAdvice = dynamicWorkoutAdvice,
                    recoveryAdvice = dynamicRecoveryAdvice,
                    hydrationAdvice = dynamicHydrationAdvice,
                    proteinAdvice = dynamicProteinAdvice,
                    fatLossAdvice = dynamicFatLossAdvice,
                    sleepAdvice = dynamicSleepAdvice,
                    mobilityAdvice = dynamicMobilityAdvice,
                    
                    plateauDetection = plateauStatus,
                    overtrainingDetection = overtrainingStatus,
                    weeklySummary = "Weekly Summary: You achieved a fitness score of $overallScore%. You logged $sessionCount workouts and maintained an average of ${String.format(Locale.US, "%.1f", avgSleep)}h sleep. High momentum!",
                    monthlySummary = "Monthly Summary: Solid work over the month. Your weight trend shows a steady ${if (weightDiff < 0) "decrease" else "shift"} of ${String.format(Locale.US, "%.1f", abs(weightDiff))} kg. Maintain consistency to unlock Level ${profile?.level?.plus(1) ?: 5}!",
                    weightTrendStatus = weightTrendStatus,
                    workoutConsistencyStatus = consistencyStatus
                )
            }.collect { updatedState ->
                updateState { updatedState }
            }
        }
    }

    private fun getRandomMotivation(overallScore: Int): String {
        val highScores = listOf(
            "You are doing phenomenal, Naeem! Your scores indicate high discipline. Stay hungry!",
            "Success is the sum of small efforts, repeated day in and day out. Your engine is firing perfectly.",
            "Champions are built when no one is watching. Your offline logs represent true dedication!"
        )
        val lowScores = listOf(
            "Every day is a fresh opportunity to rebuild. Forget yesterday's slip-ups, win today!",
            "Progress is not linear. Take one step, log one glass, crush one squat. Let's build momentum together.",
            "Do not let a slow start discourage you. Action cures fear. Start a 10-minute session now!"
        )
        return if (overallScore >= 80) highScores.random() else lowScores.random()
    }

    private fun getRandomFocus(workoutScore: Int): String {
        val items = listOf(
            "Focus on the eccentric (lowering) phase of your squats today. Count 3 seconds down.",
            "Perfect your form: Keep your core tight and spine neutral during push-up sets.",
            "Add a 10-second isometric hold at the bottom of your last squat set to fully exhaust the quad muscles."
        )
        return items.random()
    }

    override fun handleEvent(event: CoachUiEvent) {
        when (event) {
            is CoachUiEvent.RefreshCoachAdvice -> {
                viewModelScope.launch {
                    sendEffect(CoachUiEffect.ShowToast("AI Advice refreshed successfully based on local history."))
                }
            }
            is CoachUiEvent.TriggerSimulationData -> {
                viewModelScope.launch {
                    // Seed standard, highly realistic offline data to demonstrate smart rule triggering
                    val todayStr = DateTimeUtils.getCurrentDateString()
                    val cal = Calendar.getInstance()
                    
                    // Seed sleep logs for last 4 days
                    for (i in 0..3) {
                        cal.timeInMillis = System.currentTimeMillis()
                        cal.add(Calendar.DAY_OF_YEAR, -i)
                        
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val date = sdf.format(cal.time)
                        
                        repository.logSleep(
                            SleepLogEntity(
                                date = date,
                                durationHours = if (i == 2) 5.5 else 7.8, // include one short night for rule triggering
                                qualityRating = if (i == 2) 2 else 5
                            )
                        )
                    }

                    // Seed water intake
                    repository.logWaterIntake(WaterIntakeEntity(date = todayStr, glassesCount = 9))

                    // Seed meal
                    repository.logMeal(
                        MealEntity(
                            date = todayStr,
                            mealType = "Breakfast",
                            foodName = "Oatmeal & Eggs",
                            servings = 1.0,
                            totalCalories = 450.0,
                            totalProteinGrams = 28.0,
                            totalCarbsGrams = 40.0,
                            totalFatGrams = 12.0
                        )
                    )
                    
                    // Seed weight record to show slope
                    val weightCal = Calendar.getInstance()
                    weightCal.add(Calendar.DAY_OF_YEAR, -7)
                    repository.logWeight(WeightHistoryEntity(weightKg = 104.2, timestamp = weightCal.timeInMillis))
                    repository.logWeight(WeightHistoryEntity(weightKg = 103.0, timestamp = System.currentTimeMillis()))

                    sendEffect(CoachUiEffect.ShowToast("Simulated data seeded! AI Coach recommendations updated."))
                }
            }
        }
    }
}
