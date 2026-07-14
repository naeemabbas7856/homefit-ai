package com.example.data.repository

import com.example.data.local.daos.HomeFitDao
import com.example.data.local.entities.*
import com.example.data.local.initial.DefaultExercises
import com.example.domain.repository.HomeFitRepository
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete implementation of [HomeFitRepository] delegating operations directly to the local Room DAO.
 * Annotated with [Inject] to allow Hilt to provide this instance globally.
 */
@Singleton
class HomeFitRepositoryImpl @Inject constructor(
    private val dao: HomeFitDao
) : HomeFitRepository {

    init {
        @OptIn(DelicateCoroutinesApi::class)
        GlobalScope.launch(Dispatchers.IO) {
            try {
                if (dao.getExerciseCount() == 0) {
                    populateExercises(DefaultExercises.list)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getUserProfile(): Flow<UserEntity?> = dao.getUserProfile()
    
    override suspend fun saveUserProfile(user: UserEntity) = dao.insertUserProfile(user)

    override fun getAllWorkouts(): Flow<List<WorkoutEntity>> = dao.getAllWorkouts()

    override suspend fun saveWorkout(workout: WorkoutEntity) = dao.insertWorkout(workout)

    override fun getAllExercises(): Flow<List<ExerciseEntity>> = dao.getAllExercises()

    override fun getExerciseById(id: Int): Flow<ExerciseEntity?> = dao.getExerciseById(id)

    override suspend fun populateExercises(exercises: List<ExerciseEntity>) = dao.insertExercises(exercises)

    override fun getAllSessions(): Flow<List<WorkoutSessionEntity>> = dao.getAllSessions()

    override fun getHistoryForSession(sessionId: Int): Flow<List<WorkoutHistoryEntity>> = 
        dao.getHistoryForSession(sessionId)

    override suspend fun saveCompletedSession(
        session: WorkoutSessionEntity,
        history: List<WorkoutHistoryEntity>
    ) = dao.logCompletedSession(session, history)

    override fun getWeightHistory(): Flow<List<WeightHistoryEntity>> = dao.getWeightHistory()

    override suspend fun logWeight(weight: WeightHistoryEntity) = dao.insertWeightRecord(weight)

    override fun getBodyMeasurements(): Flow<List<BodyMeasurementEntity>> = dao.getBodyMeasurements()

    override suspend fun logBodyMeasurement(measurement: BodyMeasurementEntity) = 
        dao.insertBodyMeasurement(measurement)

    override fun getWaterIntakeForDate(date: String): Flow<WaterIntakeEntity?> = 
        dao.getWaterIntakeForDate(date)

    override fun getAllWaterIntake(): Flow<List<WaterIntakeEntity>> = dao.getAllWaterIntake()

    override suspend fun logWaterIntake(water: WaterIntakeEntity) = dao.insertWaterIntake(water)

    override fun getAllSleepLogs(): Flow<List<SleepLogEntity>> = dao.getAllSleepLogs()

    override suspend fun logSleep(sleep: SleepLogEntity) = dao.insertSleepLog(sleep)

    override fun getAllFoods(): Flow<List<PakistaniFoodEntity>> = dao.getAllFoods()

    override suspend fun populateFoods(foods: List<PakistaniFoodEntity>) = dao.insertFoods(foods)

    override suspend fun saveFood(food: PakistaniFoodEntity) = dao.insertFood(food)

    override suspend fun updateFoodFavoriteStatus(foodId: Int, isFavorite: Boolean) = 
        dao.updateFoodFavoriteStatus(foodId, isFavorite)

    override fun getMealsForDate(date: String): Flow<List<MealEntity>> = dao.getMealsForDate(date)

    override fun getAllMeals(): Flow<List<MealEntity>> = dao.getAllMeals()

    override suspend fun logMeal(meal: MealEntity) = dao.insertMeal(meal)

    override suspend fun deleteMeal(mealId: Int) = dao.deleteMeal(mealId)

    override fun getActiveHabits(): Flow<List<HabitEntity>> = dao.getActiveHabits()

    override suspend fun saveHabit(habit: HabitEntity) = dao.insertHabit(habit)

    override fun getHabitLogsForDate(date: String): Flow<List<HabitLogEntity>> = 
        dao.getHabitLogsForDate(date)

    override suspend fun logHabitCompletion(log: HabitLogEntity) = dao.insertHabitLog(log)

    override fun getActiveChallenges(): Flow<List<ChallengeEntity>> = dao.getActiveChallenges()

    override suspend fun saveChallenge(challenge: ChallengeEntity) = dao.insertChallenge(challenge)

    override fun getAllAchievements(): Flow<List<AchievementEntity>> = dao.getAllAchievements()

    override suspend fun unlockAchievement(achievement: AchievementEntity) = 
        dao.insertAchievement(achievement)

    override fun getFavoriteExercises(): Flow<List<FavoriteExerciseEntity>> = dao.getFavoriteExercises()

    override suspend fun addFavoriteExercise(favorite: FavoriteExerciseEntity) = 
        dao.insertFavoriteExercise(favorite)

    override suspend fun removeFavoriteExercise(exerciseId: Int) = dao.removeFavoriteExercise(exerciseId)

    override fun getProgressPhotos(): Flow<List<ProgressPhotoEntity>> = dao.getProgressPhotos()

    override suspend fun saveProgressPhoto(photo: ProgressPhotoEntity) = dao.insertProgressPhoto(photo)

    override fun getAllJournals(): Flow<List<JournalEntity>> = dao.getAllJournals()

    override suspend fun saveJournalEntry(journal: JournalEntity) = dao.insertJournal(journal)

    override fun getAppSettings(): Flow<SettingsEntity?> = dao.getAppSettings()

    override suspend fun saveAppSettings(settings: SettingsEntity) = dao.insertAppSettings(settings)
}
