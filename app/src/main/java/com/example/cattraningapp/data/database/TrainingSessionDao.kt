package com.example.cattraningapp.data.database

import androidx.room.*
import com.example.cattraningapp.data.model.TrainingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingSessionDao {
    @Query("SELECT * FROM training_sessions WHERE catId = :catId ORDER BY date DESC")
    fun getSessionsForCat(catId: Long): Flow<List<TrainingSession>>

    @Query("SELECT * FROM training_sessions WHERE catId = :catId AND trickId = :trickId ORDER BY date DESC")
    fun getSessionsForTrick(catId: Long, trickId: String): Flow<List<TrainingSession>>

    @Query("SELECT * FROM training_sessions ORDER BY date DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 10): Flow<List<TrainingSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TrainingSession): Long

    @Delete
    suspend fun deleteSession(session: TrainingSession)

    @Query("SELECT SUM(durationSeconds) FROM training_sessions WHERE catId = :catId")
    fun getTotalTrainingTime(catId: Long): Flow<Int?>

    @Query("SELECT COUNT(*) FROM training_sessions WHERE catId = :catId")
    fun getSessionCount(catId: Long): Flow<Int>
}
