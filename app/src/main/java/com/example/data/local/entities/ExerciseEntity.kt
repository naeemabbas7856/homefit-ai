package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing individual bodyweight exercises in the local library.
 */
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // e.g., "Push", "Pull", "Legs", "Core", "Cardio", "Mobility"
    val targetMuscles: List<String>, // e.g. ["Chest", "Triceps"] -> converted to CSV/JSON in Room
    val difficulty: String, // Beginner, Intermediate, Advanced
    val defaultReps: Int,
    val defaultSets: Int,
    val defaultHoldTimeSeconds: Int = 0, // For static exercises like Plank
    val restTimeSeconds: Int = 60,
    val estimatedCalories: Double = 4.5, // Calories burned per minute
    val instructions: List<String> = emptyList(), // Step-by-step guide
    val commonMistakes: List<String> = emptyList(), // List of mistakes to watch out for
    val beginnerVersion: String = "", // Progression for beginners
    val advancedVersion: String = "", // Progression for advanced users
    val injurySafeAlternative: String = "", // Safer exercise alternative
    val gifPlaceholderUrl: String? = null, // Mock placeholder path/URI for demonstration
    val localIconName: String? = null // For displaying custom stylized icons
)

