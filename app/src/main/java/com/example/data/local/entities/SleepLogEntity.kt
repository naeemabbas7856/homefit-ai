package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local sleep parameters.
 */
@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // Format: yyyy-MM-dd
    val durationHours: Double,
    val qualityRating: Int, // 1 (Poor) to 5 (Excellent)
    val timestamp: Long = System.currentTimeMillis()
)
