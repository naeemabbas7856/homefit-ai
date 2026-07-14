package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing pre-designed or custom workout templates.
 */
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val durationMinutes: Int,
    val exerciseIds: List<Int>, // Converters will store this as JSON/text
    val estimatedCaloriesBurned: Int,
    val isCustom: Boolean = false,
    val scheduledDay: String? = null, // e.g. "Monday", "Tuesday" etc.
    val scheduledTime: String? = null // e.g. "08:00 AM"
)
