package com.example.cattraningapp.data.database

import androidx.room.*
import com.example.cattraningapp.data.model.Cat
import kotlinx.coroutines.flow.Flow

@Dao
interface CatDao {
    @Query("SELECT * FROM cats ORDER BY createdAt DESC")
    fun getAllCats(): Flow<List<Cat>>

    @Query("SELECT * FROM cats WHERE id = :catId")
    suspend fun getCatById(catId: Long): Cat?

    @Query("SELECT * FROM cats WHERE id = :catId")
    fun getCatByIdFlow(catId: Long): Flow<Cat?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCat(cat: Cat): Long

    @Update
    suspend fun updateCat(cat: Cat)

    @Delete
    suspend fun deleteCat(cat: Cat)

    @Query("DELETE FROM cats WHERE id = :catId")
    suspend fun deleteCatById(catId: Long)

    @Query("SELECT COUNT(*) FROM cats")
    fun getCatCount(): Flow<Int>
}
