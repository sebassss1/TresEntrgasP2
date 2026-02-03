package com.example.juego.presentation

sealed class GameState {
    object IDLE : GameState()
    object READY : GameState()
    object PLAYING : GameState()
    object PAUSED : GameState()
    object GAME_OVER : GameState()
}
