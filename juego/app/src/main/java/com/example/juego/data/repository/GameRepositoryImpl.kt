package com.example.juego.data.repository

import com.example.juego.data.database.Score
import com.example.juego.data.database.ScoreDao
import com.example.juego.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow

class GameRepositoryImpl(private val scoreDao: ScoreDao) : GameRepository {

    override suspend fun insertScore(score: Score) {
        scoreDao.insertScore(score)
    }

    override fun getAllScores(): Flow<List<Score>> {
        return scoreDao.getAllScores()
    }

    override fun getHighestScore(): Flow<Score?> {
        return scoreDao.getHighestScore()
    }
}
