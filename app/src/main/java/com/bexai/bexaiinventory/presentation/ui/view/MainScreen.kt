package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.presentation.ui.components.ActionPerfil
import com.bexai.bexaiinventory.presentation.ui.components.ActionSalida
import com.bexai.bexaiinventory.presentation.ui.components.TopBar
import com.bexai.bexaiinventory.presentation.ui.navigation.AppNavHost
import com.bexai.bexaiinventory.presentation.ui.navigation.FichaRoute
import com.bexai.bexaiinventory.presentation.ui.navigation.items
import com.bexai.bexaiinventory.presentation.viewmodel.JornadaEstado
import com.bexai.bexaiinventory.presentation.viewmodel.JornadaViewModel

@Composable
fun MainScreen(
    onSinJornada: () -> Unit,
    onAbrirEscaner: () -> Unit = {},
    onAbrirBusqueda: () -> Unit = {},
    onAbrirConteo: () -> Unit = {},
    onAbrirTarea: (Tarea) -> Unit,
    jornadaViewModel: JornadaViewModel = viewModel()
) {
    val estado by jornadaViewModel.estado.collectAsState()

    when (estado) {
        JornadaEstado.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        // jornada terminada vuelve al login
        JornadaEstado.SinJornada -> LaunchedEffect(Unit) { onSinJornada() }

        is JornadaEstado.Iniciada -> {
            val navController = rememberNavController()
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

           // "ficha" en topbar en vez de "inicio"
            val titulo = items.find { it.route == currentRoute }?.title
                ?: if (currentRoute == FichaRoute.ROUTE) "Ficha" else "Inicio"

            Scaffold(
                topBar = {
                    TopBar(
                        subtitle = titulo,
                        actions = {
                            ActionPerfil(operadorCodigo = jornadaViewModel.codigo)
                            ActionSalida(
                                descripcion = "Terminar jornada",
                                titulo = "¿Terminar jornada?",
                                mensaje = "Se cerrará tu jornada y volverás al inicio de sesión.",
                                textoConfirmar = "Terminar",
                                onConfirmar = { jornadaViewModel.terminarJornada() }
                            )
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        items.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = currentRoute == screen.route,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    operadorCodigo = jornadaViewModel.codigo,
                    onAbrirEscaner = onAbrirEscaner,
                    onAbrirBusqueda = onAbrirBusqueda,
                    onAbrirConteo = onAbrirConteo,
                    onAbrirTarea = onAbrirTarea,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}