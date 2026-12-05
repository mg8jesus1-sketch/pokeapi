package com.example.poketrain.data.remote

import com.example.poketrain.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Se ejecuta antes de cada petición: agrega Accept y el token Bearer
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // El interceptor corre en un hilo de fondo, por eso runBlocking es aceptable aquí
        val token = runBlocking { tokenManager.token.first() }

        val builder = chain.request().newBuilder()
            .header("Accept", "application/json")

        if (token != null) {
            builder.header("Authorization", "Bearer " + token)
        }

        return chain.proceed(builder.build())
    }
}