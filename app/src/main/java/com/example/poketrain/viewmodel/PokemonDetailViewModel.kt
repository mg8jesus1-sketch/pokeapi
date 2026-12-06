package com.example.poketrain.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.dto.PokemonDto
import com.example.poketrain.model.PokemonChange
import com.example.poketrain.repository.PokemonRepository
import com.example.poketrain.uistate.UiEvent
import com.example.poketrain.uistate.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Lógica del detalle de un Pokémon. El id llega por el constructor
class PokemonDetailViewModel(
    private val id: Int,
    private val repository: PokemonRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState.asStateFlow()

    // true si el Pokémon es mío (se comparan el id de la sesión y el user_id)
    val isOwner: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { state, trainerId ->
        state is UiState.Success && state.data.user_id == trainerId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // true cuando ya se liberó: la pantalla regresa
    private val _released = MutableStateFlow(false)
    val released: StateFlow<Boolean> = _released.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        load()
        // Si se edita este Pokémon, se vuelve a cargar y se avisa
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change == PokemonChange.Saved) {
                    load()
                    _events.emit(UiEvent.ShowMessage("Cambios guardados"))
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun release() {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _released.value = true
                is ApiResult.Error -> _events.emit(UiEvent.ShowMessage(result.message))
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                PokemonDetailViewModel(id, app.container.pokemonRepository, app.container.tokenManager)
            }
        }
    }
}