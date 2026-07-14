package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing a single water log record.
 */
@Entity(tableName = "water_intake")
data class WaterIntakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // Format: yyyy-MM-dd
    val glassesCount: Int, // Number of glasses consumed (e.g. 1 glass = 250ml)
    val timestamp: Long = System.currentTimeMillis()
)
