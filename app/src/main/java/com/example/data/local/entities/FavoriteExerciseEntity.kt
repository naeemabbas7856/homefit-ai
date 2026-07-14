package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing favorited exercises for quick library access.
 */
@Entity(tableName = "favorite_exercises")
data class FavoriteExerciseEntity(
    @PrimaryKey val id: Int, // Represents the Exercise ID directly to avoid duplicate keys
    val timestamp: Long = System.currentTimeMillis()
)
