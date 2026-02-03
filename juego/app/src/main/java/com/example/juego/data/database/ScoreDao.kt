package com.example.juego.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: Score)

    @Query("SELECT * FROM scores ORDER BY points DESC")
    fun getAllScores(): Flow<List<Score>>

    @Query("SELECT * FROM scores ORDER BY points DESC LIMIT 1")
    fun getHighestScore(): Flow<Score?>
}
