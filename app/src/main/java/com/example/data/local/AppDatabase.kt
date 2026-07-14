package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.converters.Converters
import com.example.data.local.daos.HomeFitDao
import com.example.data.local.entities.*

/**
 * Combined high-fidelity Room Database holder for all offline metrics, templates, and history logs.
 */
@Database(
    entities = [
        UserEntity::class,
        WorkoutEntity::class,
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutHistoryEntity::class,
        WeightHistoryEntity::class,
        BodyMeasurementEntity::class,
        WaterIntakeEntity::class,
        SleepLogEntity::class,
        PakistaniFoodEntity::class,
        MealEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        ChallengeEntity::class,
        AchievementEntity::class,
        FavoriteExerciseEntity::class,
        ProgressPhotoEntity::class,
        JournalEntity::class,
        SettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun homeFitDao(): HomeFitDao
}
