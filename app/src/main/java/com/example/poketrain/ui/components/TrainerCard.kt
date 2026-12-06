package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrain.data.remote.dto.TrainerDto

// Tarjeta de un entrenador para la lista
@Composable
fun TrainerCard(trainer: TrainerDto, isMe: Boolean, onClick: () -> Unit) {
    val pokemon = trainer.pokemon ?: emptyList()
    val total = trainer.pokemon_count ?: pokemon.size

    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrainerAvatar(name = trainer.name)

            Column(
                modifier = Modifier.padding(start = 12.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = trainer.name, style = MaterialTheme.typography.titleMedium)

                    // Etiqueta "Tú" si es el entrenador de la sesión
                    if (isMe) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.trainer_you),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.trainer_region_count, trainer.region, total),
                    style = MaterialTheme.typography.bodyMedium
                )

                if (pokemon.isEmpty()) {
                    Text(stringResource(R.string.trainer_no_pokemon),
                        style = MaterialTheme.typography.bodySmall)
                } else {
                    // Hasta 4 mini imágenes y "+N" si hay más
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        pokemon.take(4).forEach { PokemonSprite(spriteUrl = it.sprite_url, size = 32.dp) }
                        if (pokemon.size > 4) {
                            Text("+" + (pokemon.size - 4), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}