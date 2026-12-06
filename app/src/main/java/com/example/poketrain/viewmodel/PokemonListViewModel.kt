package com.example.poketrain.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.remote.dto.PokemonDto
import com.example.poketrain.model.PokemonChange
import com.example.poketrain.repository.PokemonRepository
import com.example.poketrain.uistate.UiEvent
import com.example.poketrain.uistate.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lógica de "Mi equipo"
class PokemonListViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState.asStateFlow()

    // Eventos de una sola vez (Snackbar)
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        load()
        // Si se crea, edita o libera un Pokémon en otra pantalla, esta lista se entera aquí
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load()
                    is PokemonChange.Released -> removeLocal(change.id)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getMyPokemon()) {
                is ApiResult.Success -> UiState.Success(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun release(pokemon: PokemonDto) {
        viewModelScope.launch {
            when (val result = repository.delete(pokemon.id)) {
                // La tarjeta desaparece sola al llegar PokemonChange.Released
                is ApiResult.Success -> _events.emit(UiEvent.ShowMessage(pokemon.nombre + " fue liberado"))
                is ApiResult.Error -> _events.emit(UiEvent.ShowMessage(result.message))
            }
        }
    }

    // Quita el Pokémon de la lista sin volver a pedirla
    private fun removeLocal(id: Int) {
        _uiState.update { state ->
            if (state is UiState.Success) {
                UiState.Success(state.data.filterNot { it.id == id })
            } else {
                state
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                PokemonListViewModel(app.container.pokemonRepository)
            }
        }
    }
}