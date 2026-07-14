package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local user-specific app settings and configuration flags.
 */
@Entity(tableName = "app_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1, // Single settings constraints
    val isSoundEnabled: Boolean = true,
    val isHapticFeedbackEnabled: Boolean = true,
    val preferredTheme: String = "AMOLED", // AMOLED, Standard Dark
    val waterRemainderEnabled: Boolean = false,
    val lastBackupTimestamp: Long = 0L
)
