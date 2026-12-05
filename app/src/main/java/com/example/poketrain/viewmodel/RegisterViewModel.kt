package com.example.poketrain.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.remote.dto.RegisterRequest
import com.example.poketrain.repository.AuthRepository
import com.example.poketrain.uistate.RegisterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name", errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email", errorMessage = null) }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(region = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password", errorMessage = null) }
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.update {
            it.copy(
                passwordConfirmation = value,
                fieldErrors = it.fieldErrors - "password_confirmation",
                errorMessage = null
            )
        }
    }

    fun register() {
        val actual = _uiState.value
        if (actual.isLoading) return

        // Validación local
        val errores = mutableMapOf<String, String>()
        if (actual.name.isBlank()) {
            errores["name"] = "El nombre es obligatorio"
        } else if (actual.name.length > 255) {
            errores["name"] = "Máximo 255 caracteres"
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(actual.email.trim()).matches()) {
            errores["email"] = "Escribe un email válido"
        }
        if (actual.password.isEmpty()) {
            errores["password"] = "Escribe una contraseña"
        }
        if (actual.password != actual.passwordConfirmation) {
            errores["password_confirmation"] = "Las contraseñas no coinciden"
        }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }

        val request = RegisterRequest(
            name = actual.name.trim(),
            email = actual.email.trim(),
            password = actual.password,
            password_confirmation = actual.passwordConfirmation,
            region = actual.region
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                }
                is ApiResult.Error -> {
                    val erroresCampo = result.fieldErrors.mapValues { it.value.firstOrNull() ?: "" }
                    val mensaje = if (erroresCampo.isNotEmpty()) null else result.message
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = mensaje, fieldErrors = erroresCampo)
                    }
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}