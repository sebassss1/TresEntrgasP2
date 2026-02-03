package com.example.juego.game.objects

import androidx.compose.ui.geometry.Offset

data class Enemy(
    var position: Offset,
    val size: Float,
    val velocity: Offset
)
