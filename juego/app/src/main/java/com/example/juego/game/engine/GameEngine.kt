package com.example.juego.game.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameEngine {
    private var gameJob: Job? = null
    private val frameRate = 60

    fun startGame(update: () -> Unit) {
        // CANCELA cualquier bucle anterior antes de empezar uno nuevo.
        // Esto garantiza que nunca haya dos bucles ejecutándose a la vez.
        gameJob?.cancel()
        
        gameJob = CoroutineScope(Dispatchers.Default).launch {
            while(isActive) {
                update()
                delay(1000L / frameRate)
            }
        }
    }

    fun stopGame() {
        gameJob?.cancel()
    }
}
