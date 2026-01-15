package com.example.cattraningapp.data.repository

import com.example.cattraningapp.data.database.TrainingSessionDao
import com.example.cattraningapp.data.database.TrickProgressDao
import com.example.cattraningapp.data.model.TrainingSession
import com.example.cattraningapp.data.model.TrickProgress
import com.example.cattraningapp.data.model.TrickStatus
import kotlinx.coroutines.flow.Flow

class TrainingRepository(
    private val trickProgressDao: TrickProgressDao,
    private val trainingSessionDao: TrainingSessionDao
) {
    fun getProgressForCat(catId: Long): Flow<List<TrickProgress>> =
        trickProgressDao.getProgressForCat(catId)

    suspend fun getProgress(catId: Long, trickId: String): TrickProgress? =
        trickProgressDao.getProgress(catId, trickId)

    fun getProgressFlow(catId: Long, trickId: String): Flow<TrickProgress?> =
        trickProgressDao.getProgressFlow(catId, trickId)

    suspend fun initializeProgress(catId: Long, trickId: String) {
        val existing = trickProgressDao.getProgress(catId, trickId)
        if (existing == null) {
            trickProgressDao.insertProgress(
                TrickProgress(catId = catId, trickId = trickId)
            )
        }
    }

    suspend fun updateStatus(catId: Long, trickId: String, status: TrickStatus) {
        initializeProgress(catId, trickId)
        trickProgressDao.updateStatus(catId, trickId, status)
    }

    suspend fun recordSession(session: TrainingSession) {
        trainingSessionDao.insertSession(session)
        initializeProgress(session.catId, session.trickId)
        trickProgressDao.incrementSessionCount(session.catId, session.trickId)

        val progress = trickProgressDao.getProgress(session.catId, session.trickId)
        if (progress?.status == TrickStatus.NOT_STARTED) {
            trickProgressDao.updateStatus(session.catId, session.trickId, TrickStatus.IN_PROGRESS)
        }
    }

    fun getSessionsForCat(catId: Long): Flow<List<TrainingSession>> =
        trainingSessionDao.getSessionsForCat(catId)

    fun getRecentSessions(limit: Int = 10): Flow<List<TrainingSession>> =
        trainingSessionDao.getRecentSessions(limit)

    fun countLearnedTricks(catId: Long): Flow<Int> =
        trickProgressDao.countLearnedTricks(catId)

    fun getTotalTrainingTime(catId: Long): Flow<Int?> =
        trainingSessionDao.getTotalTrainingTime(catId)

    fun getSessionCount(catId: Long): Flow<Int> =
        trainingSessionDao.getSessionCount(catId)
}
