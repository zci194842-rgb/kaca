package com.example.data

import kotlinx.coroutines.flow.Flow

class SelfieRepository(private val selfiePhotoDao: SelfiePhotoDao) {
    val allPhotos: Flow<List<SelfiePhoto>> = selfiePhotoDao.getAllPhotos()

    suspend fun insert(photo: SelfiePhoto) {
        selfiePhotoDao.insertPhoto(photo)
    }

    suspend fun deleteById(id: Int) {
        selfiePhotoDao.deletePhotoById(id)
    }
}
