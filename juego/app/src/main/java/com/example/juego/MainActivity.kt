package com.example.juego

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.juego.game.utils.SoundPlayer
import com.example.juego.navigation.NavGraph
import com.example.juego.ui.theme.JuegoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var soundPlayer: SoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundPlayer = SoundPlayer(this)

        enableEdgeToEdge()
        setContent {
            JuegoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // TODO: Comprobar si la música está habilitada en la configuración
        soundPlayer.playMusic() // Corregido: usa playMusic() para iniciar o reanudar
    }

    override fun onPause() {
        super.onPause()
        soundPlayer.pauseMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.stopMusic()
    }
}
