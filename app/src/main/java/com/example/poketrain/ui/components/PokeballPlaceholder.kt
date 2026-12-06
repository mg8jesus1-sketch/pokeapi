package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Dibujo simple de una Pokébola gris
@Composable
fun PokeballPlaceholder(size: Dp = 72.dp) {
    Box(modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val color = Color.Gray
            val radio = this.size.minDimension / 2f * 0.8f
            val centro = Offset(this.size.width / 2f, this.size.height / 2f)

            // Círculo exterior
            drawCircle(color = color, radius = radio, center = centro, style = Stroke(width = 6f))
            // Línea del medio
            drawLine(
                color = color,
                start = Offset(centro.x - radio, centro.y),
                end = Offset(centro.x + radio, centro.y),
                strokeWidth = 6f
            )
            // Botón del centro
            drawCircle(color = color, radius = radio * 0.25f, center = centro, style = Stroke(width = 6f))
        }
    }
}