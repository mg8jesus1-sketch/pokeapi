package com.example.poketrain

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.poketrain.navigation.PokeTrainerNavigation
import com.example.poketrain.ui.theme.PokeTrainTheme

// Única Activity: dibuja de borde a borde y arranca la navegación
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as PokeTrainApp).container

        setContent {
            PokeTrainTheme {
                PokeTrainerNavigation(container)
            }
        }
    }
}