package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing a completed workout session log.
 */
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutId: Int,
    val workoutName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val xpEarned: Int,
    val difficultyRating: Int, // 1 (Very Easy) to 5 (Extremely Hard)
    val notes: String? = null
)
