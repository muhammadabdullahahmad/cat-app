package com.example.cattraningapp.data.repository

import com.example.cattraningapp.data.database.CatDao
import com.example.cattraningapp.data.model.Cat
import kotlinx.coroutines.flow.Flow

class CatRepository(private val catDao: CatDao) {
    val allCats: Flow<List<Cat>> = catDao.getAllCats()
    val catCount: Flow<Int> = catDao.getCatCount()

    suspend fun getCatById(catId: Long): Cat? = catDao.getCatById(catId)

    fun getCatByIdFlow(catId: Long): Flow<Cat?> = catDao.getCatByIdFlow(catId)

    suspend fun insertCat(cat: Cat): Long = catDao.insertCat(cat)

    suspend fun updateCat(cat: Cat) = catDao.updateCat(cat)

    suspend fun deleteCat(cat: Cat) = catDao.deleteCat(cat)

    suspend fun deleteCatById(catId: Long) = catDao.deleteCatById(catId)
}
