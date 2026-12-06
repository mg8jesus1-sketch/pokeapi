package com.example.poketrain.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.poketrain.di.AppContainer
import com.example.poketrain.ui.components.PokeTrainerNavigationBar
import com.example.poketrain.ui.screens.LoginScreen
import com.example.poketrain.ui.screens.PokemonDetailScreen
import com.example.poketrain.ui.screens.PokemonFormScreen
import com.example.poketrain.ui.screens.PokemonListScreen
import com.example.poketrain.ui.screens.ProfileScreen
import com.example.poketrain.ui.screens.RegisterScreen
import com.example.poketrain.ui.screens.SplashScreen
import com.example.poketrain.ui.screens.TrainerDetailScreen
import com.example.poketrain.ui.screens.TrainerListScreen

@Composable
fun PokeTrainerNavigation(container: AppContainer) {

    // Historial de pantallas: sobrevive a rotación y a que el sistema cierre la app
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    // Si el token desaparece (error 401) estando dentro de la app, vuelve a Login
    val isLoggedIn by container.authRepository.isLoggedIn
        .collectAsStateWithLifecycle(initialValue = true)

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) {
            navigator.replaceAll(Login)
        }
    }

    // La barra de abajo solo se ve en las 3 pestañas
    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) {
                PokeTrainerNavigationBar(selected = currentTab, onSelect = navigator::switchTab)
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {

                entry<Splash> {
                    SplashScreen(
                        onResult = { logged ->
                            navigator.replaceAll(if (logged) MyPokemon else Login)
                        }
                    )
                }

                entry<Login> {
                    LoginScreen(
                        onLoggedIn = { navigator.replaceAll(MyPokemon) },
                        onRegisterClick = { navigator.navigate(Register) }
                    )
                }

                entry<Register> {
                    RegisterScreen(
                        onBack = { navigator.goBack() },
                        onRegistered = { navigator.replaceAll(MyPokemon) }
                    )
                }

                entry<MyPokemon> {
                    PokemonListScreen(
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onAddClick = { navigator.navigate(CreatePokemon) }
                    )
                }

                entry<CreatePokemon> {
                    PokemonFormScreen(
                        pokemonId = null,
                        onBack = { navigator.goBack() },
                        onSaved = { id -> navigator.replaceTop(PokemonDetail(id)) }
                    )
                }

                entry<PokemonDetail> { key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditPokemon(key.id)) },
                        onTrainerClick = { trainerId -> navigator.navigate(TrainerDetail(trainerId)) }
                    )
                }

                entry<EditPokemon> { key ->
                    PokemonFormScreen(
                        pokemonId = key.id,
                        onBack = { navigator.goBack() },
                        onSaved = { navigator.goBack() }
                    )
                }

                entry<Trainers> {
                    TrainerListScreen(
                        onTrainerClick = { id -> navigator.navigate(TrainerDetail(id)) }
                    )
                }

                entry<TrainerDetail> { key ->
                    TrainerDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE) }
                    )
                }

                entry<Profile> {
                    ProfileScreen(onSessionClosed = { navigator.replaceAll(Login) })
                }
            }
        )
    }
}