package com.example.poketrain.ui.screens

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.ui.components.ConfirmDialog
import com.example.poketrain.ui.components.DeleteAccountDialog
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingButton
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.RegionDropdown
import com.example.poketrain.ui.components.TrainerAvatar
import com.example.poketrain.uistate.ProfileUiState
import com.example.poketrain.uistate.UiEvent
import com.example.poketrain.viewmodel.ProfileViewModel

// Pantalla raíz: conecta el ViewModel con el diseño
@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogout by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    // Cuando se cierra la sesión o se elimina la cuenta, regresa a Login
    LaunchedEffect(state.sessionClosed) {
        if (state.sessionClosed) onSessionClosed()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    ProfileContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onRegionChange = viewModel::onRegionChange,
        onSaveClick = viewModel::save,
        onLogoutClick = { showLogout = true },
        onDeleteClick = { showDelete = true },
        onRetry = viewModel::load
    )

    if (showLogout) {
        ConfirmDialog(
            title = stringResource(R.string.logout_title),
            message = stringResource(R.string.logout_message),
            confirmText = stringResource(R.string.logout_button),
            onConfirm = {
                showLogout = false
                viewModel.logout()
            },
            onDismiss = { showLogout = false }
        )
    }

    if (showDelete) {
        DeleteAccountDialog(
            onConfirm = {
                showDelete = false
                viewModel.deleteAccount()
            },
            onDismiss = { showDelete = false }
        )
    }
}

// Solo dibuja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title)) },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            state.isLoading -> LoadingView()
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
                // Encabezado
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrainerAvatar(name = state.trainer?.name ?: "", size = 64.dp)
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(
                            state.trainer?.name ?: "",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(
                                R.string.profile_email_count,
                                state.trainer?.email ?: "",
                                state.trainer?.pokemon_count ?: 0
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Formulario
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.label_name)) },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    isError = state.fieldErrors.containsKey("name"),
                    supportingText = {
                        state.fieldErrors["name"]?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    label = { Text(stringResource(R.string.label_email)) },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    isError = state.fieldErrors.containsKey("email"),
                    supportingText = {
                        state.fieldErrors["email"]?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                RegionDropdown(
                    selected = state.region,
                    onSelect = onRegionChange
                )

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                LoadingButton(
                    text = stringResource(R.string.action_save_changes),
                    isLoading = state.isSaving,
                    onClick = onSaveClick,
                    enabled = state.hasChanges
                )

                OutlinedButton(
                    onClick = onLogoutClick,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.logout_button))
                }

                // Zona de peligro
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.danger_zone),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            stringResource(R.string.danger_message),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        TextButton(
                            onClick = onDeleteClick,
                            enabled = !state.isSaving
                        ) {
                            Text(
                                stringResource(R.string.delete_account_title),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}