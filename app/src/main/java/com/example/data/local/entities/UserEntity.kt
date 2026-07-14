package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing the single local user profile.
 */
@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: Int = 1, // Single user constraints
    val name: String,
    val gender: String,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val primaryGoal: String,
    val workoutDurationMinutes: Int,
    val level: Int = 1,
    val xp: Int = 0,
    val currentStreak: Int = 0,
    val highestStreak: Int = 0,
    val lastActiveDate: String? = null // Format: yyyy-MM-dd
)
