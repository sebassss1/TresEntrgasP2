package com.example.juego.di

import android.content.Context
import androidx.room.Room
import com.example.juego.data.database.AppDatabase
import com.example.juego.data.database.ScoreDao
import com.example.juego.data.repository.GameRepositoryImpl
import com.example.juego.domain.repository.GameRepository
import com.example.juego.game.utils.SfxPlayer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "juego-db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideScoreDao(appDatabase: AppDatabase): ScoreDao {
        return appDatabase.scoreDao()
    }

    @Provides
    @Singleton
    fun provideGameRepository(scoreDao: ScoreDao): GameRepository {
        return GameRepositoryImpl(scoreDao)
    }

    @Provides
    @Singleton
    fun provideSfxPlayer(@ApplicationContext context: Context): SfxPlayer {
        return SfxPlayer(context)
    }
}
