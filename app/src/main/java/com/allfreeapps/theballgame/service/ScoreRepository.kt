package com.allfreeapps.theballgame.service

import com.allfreeapps.theballgame.di.IoDispatcher
import com.allfreeapps.theballgame.model.entities.Score
import com.allfreeapps.theballgame.service.dao.ScoreDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScoreRepository @Inject constructor(
    private val scoreDao: ScoreDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    fun getAllScoresFlow(): Flow<List<Score>> = scoreDao.getAll()

    suspend fun insertScore(score: Score) = withContext(ioDispatcher) {
        scoreDao.insert(score)
    }

    suspend fun deleteScore(id: Int) = withContext(ioDispatcher) {
        scoreDao.delete(id)
    }

    suspend fun deleteAllScores() = withContext(ioDispatcher) {
        scoreDao.deleteAll()
    }
}
