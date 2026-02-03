package com.example.juego.game.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.juego.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SfxPlayer(private val context: Context) {

    private var soundPool: SoundPool? = null

    private var collectStarSoundId: Int = 0
    private var playerHitSoundId: Int = 0
    private var gameOverSoundId: Int = 0

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3) // Podemos reproducir hasta 3 sonidos a la vez
            .setAudioAttributes(audioAttributes)
            .build()

        // Cargar los sonidos en memoria
        collectStarSoundId = soundPool?.load(context, R.raw.collect_star, 1) ?: 0
        playerHitSoundId = soundPool?.load(context, R.raw.player_hit, 1) ?: 0
        gameOverSoundId = soundPool?.load(context, R.raw.game_over, 1) ?: 0
    }

    fun playCollectStar() {
        soundPool?.play(collectStarSoundId, 1f, 1f, 0, 0, 1f)
    }

    fun playPlayerHit() {
        soundPool?.play(playerHitSoundId, 1f, 1f, 0, 0, 1f)
    }

    fun playGameOver() {
        soundPool?.play(gameOverSoundId, 1f, 1f, 0, 0, 1f)
    }

    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
