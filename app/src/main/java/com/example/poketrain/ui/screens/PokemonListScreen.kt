package com.example.poketrain.ui.screens

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.data.remote.dto.PokemonDto
import com.example.poketrain.ui.components.ConfirmDialog
import com.example.poketrain.ui.components.EmptyView
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.PokemonCard
import com.example.poketrain.uistate.UiEvent
import com.example.poketrain.uistate.UiState
import com.example.poketrain.viewmodel.PokemonListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pokemonToRelease by remember { mutableStateOf<PokemonDto?>(null) }

    // Muestra los mensajes de una sola vez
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
                title = { Text(stringResource(R.string.nav_team)) },
                actions = {
                    IconButton(onClick = viewModel::load) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.action_capture)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val s = state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(message = s.message, onButtonClick = viewModel::load)
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyView(
                            message = stringResource(R.string.list_empty),
                            buttonText = stringResource(R.string.list_empty_button),
                            onButtonClick = onAddClick
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.data, key = { it.id }) { pokemon ->
                                SwipeablePokemonCard(
                                    pokemon = pokemon,
                                    onClick = { onPokemonClick(pokemon.id) },
                                    onSwipe = { pokemonToRelease = pokemon }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmación antes de liberar
    val pokemon = pokemonToRelease
    if (pokemon != null) {
        ConfirmDialog(
            title = stringResource(R.string.release_title, pokemon.nombre),
            message = stringResource(R.string.release_message),
            confirmText = stringResource(R.string.action_release),
            onConfirm = {
                viewModel.release(pokemon)
                pokemonToRelease = null
            },
            onDismiss = { pokemonToRelease = null }
        )
    }
}

// Tarjeta que se desliza a la izquierda para liberar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeablePokemonCard(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    onSwipe: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onSwipe()
            false   // la tarjeta regresa; se quita solo si se confirma
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    ) {
        PokemonCard(pokemon = pokemon, onClick = onClick)
    }
}