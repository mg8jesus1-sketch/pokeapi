package com.example.poketrain.uistate

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
}