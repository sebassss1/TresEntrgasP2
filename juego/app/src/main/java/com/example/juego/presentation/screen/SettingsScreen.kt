package com.example.juego.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.juego.navigation.Screen

@Composable
fun SettingsScreen(navController: NavController) {
    // TODO: Estos estados deberían venir de un SettingsViewModel
    var musicEnabled by remember { mutableStateOf(true) }
    var sfxEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Configuración",
            fontSize = 32.sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Opción de Música
        SettingRowSwitch(text = "Música", isChecked = musicEnabled, onCheckedChange = { musicEnabled = it })
        Spacer(modifier = Modifier.height(16.dp))

        // Opción de Efectos de Sonido
        SettingRowSwitch(text = "Efectos de Sonido (SFX)", isChecked = sfxEnabled, onCheckedChange = { sfxEnabled = it })
        Spacer(modifier = Modifier.height(32.dp))

        // TODO: Añadir botones para otras configuraciones como "Resetear Récords" o "Cambiar Controles"

        Spacer(modifier = Modifier.weight(1f)) // Empuja el botón hacia abajo

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}

@Composable
private fun SettingRowSwitch(text: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = text, fontSize = 20.sp, color = Color.White)
        Switch(checked = isChecked, onCheckedChange = onCheckedChange)
    }
}
