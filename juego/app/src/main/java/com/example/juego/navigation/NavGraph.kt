package com.example.juego.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.juego.presentation.screen.GameOverScreen
import com.example.juego.presentation.screen.GameScreen
import com.example.juego.presentation.screen.MainMenuScreen
import com.example.juego.presentation.screen.RecordsScreen
import com.example.juego.presentation.screen.SettingsScreen
import com.example.juego.presentation.viewmodel.GameViewModel

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    // Esta es la ÚNICA instancia del ViewModel que usaremos.
    // Está ligada al ciclo de vida del grafo de navegación.
    val gameViewModel: GameViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = Screen.MainMenu.route) {
        composable(Screen.MainMenu.route) {
            // La pasamos a MainMenuScreen
            MainMenuScreen(navController = navController, gameViewModel = gameViewModel)
        }
        composable(Screen.Game.route) {
            GameScreen(navController = navController, gameViewModel = gameViewModel)
        }
        composable(Screen.GameOver.route) {
            GameOverScreen(navController = navController, gameViewModel = gameViewModel)
        }
        composable(Screen.Records.route) {
            RecordsScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}
