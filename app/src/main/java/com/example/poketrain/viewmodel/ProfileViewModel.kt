package com.example.poketrain.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.dto.UpdateTrainerRequest
import com.example.poketrain.repository.AuthRepository
import com.example.poketrain.repository.TrainerRepository
import com.example.poketrain.uistate.ProfileUiState
import com.example.poketrain.uistate.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lógica de Mi perfil
class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val trainerRepository: TrainerRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        load()
    }

    // Trae mis datos con el id guardado en la sesión
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }

            val id = tokenManager.trainerId.first()
            if (id == null) {
                _uiState.update { it.copy(isLoading = false, loadError = "No se encontró tu sesión") }
                return@launch
            }

            when (val result = trainerRepository.getTrainer(id)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(
                            trainer = t,
                            name = t.name,
                            email = t.email,
                            region = t.region,
                            isLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, loadError = result.message) }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name", errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email", errorMessage = null) }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(region = value) }
    }

    fun save() {
        val actual = _uiState.value
        val original = actual.trainer ?: return
        if (actual.isSaving) return

        // Validación local
        val errores = mutableMapOf<String, String>()
        if (actual.name.isBlank()) errores["name"] = "El nombre es obligatorio"
        if (!Patterns.EMAIL_ADDRESS.matcher(actual.email.trim()).matches()) {
            errores["email"] = "Escribe un email válido"
        }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }

        // Solo se envía lo que cambió
        val request = UpdateTrainerRequest(
            name = if (actual.name != original.name) actual.name.trim() else null,
            email = if (actual.email != original.email) actual.email.trim() else null,
            region = if (actual.region != original.region) actual.region else null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            when (val result = trainerRepository.update(original.id, request)) {
                is ApiResult.Success -> {
                    // La respuesta puede no traer pokemon_count: se conserva el anterior
                    val nuevo = result.data.copy(
                        pokemon_count = result.data.pokemon_count ?: original.pokemon_count
                    )
                    _uiState.update {
                        it.copy(
                            trainer = nuevo,
                            name = nuevo.name,
                            email = nuevo.email,
                            region = nuevo.region,
                            isSaving = false
                        )
                    }
                    _events.emit(UiEvent.ShowMessage("Perfil actualizado"))
                }
                is ApiResult.Error -> {
                    val erroresCampo = result.fieldErrors.mapValues { it.value.firstOrNull() ?: "" }
                    val mensaje = if (erroresCampo.isNotEmpty()) null else result.message
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = mensaje, fieldErrors = erroresCampo)
                    }
                }
            }
        }
    }

    // Aunque falle la petición, la sesión local se borra
    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            authRepository.logout()
            _uiState.update { it.copy(isSaving = false, sessionClosed = true) }
        }
    }

    fun deleteAccount() {
        val id = _uiState.value.trainer?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            when (val result = trainerRepository.deleteAccount(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, sessionClosed = true) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.emit(UiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                ProfileViewModel(
                    app.container.authRepository,
                    app.container.trainerRepository,
                    app.container.tokenManager
                )
            }
        }
    }
}