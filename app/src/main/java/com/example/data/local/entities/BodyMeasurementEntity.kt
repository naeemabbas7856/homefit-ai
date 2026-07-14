package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local physical body dimensions over time.
 */
@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val hipsCm: Double? = null,
    val bicepsRightCm: Double? = null,
    val bicepsLeftCm: Double? = null,
    val thighRightCm: Double? = null,
    val thighLeftCm: Double? = null
)
