package com.example.juego.presentation.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

fun DrawScope.drawPlayerShip(
    position: Offset,
    size: Float,
    shieldActive: Boolean
) {
    // Dibujar nave con gradiente
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Cyan, Color.Blue),
            center = position,
            radius = size
        ),
        center = position,
        radius = size
    )

    if (shieldActive) {
        drawCircle(
            color = Color.Green.copy(alpha = 0.3f),
            center = position,
            radius = size * 1.5f,
            style = Stroke(width = 3f)
        )
    }
}
