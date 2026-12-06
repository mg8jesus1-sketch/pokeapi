package com.example.poketrain.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.remote.dto.StorePokemonRequest
import com.example.poketrain.data.remote.dto.UpdatePokemonRequest
import com.example.poketrain.repository.PokemonRepository
import com.example.poketrain.uistate.PokemonFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lógica de Capturar (pokemonId = null) y Editar (pokemonId = id)
class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState())
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        if (pokemonId != null) {
            loadOriginal(pokemonId)
        }
    }

    // Al editar: trae el Pokémon y llena los campos
    fun loadOriginal(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, loadError = null) }

            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> {
                    val p = result.data
                    _uiState.update {
                        it.copy(
                            nombre = p.nombre,
                            tipo = p.tipo,
                            nivel = p.nivel,
                            original = p,
                            isLoadingInitial = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingInitial = false, loadError = result.message) }
                }
            }
        }
    }

    fun retryLoad() {
        if (pokemonId != null) loadOriginal(pokemonId)
    }

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, fieldErrors = it.fieldErrors - "nombre", errorMessage = null) }
    }

    fun onTipoChange(value: String) {
        _uiState.update { it.copy(tipo = value, fieldErrors = it.fieldErrors - "tipo", errorMessage = null) }
    }

    fun onNivelChange(value: Int) {
        _uiState.update { it.copy(nivel = value, fieldErrors = it.fieldErrors - "nivel") }
    }

    fun save() {
        val actual = _uiState.value
        if (actual.isLoading) return

        // Validación local
        val errores = mutableMapOf<String, String>()
        if (actual.nombre.isBlank()) errores["nombre"] = "El nombre es obligatorio"
        if (actual.nombre.length > 255) errores["nombre"] = "Máximo 255 caracteres"
        if (actual.tipo.isBlank()) errores["tipo"] = "El tipo es obligatorio"
        if (actual.nivel < 1 || actual.nivel > 100) errores["nivel"] = "El nivel va de 1 a 100"
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val original = actual.original
            val result = if (pokemonId == null || original == null) {
                // Capturar
                repository.create(
                    StorePokemonRequest(actual.nombre.trim(), actual.tipo.trim(), actual.nivel)
                )
            } else {
                // Editar: se envía solo lo que cambió (lo demás va null y no se manda)
                repository.update(
                    pokemonId,
                    UpdatePokemonRequest(
                        nombre = if (actual.nombre != original.nombre) actual.nombre.trim() else null,
                        tipo = if (actual.tipo != original.tipo) actual.tipo.trim() else null,
                        nivel = if (actual.nivel != original.nivel) actual.nivel else null
                    )
                )
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, savedPokemonId = result.data.id) }
                }
                is ApiResult.Error -> {
                    val erroresCampo = result.fieldErrors.mapValues { it.value.firstOrNull() ?: "" }
                    val mensaje = when {
                        result.code == 403 -> "No puedes editar un Pokémon de otro entrenador"
                        erroresCampo.isNotEmpty() -> null
                        else -> result.message
                    }
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = mensaje, fieldErrors = erroresCampo)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                PokemonFormViewModel(pokemonId, app.container.pokemonRepository)
            }
        }
    }
}