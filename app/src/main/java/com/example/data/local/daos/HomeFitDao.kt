package com.example.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

/**
 * High-performance Data Access Object (DAO) for the HomeFit AI offline storage system.
 * Groups database interactions into consolidated reactive flows and thread-safe suspended write commands.
 */
@Dao
interface HomeFitDao {

    // --- USER PROFILE ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(user: UserEntity)


    // --- WORKOUTS & EXERCISES ---
    @Query("SELECT * FROM workouts ORDER BY id ASC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity)

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseById(id: Int): Flow<ExerciseEntity?>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)


    // --- SESSION TRACKING ---
    @Query("SELECT * FROM workout_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Query("SELECT * FROM workout_history WHERE sessionId = :sessionId")
    fun getHistoryForSession(sessionId: Int): Flow<List<WorkoutHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutHistory(history: List<WorkoutHistoryEntity>)


    // --- MEASUREMENTS & WEIGHT ---
    @Query("SELECT * FROM weight_history ORDER BY timestamp DESC")
    fun getWeightHistory(): Flow<List<WeightHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightRecord(weight: WeightHistoryEntity)

    @Query("SELECT * FROM body_measurements ORDER BY timestamp DESC")
    fun getBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurement(measurement: BodyMeasurementEntity)


    // --- WATER & SLEEP ---
    @Query("SELECT * FROM water_intake WHERE date = :date LIMIT 1")
    fun getWaterIntakeForDate(date: String): Flow<WaterIntakeEntity?>

    @Query("SELECT * FROM water_intake ORDER BY date DESC")
    fun getAllWaterIntake(): Flow<List<WaterIntakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterIntake(water: WaterIntakeEntity)

    @Query("SELECT * FROM sleep_logs ORDER BY date DESC")
    fun getAllSleepLogs(): Flow<List<SleepLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(sleep: SleepLogEntity)


    // --- PAKISTANI FOOD & DIET ---
    @Query("SELECT * FROM pakistani_food_database ORDER BY name ASC")
    fun getAllFoods(): Flow<List<PakistaniFoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<PakistaniFoodEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: PakistaniFoodEntity)

    @Query("UPDATE pakistani_food_database SET isFavorite = :isFavorite WHERE id = :foodId")
    suspend fun updateFoodFavoriteStatus(foodId: Int, isFavorite: Boolean)

    @Query("SELECT * FROM meals WHERE date = :date ORDER BY timestamp DESC")
    fun getMealsForDate(date: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals ORDER BY date DESC")
    fun getAllMeals(): Flow<List<MealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE id = :mealId")
    suspend fun deleteMeal(mealId: Int)


    // --- HABITS ---
    @Query("SELECT * FROM habits WHERE isActive = 1")
    fun getActiveHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Query("SELECT * FROM habit_logs WHERE date = :date")
    fun getHabitLogsForDate(date: String): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity)


    // --- GAMIFICATION ---
    @Query("SELECT * FROM challenges WHERE isCompleted = 0")
    fun getActiveChallenges(): Flow<List<ChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Query("SELECT * FROM achievements ORDER BY unlockedAt DESC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)


    // --- FAVORITES ---
    @Query("SELECT * FROM favorite_exercises")
    fun getFavoriteExercises(): Flow<List<FavoriteExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteExercise(favorite: FavoriteExerciseEntity)

    @Query("DELETE FROM favorite_exercises WHERE id = :exerciseId")
    suspend fun removeFavoriteExercise(exerciseId: Int)


    // --- PROGRESS PHOTOS & JOURNAL ---
    @Query("SELECT * FROM progress_photos ORDER BY timestamp DESC")
    fun getProgressPhotos(): Flow<List<ProgressPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressPhoto(photo: ProgressPhotoEntity)

    @Query("SELECT * FROM journals ORDER BY date DESC")
    fun getAllJournals(): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: JournalEntity)


    // --- APP SETTINGS ---
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getAppSettings(): Flow<SettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppSettings(settings: SettingsEntity)


    // --- TRANSACTIONS ---
    @Transaction
    suspend fun logCompletedSession(session: WorkoutSessionEntity, histories: List<WorkoutHistoryEntity>) {
        val sessionId = insertSession(session).toInt()
        val mappedHistories = histories.map { it.copy(sessionId = sessionId) }
        insertWorkoutHistory(mappedHistories)
    }
}
