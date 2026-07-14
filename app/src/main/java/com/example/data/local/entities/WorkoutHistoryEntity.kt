package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing details of specific sets completed for an exercise inside a workout session.
 */
@Entity(tableName = "workout_history")
data class WorkoutHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int, // Foreign key referencing workout_sessions(id)
    val exerciseId: Int, // Foreign key referencing exercises(id)
    val exerciseName: String,
    val setIndex: Int, // 1, 2, 3...
    val completedReps: Int,
    val completedHoldTimeSeconds: Int = 0
)
