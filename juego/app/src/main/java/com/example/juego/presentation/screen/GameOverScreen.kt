package com.example.juego.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.juego.navigation.Screen
import com.example.juego.presentation.viewmodel.GameViewModel
import com.example.juego.presentation.viewmodel.ScoreViewModel
import com.example.juego.ui.theme.DeepSpace
import com.example.juego.ui.theme.NebulaPink

@Composable
fun GameOverScreen(
    navController: NavController, 
    gameViewModel: GameViewModel,
    scoreViewModel: ScoreViewModel = hiltViewModel()
) {
    val screenState by gameViewModel.gameScreenState.collectAsState()
    val highestScore by scoreViewModel.getHighestScore().collectAsState(initial = 0)
    val score = screenState.score
    val isNewHighScore = score > highestScore

    Box(
        modifier = Modifier.fillMaxSize().background(DeepSpace),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Game Over", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(48.dp))

            Card(
                modifier = Modifier.border(2.dp, NebulaPink, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Your Score", fontSize = 24.sp, color = Color.LightGray)
                    Text(
                        text = "$score",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (isNewHighScore && score > 0) {
                        Text(
                            text = "New High Score!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Yellow,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Text(
                            text = "Highest: $highestScore",
                            fontSize = 20.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(onClick = { navController.navigate(Screen.MainMenu.route) { popUpTo(Screen.MainMenu.route) { inclusive = true } } }) {
                Text("Main Menu", fontSize = 20.sp)
            }
        }
    }
}
