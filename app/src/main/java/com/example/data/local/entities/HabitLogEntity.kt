package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local daily completion records of habits.
 */
@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int, // References habits(id)
    val date: String, // Format: yyyy-MM-dd
    val isCompleted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
