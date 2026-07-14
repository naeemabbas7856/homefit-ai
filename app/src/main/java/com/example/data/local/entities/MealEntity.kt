package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local daily logged meals.
 */
@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // Format: yyyy-MM-dd
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val foodName: String,
    val servings: Double,
    val totalCalories: Double,
    val totalProteinGrams: Double,
    val totalCarbsGrams: Double,
    val totalFatGrams: Double,
    val totalFiberGrams: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
