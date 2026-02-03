package com.example.juego.presentation.screen

import android.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.juego.navigation.Screen
import com.example.juego.presentation.GameState
import com.example.juego.presentation.viewmodel.GameViewModel

@Composable
fun GameScreen(
    navController: NavController,
    gameViewModel: GameViewModel
) {
    val gameState by gameViewModel.gameState.collectAsState()
    val screenState by gameViewModel.gameScreenState.collectAsState()

    LaunchedEffect(gameState) {
        if (gameState == GameState.GAME_OVER) {
            navController.navigate(Screen.GameOver.route) {
                popUpTo(Screen.Game.route) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (gameState) {
            GameState.READY -> {
                ReadyScreen(onStart = { gameViewModel.onGameStart() })
            }
            GameState.PLAYING, GameState.PAUSED -> {
                PlayingScreen(
                    state = screenState,
                    onPlayerMove = { offset -> gameViewModel.onPlayerMove(offset) },
                    onPause = { gameViewModel.pauseGame() }
                )
                if (gameState == GameState.PAUSED) {
                    PausedMenu(
                        onResume = { gameViewModel.resumeGame() },
                        onExit = { navController.popBackStack() }
                    )
                }
            }
            else -> { /* Otros estados se gestionan fuera */ }
        }
    }
}

@Composable
private fun ReadyScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { onStart() } },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Esquiva los meteoritos y recoge las estrellas", fontSize = 24.sp, textAlign = TextAlign.Center, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp))
        Text("Toca para empezar", fontSize = 32.sp, textAlign = TextAlign.Center, color = Color.White, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun PlayingScreen(state: GameScreenState, onPlayerMove: (Offset) -> Unit, onPause: () -> Unit) {
    val player = state.player ?: return

    val playerBitmap = ImageBitmap.imageResource(id = com.example.juego.R.drawable.player_ship)
    val enemyBitmap = ImageBitmap.imageResource(id = com.example.juego.R.drawable.meteor)
    val collectibleBitmap = ImageBitmap.imageResource(id = com.example.juego.R.drawable.star)
    val powerUpBitmap = ImageBitmap.imageResource(id = com.example.juego.R.drawable.powerup_shield)

    Canvas(modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            detectDragGestures { change, _ ->
                onPlayerMove(change.position)
            }
        }) {
        if (!player.invincible || (player.invincibilityTimer % 10 < 5)) {
            val topLeft = player.position - Offset(player.size / 2, player.size / 2)
            drawImage(
                image = playerBitmap,
                dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
                dstSize = IntSize(player.size.toInt(), player.size.toInt())
            )
        }
        state.enemies.forEach {
            val topLeft = it.position - Offset(it.size / 2, it.size / 2)
            drawImage(
                image = enemyBitmap,
                dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
                dstSize = IntSize(it.size.toInt(), it.size.toInt())
            )
        }
        state.collectibles.forEach {
            val topLeft = it.position - Offset(it.size / 2, it.size / 2)
            drawImage(
                image = collectibleBitmap,
                dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
                dstSize = IntSize(it.size.toInt(), it.size.toInt())
            )
        }
        state.powerUps.forEach {
            val topLeft = it.position - Offset(it.size / 2, it.size / 2)
            drawImage(
                image = powerUpBitmap,
                dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
                dstSize = IntSize(it.size.toInt(), it.size.toInt())
            )
        }
    }

    // HUD
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Score: ${state.score}", fontSize = 24.sp, color = Color.White)
        Text(text = "Lives: ${state.lives}", fontSize = 24.sp, color = Color.White)
        IconButton(onClick = onPause) {
            Icon(painter = painterResource(id = R.drawable.ic_media_pause), contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun PausedMenu(onResume: () -> Unit, onExit: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("PAUSED", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onResume) {
                Text("Resume", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onExit) {
                Text("Exit to Menu", fontSize = 24.sp)
            }
        }
    }
}
