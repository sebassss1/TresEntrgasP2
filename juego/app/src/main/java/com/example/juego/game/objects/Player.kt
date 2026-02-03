package com.example.juego.game.objects

import androidx.compose.ui.geometry.Offset

data class Player(
    var position: Offset,
    val size: Float,
    var lives: Int = 3,
    var shieldActive: Boolean = false,
    var invincible: Boolean = false,
    var invincibilityTimer: Int = 0
)
