package com.example.poketrain.data

import com.example.poketrain.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Resultado de una petición: o salió bien o salió con error
sealed interface ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>

    data class Error(
        val code: Int?,                                   // null = sin conexión
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap()
    ) : ApiResult<Nothing>
}

// Ejecuta una petición y nunca lanza excepciones: siempre devuelve ApiResult
suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string()
        val parsed = try {
            Gson().fromJson(body, ApiErrorResponse::class.java)
        } catch (ex: Exception) {
            null
        }

        val message = when (e.code()) {
            401 -> parsed?.message ?: "Sesión expirada, inicia sesión de nuevo"
            403 -> "No tienes permiso para esta acción"
            404 -> "Recurso no encontrado"
            422 -> parsed?.message ?: "Revisa los datos del formulario"
            429 -> "Demasiados intentos, espera un minuto"
            else -> "Error del servidor (" + e.code() + ")"
        }

        ApiResult.Error(e.code(), message, parsed?.errors ?: emptyMap())
    } catch (e: IOException) {
        ApiResult.Error(null, "Sin conexión con el servidor. Revisa tu red o la URL.")
    }
}