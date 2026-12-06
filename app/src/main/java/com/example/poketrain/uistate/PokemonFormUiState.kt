package com.example.poketrain.uistate

import com.example.poketrain.data.remote.dto.PokemonDto

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val isLoadingInitial: Boolean = false,      // cargando el Pokémon a editar
    val loadError: String? = null,              // error al cargar el Pokémon a editar
    val isLoading: Boolean = false,             // guardando
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,            // si ya no es null, se guardó
    val original: PokemonDto? = null            // datos originales (solo al editar)
) {
    // true si el usuario cambió algo respecto al original
    val hasChanges: Boolean
        get() {
            val o = original
            return if (o == null) {
                nombre.isNotBlank() || tipo.isNotBlank()
            } else {
                nombre != o.nombre || tipo != o.tipo || nivel != o.nivel
            }
        }
}