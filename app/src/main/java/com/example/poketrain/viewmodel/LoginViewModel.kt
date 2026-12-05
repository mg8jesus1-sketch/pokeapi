package com.example.poketrain.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrain.PokeTrainApp
import com.example.poketrain.data.ApiResult
import com.example.poketrain.repository.AuthRepository
import com.example.poketrain.uistate.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email", errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password", errorMessage = null) }
    }

    fun login() {
        val actual = _uiState.value
        if (actual.isLoading) return   // evita doble toque

        // Validación local
        val errores = mutableMapOf<String, String>()
        if (!Patterns.EMAIL_ADDRESS.matcher(actual.email.trim()).matches()) {
            errores["email"] = "Escribe un email válido"
        }
        if (actual.password.isEmpty()) {
            errores["password"] = "Escribe tu contraseña"
        }
        if (errores.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errores) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = authRepository.login(actual.email.trim(), actual.password)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                }
                is ApiResult.Error -> {
                    // 422: error debajo de cada campo (solo el primero)
                    val erroresCampo = result.fieldErrors.mapValues { it.value.firstOrNull() ?: "" }
                    val mensaje = when {
                        result.code == 401 -> "Las credenciales proporcionadas son incorrectas."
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
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}