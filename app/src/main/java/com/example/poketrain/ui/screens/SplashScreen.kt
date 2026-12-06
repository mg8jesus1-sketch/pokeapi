package com.example.poketrain.ui.screens

import androidx.compose.ui.res.stringResource
import com.example.poketrain.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.ui.components.PokeballPlaceholder
import com.example.poketrain.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

// Decide si va a Mi equipo (hay sesión) o a Login
@Composable
fun SplashScreen(
    onResult: (Boolean) -> Unit,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.Factory)
) {
    val logged by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(logged) {
        if (logged != null) {
            delay(800)
            onResult(logged == true)
        }
    }

    val colorTexto = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, Color(0xFF8E0000)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.size(132.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PokeballPlaceholder(size = 96.dp)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.splash_title), style = MaterialTheme.typography.displaySmall, color = colorTexto)
            Text(stringResource(R.string.splash_tagline), style = MaterialTheme.typography.bodyMedium, color = colorTexto)
            Spacer(Modifier.height(32.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(0.5f),
                color = colorTexto,
                trackColor = colorTexto.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.splash_checking), style = MaterialTheme.typography.bodySmall, color = colorTexto)
        }
    }
}