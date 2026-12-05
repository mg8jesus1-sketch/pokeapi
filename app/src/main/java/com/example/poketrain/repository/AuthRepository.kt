package com.example.poketrain.repository

import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.PokeApiService
import com.example.poketrain.data.remote.dto.LoginRequest
import com.example.poketrain.data.remote.dto.RegisterRequest
import com.example.poketrain.data.remote.dto.TrainerDto
import com.example.poketrain.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Inicio de sesión, registro y cierre de sesión
class AuthRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager
) {

    // true si hay un token guardado
    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }

        return when (result) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.access_token, result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> {
        val result = safeApiCall { api.register(request) }

        return when (result) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.access_token, result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        safeApiCall { api.logout() }   // aunque falle, se borra la sesión local
        tokenManager.clear()
    }
}