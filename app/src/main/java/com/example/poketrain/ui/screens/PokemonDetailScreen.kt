package com.example.poketrain.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.R
import com.example.poketrain.data.remote.dto.PokemonDto
import com.example.poketrain.ui.components.ConfirmDialog
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.PokemonSprite
import com.example.poketrain.ui.components.TypeChip
import com.example.poketrain.ui.components.colorDelTipo
import com.example.poketrain.ui.components.fechaCompleta
import com.example.poketrain.uistate.UiEvent
import com.example.poketrain.uistate.UiState
import com.example.poketrain.viewmodel.PokemonDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    val released by viewModel.released.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }

    // Si ya se liberó, regresa
    LaunchedEffect(released) {
        if (released) onBack()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    // Editar y liberar solo si el Pokémon es mío
                    if (isOwner) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        }
                        IconButton(onClick = { showDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
                            stringResource(R.string.pokemon_not_found),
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

                is UiState.Success -> PokemonDetailContent(
                    s.data,
                    onTrainerClick
                )
            }
        }
    }

    val pokemon = (state as? UiState.Success)?.data

    if (showDialog && pokemon != null) {
        ConfirmDialog(
            title = stringResource(R.string.release_title, pokemon.nombre),
            message = stringResource(R.string.release_message),
            confirmText = stringResource(R.string.action_release),
            onConfirm = {
                showDialog = false
                viewModel.release()
            },
            onDismiss = { showDialog = false }
        )
    }
}

// Solo dibuja
@Composable
fun PokemonDetailContent(
    pokemon: PokemonDto,
    onTrainerClick: (Int) -> Unit
) {
    val tipos = pokemon.listaTipos()
    val colorPrincipal = colorDelTipo(tipos.firstOrNull() ?: "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado con el color del primer tipo
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    colorPrincipal.copy(alpha = 0.2f),
                    RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(184.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                PokemonSprite(
                    spriteUrl = pokemon.sprite_url,
                    size = 168.dp
                )
            }

            Text(
                text = pokemon.nombre,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )

            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tipos.forEach { tipo ->
                    TypeChip(tipo)
                }
            }
        }

        // Tarjeta de nivel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.form_level),
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    stringResource(R.string.level_of_max, pokemon.nivel),
                    style = MaterialTheme.typography.titleLarge
                )

                LinearProgressIndicator(
                    progress = { pokemon.nivel / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Datos del entrenador y fecha
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            ListItem(
                overlineContent = {
                    Text(stringResource(R.string.detail_trainer))
                },
                headlineContent = {
                    Text(
                        pokemon.trainer?.name
                            ?: stringResource(
                                R.string.trainer_number,
                                pokemon.user_id
                            )
                    )
                },
                trailingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null
                    )
                },
                modifier = Modifier.clickable {
                    onTrainerClick(pokemon.user_id)
                }
            )

            HorizontalDivider()

            ListItem(
                overlineContent = {
                    Text(stringResource(R.string.label_region))
                },
                headlineContent = {
                    Text(pokemon.trainer?.region ?: "-")
                }
            )

            HorizontalDivider()

            ListItem(
                overlineContent = {
                    Text(stringResource(R.string.detail_captured))
                },
                headlineContent = {
                    Text(fechaCompleta(pokemon.created_at))
                }
            )
        }
    }
}