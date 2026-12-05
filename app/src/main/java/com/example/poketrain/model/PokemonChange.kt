package com.example.poketrain.model

// Cambios que otras pantallas deben escuchar para refrescarse
sealed interface PokemonChange {
    data object Saved : PokemonChange                  // creado o editado
    data class Released(val id: Int) : PokemonChange   // liberado
}