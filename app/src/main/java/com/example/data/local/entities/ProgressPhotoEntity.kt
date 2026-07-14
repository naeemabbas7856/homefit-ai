package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity representing local progress photos.
 */
@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val localFilePath: String, // Path on device storage
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
)
