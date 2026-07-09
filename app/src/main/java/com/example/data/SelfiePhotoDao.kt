package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SelfiePhotoDao {
    @Query("SELECT * FROM selfie_photos ORDER BY timestamp DESC")
    fun getAllPhotos(): Flow<List<SelfiePhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: SelfiePhoto)

    @Query("DELETE FROM selfie_photos WHERE id = :id")
    suspend fun deletePhotoById(id: Int)
}
