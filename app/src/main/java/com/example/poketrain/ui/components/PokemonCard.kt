package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.poketrain.data.remote.dto.PokemonDto

// Tarjeta de un Pokémon para la lista
@Composable
fun PokemonCard(pokemon: PokemonDto, onClick: () -> Unit) {
    val tipos = pokemon.listaTipos()
    val colorPrincipal = colorDelTipo(tipos.firstOrNull() ?: "")

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen sobre fondo con el color del primer tipo al 20 %
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colorPrincipal.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                PokemonSprite(spriteUrl = pokemon.sprite_url, size = 72.dp)
            }

            Column(
                modifier = Modifier.padding(start = 12.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = pokemon.nombre, style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tipos.forEach { tipo -> TypeChip(tipo) }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LevelBadge(pokemon.nivel)
                    LinearProgressIndicator(
                        progress = { pokemon.nivel / 100f },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}