package com.example.poketrain.data.remote.dto

// Entrenador tal como lo manda la API
data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    val pokemon_count: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    val created_at: String? = null
)

// Pokémon tal como lo manda la API
data class PokemonDto(
    val id: Int,
    val user_id: Int,
    val nombre: String,
    val tipo: String,              // "grass,poison"
    val nivel: Int,
    val sprite_url: String?,       // puede venir null
    val trainer: TrainerDto? = null,
    val created_at: String? = null
) {
    // Convierte "grass,poison" en ["grass", "poison"]
    fun listaTipos(): List<String> {
        return tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}

// Respuesta de login y registro
data class AuthResponse(
    val trainer: TrainerDto,
    val access_token: String,
    val token_type: String
)

// Respuesta con un solo objeto dentro de "data"
data class DataResponse<T>(
    val data: T
)

// Respuesta paginada (listas)
data class PageResponse<T>(
    val data: List<T>,
    val meta: PageMeta
)

data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val total: Int
)

// Respuesta de logout y delete
data class MessageResponse(
    val message: String
)

// Respuesta de error 422
data class ApiErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>? = null
)