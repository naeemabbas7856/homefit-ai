package com.example.domain.repository

import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

/**
 * Domain-level Repository interface to decouple the UI/ViewModel from SQLite Room implementation details.
 */
interface HomeFitRepository {

    // --- User Profile ---
    fun getUserProfile(): Flow<UserEntity?>
    suspend fun saveUserProfile(user: UserEntity)

    // --- Workouts & Exercises ---
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>
    suspend fun saveWorkout(workout: WorkoutEntity)
    fun getAllExercises(): Flow<List<ExerciseEntity>>
    fun getExerciseById(id: Int): Flow<ExerciseEntity?>
    suspend fun populateExercises(exercises: List<ExerciseEntity>)

    // --- Session History ---
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>
    fun getHistoryForSession(sessionId: Int): Flow<List<WorkoutHistoryEntity>>
    suspend fun saveCompletedSession(session: WorkoutSessionEntity, history: List<WorkoutHistoryEntity>)

    // --- Metrics ---
    fun getWeightHistory(): Flow<List<WeightHistoryEntity>>
    suspend fun logWeight(weight: WeightHistoryEntity)
    fun getBodyMeasurements(): Flow<List<BodyMeasurementEntity>>
    suspend fun logBodyMeasurement(measurement: BodyMeasurementEntity)

    // --- Water & Sleep ---
    fun getWaterIntakeForDate(date: String): Flow<WaterIntakeEntity?>
    fun getAllWaterIntake(): Flow<List<WaterIntakeEntity>>
    suspend fun logWaterIntake(water: WaterIntakeEntity)
    fun getAllSleepLogs(): Flow<List<SleepLogEntity>>
    suspend fun logSleep(sleep: SleepLogEntity)

    // --- Traditional Pakistani Diet ---
    fun getAllFoods(): Flow<List<PakistaniFoodEntity>>
    suspend fun populateFoods(foods: List<PakistaniFoodEntity>)
    suspend fun saveFood(food: PakistaniFoodEntity)
    suspend fun updateFoodFavoriteStatus(foodId: Int, isFavorite: Boolean)
    fun getMealsForDate(date: String): Flow<List<MealEntity>>
    fun getAllMeals(): Flow<List<MealEntity>>
    suspend fun logMeal(meal: MealEntity)
    suspend fun deleteMeal(mealId: Int)

    // --- Habits ---
    fun getActiveHabits(): Flow<List<HabitEntity>>
    suspend fun saveHabit(habit: HabitEntity)
    fun getHabitLogsForDate(date: String): Flow<List<HabitLogEntity>>
    suspend fun logHabitCompletion(log: HabitLogEntity)

    // --- Gamification ---
    fun getActiveChallenges(): Flow<List<ChallengeEntity>>
    suspend fun saveChallenge(challenge: ChallengeEntity)
    fun getAllAchievements(): Flow<List<AchievementEntity>>
    suspend fun unlockAchievement(achievement: AchievementEntity)

    // --- Favorites ---
    fun getFavoriteExercises(): Flow<List<FavoriteExerciseEntity>>
    suspend fun addFavoriteExercise(favorite: FavoriteExerciseEntity)
    suspend fun removeFavoriteExercise(exerciseId: Int)

    // --- Photos & Journal ---
    fun getProgressPhotos(): Flow<List<ProgressPhotoEntity>>
    suspend fun saveProgressPhoto(photo: ProgressPhotoEntity)
    fun getAllJournals(): Flow<List<JournalEntity>>
    suspend fun saveJournalEntry(journal: JournalEntity)

    // --- Settings ---
    fun getAppSettings(): Flow<SettingsEntity?>
    suspend fun saveAppSettings(settings: SettingsEntity)
}
