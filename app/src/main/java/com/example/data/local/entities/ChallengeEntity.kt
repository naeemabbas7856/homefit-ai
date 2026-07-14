package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local challenges to earn bonus XP.
 */
@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val targetType: String, // e.g. "Water", "Workouts", "Streak"
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val isCompleted: Boolean = false,
    val xpReward: Int
)
