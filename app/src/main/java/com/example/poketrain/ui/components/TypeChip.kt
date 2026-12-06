package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Color de cada tipo. Si no se reconoce, gris
fun colorDelTipo(tipo: String): Color {
    return when (tipo.lowercase()) {
        "fire" -> Color(0xFFF08030)
        "water" -> Color(0xFF6890F0)
        "grass" -> Color(0xFF78C850)
        "electric" -> Color(0xFFF8D030)
        "poison" -> Color(0xFFA040A0)
        "normal" -> Color(0xFFA8A878)
        "psychic" -> Color(0xFFF85888)
        "ice" -> Color(0xFF98D8D8)
        "fighting" -> Color(0xFFC03028)
        "ground" -> Color(0xFFE0C068)
        "flying" -> Color(0xFFA890F0)
        "bug" -> Color(0xFFA8B820)
        "rock" -> Color(0xFFB8A038)
        "ghost" -> Color(0xFF705898)
        "dragon" -> Color(0xFF7038F8)
        "dark" -> Color(0xFF705848)
        "steel" -> Color(0xFFB8B8D0)
        "fairy" -> Color(0xFFEE99AC)
        else -> Color(0xFF9E9E9E)
    }
}

// Nombre en español. Si no se reconoce, se muestra tal cual
@Composable
fun etiquetaDelTipo(tipo: String): String {
    return when (tipo.lowercase()) {
        "fire" -> stringResource(R.string.type_fire)
        "water" -> stringResource(R.string.type_water)
        "grass" -> stringResource(R.string.type_grass)
        "electric" -> stringResource(R.string.type_electric)
        "poison" -> stringResource(R.string.type_poison)
        "normal" -> stringResource(R.string.type_normal)
        "psychic" -> stringResource(R.string.type_psychic)
        "ice" -> stringResource(R.string.type_ice)
        "fighting" -> stringResource(R.string.type_fighting)
        "ground" -> stringResource(R.string.type_ground)
        "flying" -> stringResource(R.string.type_flying)
        "bug" -> stringResource(R.string.type_bug)
        "rock" -> stringResource(R.string.type_rock)
        "ghost" -> stringResource(R.string.type_ghost)
        "dragon" -> stringResource(R.string.type_dragon)
        "dark" -> stringResource(R.string.type_dark)
        "steel" -> stringResource(R.string.type_steel)
        "fairy" -> stringResource(R.string.type_fairy)
        else -> tipo
    }
}

// Texto oscuro en los tipos de color claro
private fun colorDelTexto(tipo: String): Color {
    return when (tipo.lowercase()) {
        "electric", "ice", "ground", "steel", "fairy" -> Color.Black
        else -> Color.White
    }
}

@Composable
fun TypeChip(tipo: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = colorDelTipo(tipo)
    ) {
        Text(
            text = etiquetaDelTipo(tipo),
            style = MaterialTheme.typography.labelMedium,
            color = colorDelTexto(tipo),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}