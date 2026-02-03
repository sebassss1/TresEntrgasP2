package com.example.juego.domain.repository

import com.example.juego.data.database.Score
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    suspend fun insertScore(score: Score)

    fun getAllScores(): Flow<List<Score>>

    fun getHighestScore(): Flow<Score?>
}
