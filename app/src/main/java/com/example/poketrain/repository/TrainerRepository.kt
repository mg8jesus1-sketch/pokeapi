package com.example.poketrain.repository

import com.example.poketrain.data.ApiResult
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.PokeApiService
import com.example.poketrain.data.remote.dto.UpdateTrainerRequest
import com.example.poketrain.data.safeApiCall

// Lista, detalle, edición y eliminación de entrenadores
class TrainerRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getTrainers(page: Int = 1) = safeApiCall { api.getTrainers(page) }

    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }

    suspend fun update(id: Int, body: UpdateTrainerRequest) =
        safeApiCall { api.updateTrainer(id, body).data }

    // Elimina la cuenta y, si salió bien, borra la sesión local
    suspend fun deleteAccount(id: Int): ApiResult<Unit> {
        val result = safeApiCall { api.deleteTrainer(id) }

        return when (result) {
            is ApiResult.Success -> {
                tokenManager.clear()
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> result
        }
    }
}