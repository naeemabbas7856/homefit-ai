package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing a physical weight check-in log.
 */
@Entity(tableName = "weight_history")
data class WeightHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String? = null
)
