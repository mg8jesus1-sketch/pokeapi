package com.example.poketrain.uistate

import com.example.poketrain.data.remote.dto.TrainerDto

data class ProfileUiState(
    val trainer: TrainerDto? = null,          // datos originales del servidor
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = true,            // cargando el perfil
    val loadError: String? = null,
    val isSaving: Boolean = false,            // guardando, cerrando sesión o eliminando
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val sessionClosed: Boolean = false        // true → la pantalla regresa a Login
) {
    // true si el usuario cambió algo respecto al original
    val hasChanges: Boolean
        get() {
            val t = trainer ?: return false
            return name != t.name || email != t.email || region != t.region
        }
}