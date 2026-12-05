package com.example.poketrain

import android.app.Application
import com.example.poketrain.di.AppContainer

// Se ejecuta al abrir la app y crea el AppContainer
class PokeTrainApp : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}