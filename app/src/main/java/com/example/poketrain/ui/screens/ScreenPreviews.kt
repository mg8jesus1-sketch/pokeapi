package com.example.poketrain.ui.screens

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrain.data.remote.dto.PokemonDto
import com.example.poketrain.data.remote.dto.TrainerDto
import com.example.poketrain.ui.components.EmptyView
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.PokemonCard
import com.example.poketrain.ui.components.TrainerCard
import com.example.poketrain.ui.theme.PokeTrainTheme
import com.example.poketrain.uistate.LoginUiState
import com.example.poketrain.uistate.PokemonFormUiState
import com.example.poketrain.uistate.ProfileUiState
import com.example.poketrain.uistate.RegisterUiState

// ---------- Datos falsos ----------
private val pikachu = PokemonDto(
    id = 1, user_id = 1, nombre = "Pikachu", tipo = "electric", nivel = 25,
    sprite_url = null, created_at = "2026-11-24T18:00:00+00:00"
)

private val bulbasaur = PokemonDto(
    id = 2, user_id = 1, nombre = "Bulbasaur", tipo = "grass,poison", nivel = 5,
    sprite_url = null, created_at = "2026-11-24T18:00:00+00:00"
)

private val entrenador = TrainerDto(
    id = 1, name = "Ash Ketchum", email = "ash@example.com", region = "Kanto",
    pokemon_count = 2, pokemon = listOf(pikachu, bulbasaur),
    created_at = "2026-11-24T18:00:00+00:00"
)

// ---------- Login ----------
@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    PokeTrainTheme {
        LoginContent(
            state = LoginUiState(email = "ash@example.com"),
            onEmailChange = {}, onPasswordChange = {}, onLoginClick = {}, onRegisterClick = {}
        )
    }
}

// ---------- Registro ----------
@Preview(showBackground = true)
@Composable
fun RegisterPreview() {
    PokeTrainTheme {
        RegisterContent(
            state = RegisterUiState(name = "Ash", email = "ash@example.com"),
            onBack = {}, onNameChange = {}, onEmailChange = {}, onRegionChange = {},
            onPasswordChange = {}, onPasswordConfirmationChange = {}, onRegisterClick = {}
        )
    }
}

// ---------- Mi equipo y Entrenadores (lista con tarjetas) ----------
@Preview(showBackground = true)
@Composable
fun PokemonListPreview() {
    PokeTrainTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PokemonCard(pokemon = pikachu, onClick = {})
            PokemonCard(pokemon = bulbasaur, onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainerListPreview() {
    PokeTrainTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TrainerCard(trainer = entrenador, isMe = true, onClick = {})
            TrainerCard(trainer = entrenador.copy(id = 2, name = "Misty", pokemon = null, pokemon_count = 0),
                isMe = false, onClick = {})
        }
    }
}

// ---------- Capturar y Editar ----------
@Preview(showBackground = true)
@Composable
fun CreatePokemonPreview() {
    PokeTrainTheme {
        PokemonFormContent(
            state = PokemonFormUiState(nombre = "Charmander", tipo = "fire", nivel = 5),
            isEditing = false,
            onClose = {}, onNombreChange = {}, onTipoChange = {}, onNivelChange = {},
            onSaveClick = {}, onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditPokemonPreview() {
    PokeTrainTheme {
        PokemonFormContent(
            state = PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 16, original = pikachu),
            isEditing = true,
            onClose = {}, onNombreChange = {}, onTipoChange = {}, onNivelChange = {},
            onSaveClick = {}, onRetry = {}
        )
    }
}

// ---------- Detalle de Pokémon ----------
@Preview(showBackground = true)
@Composable
fun PokemonDetailPreview() {
    PokeTrainTheme {
        PokemonDetailContent(pokemon = bulbasaur.copy(trainer = entrenador), onTrainerClick = {})
    }
}

// ---------- Detalle de entrenador ----------
@Preview(showBackground = true)
@Composable
fun TrainerDetailPreview() {
    PokeTrainTheme {
        TrainerDetailContent(trainer = entrenador, isMe = true, onPokemonClick = {}, onEditProfile = {})
    }
}

// ---------- Perfil ----------
@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    PokeTrainTheme {
        ProfileContent(
            state = ProfileUiState(
                trainer = entrenador, name = entrenador.name, email = entrenador.email,
                region = entrenador.region, isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNameChange = {}, onEmailChange = {}, onRegionChange = {},
            onSaveClick = {}, onLogoutClick = {}, onDeleteClick = {}, onRetry = {}
        )
    }
}

// ---------- Estados: cargando, vacío y error ----------
@Preview(showBackground = true)
@Composable
fun LoadingPreview() {
    PokeTrainTheme { LoadingView() }
}

@Preview(showBackground = true)
@Composable
fun EmptyPreview() {
    PokeTrainTheme {
        EmptyView(
            message = "Aún no has capturado ningún Pokémon",
            buttonText = "Capturar mi primer Pokémon",
            onButtonClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorPreview() {
    PokeTrainTheme {
        ErrorView(message = "Sin conexión con el servidor. Revisa tu red o la URL.", onButtonClick = {})
    }
}