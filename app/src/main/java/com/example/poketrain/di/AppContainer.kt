package com.example.poketrain.di

import android.content.Context
import com.example.poketrain.data.local.TokenManager
import com.example.poketrain.data.remote.NetworkModule
import com.example.poketrain.repository.AuthRepository
import com.example.poketrain.repository.PokemonRepository
import com.example.poketrain.repository.TrainerRepository

// Crea las dependencias una sola vez. Los ViewModels las toman de aquí
class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val trainerRepository = TrainerRepository(api, tokenManager)
    val pokemonRepository = PokemonRepository(api)
}