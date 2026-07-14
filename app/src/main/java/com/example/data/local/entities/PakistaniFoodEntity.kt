package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local traditional Pakistani food items with calorie and macronutrient details.
 */
@Entity(tableName = "pakistani_food_database")
data class PakistaniFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val portionDescription: String, // e.g. "1 medium Roti (80g)", "1 cup boiled White Rice"
    val calories: Double,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double = 0.0,
    val sugarGrams: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val category: String = "Snacks",
    val healthyScore: Int = 70,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false // Allows the user to add custom local food definitions later
)
