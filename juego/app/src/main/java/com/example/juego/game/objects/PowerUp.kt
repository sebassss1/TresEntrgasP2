package com.example.juego.game.objects

import androidx.compose.ui.geometry.Offset

enum class PowerUpType {
    SHIELD
}

data class PowerUp(
    var position: Offset,
    val type: PowerUpType,
    val size: Float = 30f
)
