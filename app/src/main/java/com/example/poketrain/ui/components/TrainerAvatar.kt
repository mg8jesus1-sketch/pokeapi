package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// "Ash Ketchum" -> "AK"
fun iniciales(nombre: String): String {
    val palabras = nombre.trim().split(" ").filter { it.isNotEmpty() }
    return palabras.take(2).joinToString("") { it.first().uppercase() }
}

// Círculo azul con las iniciales del entrenador
@Composable
fun TrainerAvatar(name: String, size: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales(name),
            color = Color.White,
            style = if (size > 60.dp) MaterialTheme.typography.headlineSmall
            else MaterialTheme.typography.titleMedium
        )
    }
}