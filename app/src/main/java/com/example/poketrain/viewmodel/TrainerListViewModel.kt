package com.example.poketrain.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.dto.TrainerDto
import com.example.poketrain.repository.TrainerRepository
import com.example.poketrain.uistate.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Lógica de la lista de entrenadores
class TrainerListViewModel(
    private val repository: TrainerRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<TrainerDto>>> = _uiState.asStateFlow()

    // Id del entrenador de la sesión (para mostrar la etiqueta "Tú")
    val myTrainerId: StateFlow<Int?> = tokenManager.trainerId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainers()) {
                is ApiResult.Success -> UiState.Success(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                TrainerListViewModel(app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}