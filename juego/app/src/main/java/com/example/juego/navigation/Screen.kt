package com.example.juego.navigation

sealed class Screen(val route: String) {
    object MainMenu : Screen("main_menu")
    object Game : Screen("game")
    object GameOver : Screen("game_over")
    object Records : Screen("records")
    object Settings : Screen("settings")
}
