package com.example.poketrain.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

// Todas las operaciones sobre el historial están aquí
class Navigator(private val backStack: NavBackStack<NavKey>) {

    // Pantalla que se está viendo
    val current: NavKey? get() = backStack.lastOrNull()

    // Ir a una pantalla nueva
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    // Regresar una pantalla. Devuelve false si ya estamos en la raíz
    fun goBack(): Boolean {
        return if (backStack.size > 1) {
            backStack.removeLastOrNull()
            true
        } else {
            false
        }
    }

    // Cambia la pantalla actual por otra (Capturar → Detalle)
    fun replaceTop(key: NavKey) {
        backStack.removeLastOrNull()
        backStack.add(key)
    }

    // Borra todo el historial y deja solo una pantalla
    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    // Cambia de pestaña. La raíz siempre es Mi equipo
    fun switchTab(tab: TopLevelDestination) {
        backStack.clear()
        backStack.add(MyPokemon)
        if (tab.key != MyPokemon) {
            backStack.add(tab.key)
        }
    }
}