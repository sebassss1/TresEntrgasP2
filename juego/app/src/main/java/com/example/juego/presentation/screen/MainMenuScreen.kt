package com.example.juego.presentation.screen

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.juego.navigation.Screen
import com.example.juego.presentation.component.effects.ParallaxBackground
import com.example.juego.presentation.viewmodel.GameViewModel

@Composable
fun MainMenuScreen(
    navController: NavController,
    // Ya no crea su propio ViewModel, sino que lo recibe como parámetro.
    gameViewModel: GameViewModel 
) {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        ParallaxBackground()

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cosmic Dodger",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(64.dp))
            Button(onClick = {
                // Ahora esta llamada se hace en la instancia correcta y compartida.
                gameViewModel.startGame()
                navController.navigate(Screen.Game.route)
            }) {
                Text("Iniciar")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate(Screen.Records.route) }) {
                Text("Records")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate(Screen.Settings.route) }) {
                Text("Configuración")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { (context as? Activity)?.finish() }) {
                Text("Salir")
            }
        }
    }
}
