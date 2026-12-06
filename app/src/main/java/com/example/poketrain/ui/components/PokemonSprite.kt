package com.example.poketrain.ui.components

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

// Muestra la imagen; si es null o falla, muestra la Pokébola gris
@Composable
fun PokemonSprite(spriteUrl: String?, size: Dp = 72.dp) {
    if (spriteUrl == null) {
        PokeballPlaceholder(size)
    } else {
        SubcomposeAsyncImage(
            model = spriteUrl,
            contentDescription = null,
            modifier = Modifier.size(size),
            loading = { PokeballPlaceholder(size) },
            error = { PokeballPlaceholder(size) }
        )
    }
}