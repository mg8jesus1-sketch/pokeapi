package com.example.poketrain.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.R
import com.example.poketrain.data.remote.dto.TrainerDto
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.PokemonMiniCard
import com.example.poketrain.ui.components.TrainerAvatar
import com.example.poketrain.ui.components.mesYAnio
import com.example.poketrain.uistate.UiState
import com.example.poketrain.viewmodel.TrainerDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(id))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val myId by viewModel.myTrainerId.collectAsStateWithLifecycle()

    val titulo = (state as? UiState.Success)?.data?.name
        ?: stringResource(R.string.detail_trainer)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val s = state) {
                UiState.Loading -> LoadingView()

                is UiState.Error -> {
                    if (s.code == 404) {
                        ErrorView(
                            stringResource(R.string.trainer_not_found),
                            onButtonClick = onBack,
                            buttonText = stringResource(R.string.action_back)
                        )
                    } else {
                        ErrorView(
                            s.message,
                            onButtonClick = viewModel::load
                        )
                    }
                }

                is UiState.Success -> TrainerDetailContent(
                    trainer = s.data,
                    isMe = s.data.id == myId,
                    onPokemonClick = onPokemonClick,
                    onEditProfile = onEditProfile
                )
            }
        }
    }
}

// Solo dibuja
@Composable
fun TrainerDetailContent(
    trainer: TrainerDto,
    isMe: Boolean,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit
) {
    val pokemon = trainer.pokemon ?: emptyList()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Encabezado: ocupa toda la fila
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrainerAvatar(name = trainer.name, size = 88.dp)

                Text(
                    trainer.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                AssistChip(
                    onClick = {},
                    label = { Text(trainer.region) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null
                        )
                    }
                )
            }
        }

        // Estadísticas
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            (trainer.pokemon_count ?: pokemon.size).toString(),
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            stringResource(R.string.stat_pokemon),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            mesYAnio(trainer.created_at),
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            stringResource(R.string.stat_since),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Botón solo si es mi propio perfil
        if (isMe) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                FilledTonalButton(
                    onClick = onEditProfile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_edit_profile))
                }
            }
        }

        if (pokemon.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.trainer_no_pokemon),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        items(pokemon, key = { it.id }) { p ->
            PokemonMiniCard(
                pokemon = p,
                onClick = { onPokemonClick(p.id) }
            )
        }
    }
}