package com.example.cattraningapp.data.database

import androidx.room.*
import com.example.cattraningapp.data.model.TrickProgress
import com.example.cattraningapp.data.model.TrickStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TrickProgressDao {
    @Query("SELECT * FROM trick_progress WHERE catId = :catId")
    fun getProgressForCat(catId: Long): Flow<List<TrickProgress>>

    @Query("SELECT * FROM trick_progress WHERE catId = :catId AND trickId = :trickId")
    suspend fun getProgress(catId: Long, trickId: String): TrickProgress?

    @Query("SELECT * FROM trick_progress WHERE catId = :catId AND trickId = :trickId")
    fun getProgressFlow(catId: Long, trickId: String): Flow<TrickProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: TrickProgress): Long

    @Update
    suspend fun updateProgress(progress: TrickProgress)

    @Query("UPDATE trick_progress SET status = :status, lastPracticed = :timestamp WHERE catId = :catId AND trickId = :trickId")
    suspend fun updateStatus(catId: Long, trickId: String, status: TrickStatus, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE trick_progress SET sessionsCount = sessionsCount + 1, lastPracticed = :timestamp WHERE catId = :catId AND trickId = :trickId")
    suspend fun incrementSessionCount(catId: Long, trickId: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM trick_progress WHERE catId = :catId AND status = :status")
    fun countByStatus(catId: Long, status: TrickStatus): Flow<Int>

    @Query("SELECT COUNT(*) FROM trick_progress WHERE catId = :catId AND status = 'LEARNED'")
    fun countLearnedTricks(catId: Long): Flow<Int>
}
