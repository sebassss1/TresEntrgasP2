package com.example.juego.presentation.screen

import com.example.juego.game.objects.Collectible
import com.example.juego.game.objects.Enemy
import com.example.juego.game.objects.Player
import com.example.juego.game.objects.PowerUp

/**
 * Contiene una "foto" inmutable del estado de la pantalla del juego para un único fotograma.
 */
data class GameScreenState(
    val player: Player? = null,
    val enemies: List<Enemy> = emptyList(),
    val collectibles: List<Collectible> = emptyList(),
    val powerUps: List<PowerUp> = emptyList(),
    val score: Int = 0,
    val lives: Int = 3
)
