package com.example.poketrain.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Crea el almacén "session" en el teléfono
private val Context.dataStore by preferencesDataStore(name = "session")

// Guarda, lee y borra el token y el id del entrenador
class TokenManager(private val context: Context) {

    private val TOKEN = stringPreferencesKey("access_token")
    private val TRAINER_ID = intPreferencesKey("trainer_id")

    // Token guardado (null si no hay sesión)
    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN] }

    // Id del entrenador que inició sesión
    val trainerId: Flow<Int?> = context.dataStore.data.map { it[TRAINER_ID] }

    // Guarda la sesión al hacer login o registro
    suspend fun save(token: String, trainerId: Int) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[TRAINER_ID] = trainerId
        }
    }

    // Borra la sesión (logout o error 401)
    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}