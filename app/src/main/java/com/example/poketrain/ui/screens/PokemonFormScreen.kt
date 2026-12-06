package com.example.poketrain.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.R
import com.example.poketrain.ui.components.ConfirmDialog
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LevelBadge
import com.example.poketrain.ui.components.LoadingButton
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.uistate.PokemonFormUiState
import com.example.poketrain.viewmodel.PokemonFormViewModel

// Pantalla raíz: pokemonId = null → Capturar, pokemonId = id → Editar
@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(pokemonId))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDiscard by remember { mutableStateOf(false) }
    val isEditing = pokemonId != null

    // Cuando se guarda, avisa a la navegación
    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let { onSaved(it) }
    }

    // Al editar con cambios sin guardar, atrás pregunta primero
    BackHandler(enabled = isEditing && state.hasChanges) {
        showDiscard = true
    }

    PokemonFormContent(
        state = state,
        isEditing = isEditing,
        onClose = {
            if (isEditing && state.hasChanges) showDiscard = true else onBack()
        },
        onNombreChange = viewModel::onNombreChange,
        onTipoChange = viewModel::onTipoChange,
        onNivelChange = viewModel::onNivelChange,
        onSaveClick = viewModel::save,
        onRetry = viewModel::retryLoad
    )

    if (showDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.discard_title),
            message = stringResource(R.string.discard_message),
            confirmText = stringResource(R.string.action_discard),
            onConfirm = {
                showDiscard = false
                onBack()
            },
            onDismiss = { showDiscard = false }
        )
    }
}

// Solo dibuja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormContent(
    state: PokemonFormUiState,
    isEditing: Boolean,
    onClose: () -> Unit,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSaveClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditing) R.string.form_title_edit
                            else R.string.form_title_create
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoadingInitial -> LoadingView()
            state.loadError != null -> ErrorView(
                message = state.loadError,
                onButtonClick = onRetry
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.nombre,
                    onValueChange = onNombreChange,
                    label = {
                        Text(stringResource(R.string.label_name))
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    isError = state.fieldErrors.containsKey("nombre"),
                    supportingText = {
                        state.fieldErrors["nombre"]?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Aviso: solo al capturar
                if (!isEditing) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Text(
                                text = stringResource(R.string.form_info),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.tipo,
                    onValueChange = onTipoChange,
                    label = {
                        Text(stringResource(R.string.form_type_label))
                    },
                    isError = state.fieldErrors.containsKey("tipo"),
                    supportingText = {
                        state.fieldErrors["tipo"]?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Chips que rellenan el tipo con un toque
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("fire", "water", "grass", "electric").forEach { tipo ->
                        SuggestionChip(
                            onClick = { onTipoChange(tipo) },
                            label = { Text(tipo) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.form_level),
                        style = MaterialTheme.typography.titleMedium
                    )
                    LevelBadge(state.nivel)
                }

                Slider(
                    value = state.nivel.toFloat(),
                    onValueChange = { onNivelChange(it.toInt()) },
                    valueRange = 1f..100f,
                    steps = 98
                )

                state.fieldErrors["nivel"]?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                LoadingButton(
                    text = stringResource(
                        if (isEditing) R.string.action_save_changes
                        else R.string.action_capture
                    ),
                    isLoading = state.isLoading,
                    onClick = onSaveClick,
                    enabled = !isEditing || state.hasChanges
                )
            }
        }
    }
}
