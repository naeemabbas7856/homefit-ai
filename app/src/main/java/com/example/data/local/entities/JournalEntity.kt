package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing personal local journals or energy log notes.
 */
@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // Format: yyyy-MM-dd
    val noteContent: String,
    val energyRating: Int, // 1 (Very Low) to 5 (Full Power)
    val moodRating: Int, // 1 (Stressed) to 5 (Extremely Joyful)
    val timestamp: Long = System.currentTimeMillis()
)
