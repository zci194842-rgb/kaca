package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "selfie_photos")
data class SelfiePhoto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val filterName: String,
    val beautyLevelSmooth: Int,
    val beautyLevelEnlarge: Int,
    val beautyLevelThin: Int,
    val sharePlatform: String? = null
)
