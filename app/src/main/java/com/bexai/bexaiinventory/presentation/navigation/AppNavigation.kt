package com.bexai.bexaiinventory.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.TipoTarea
import com.bexai.bexaiinventory.presentation.ui.view.BodegaMainScreen
import com.bexai.bexaiinventory.presentation.ui.view.BusquedaManualScreen
import com.bexai.bexaiinventory.presentation.ui.view.ConteoScreen
import com.bexai.bexaiinventory.presentation.ui.view.GerenciaMainScreen
import com.bexai.bexaiinventory.presentation.ui.view.LoginScreen
import com.bexai.bexaiinventory.presentation.ui.view.MainScreen
import com.bexai.bexaiinventory.presentation.ui.view.ScannerScreen
import com.bexai.bexaiinventory.presentation.ui.view.SeleccionSucursalScreen
import com.bexai.bexaiinventory.presentation.ui.view.SoporteMainScreen
import com.bexai.bexaiinventory.presentation.ui.view.splashScreen

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SELECCION = "seleccion/{codigo}"
    const val HOME_TERRENO = "home_terreno/{codigo}"
    const val HOME_BODEGA = "home_bodega/{codigo}"
    const val HOME_GERENCIA = "home_gerencia/{codigo}"
    const val HOME_SOPORTE = "home_soporte/{codigo}"
    const val BUSQUEDA = "busqueda"

    // Rutas unificadas con parámetros opcionales
    const val SCANNER_ROUTE = "scanner?tareaId={tareaId}"
    const val CONTEO_ROUTE = "conteo?tareaId={tareaId}&pasillo={pasillo}&modo={modo}"

    fun seleccion(codigo: String) = "seleccion/${Uri.encode(codigo)}"

    fun scanner(tareaId: Int = -1) = "scanner?tareaId=$tareaId"

    fun conteo(tareaId: Int = -1, pasillo: String? = null, modo: String = "CONTEO") =
        "conteo?tareaId=$tareaId&pasillo=${Uri.encode(pasillo.orEmpty())}&modo=$modo"

    fun requiereJornada(rol: Rol) = rol != Rol.GERENCIA && rol != Rol.SOPORTE_IT

    fun inicioPara(rol: Rol, codigo: String): String {
        val safeCodigo = Uri.encode(codigo)
        return when (rol) {
            Rol.TERRENO -> "home_terreno/$safeCodigo"
            Rol.BODEGA -> "home_bodega/$safeCodigo"
            Rol.GERENCIA -> "home_gerencia/$safeCodigo"
            Rol.SOPORTE_IT -> "home_soporte/$safeCodigo"
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val argCodigo = listOf(navArgument("codigo") { type = NavType.StringType })

    fun cerrarSesion(nav: NavController) {
        nav.navigate(Rutas.LOGIN) {
            popUpTo(nav.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Rutas.SPLASH) {
        composable(Rutas.SPLASH) {
            splashScreen(navController)
        }

        composable(Rutas.LOGIN) {
            LoginScreen(
                logeado = { codigo, rol ->
                    val destino = if (Rutas.requiereJornada(rol)) {
                        Rutas.seleccion(codigo)
                    } else {
                        Rutas.inicioPara(rol, codigo)
                    }
                    navController.navigate(destino) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.SELECCION, arguments = argCodigo) { entry ->
            val codigo = entry.arguments?.getString("codigo").orEmpty()
            SeleccionSucursalScreen(
                operadorCodigo = codigo,
                onJornadaIniciada = { rol ->
                    navController.navigate(Rutas.inicioPara(rol, codigo)) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        // Operador (con cámara)
        composable(Rutas.HOME_TERRENO, arguments = argCodigo) {
            MainScreen(
                onSinJornada = { cerrarSesion(navController) },
                onAbrirEscaner = { navController.navigate(Rutas.scanner()) },
                onAbrirBusqueda = { navController.navigate(Rutas.BUSQUEDA) },
                onAbrirConteo = { navController.navigate(Rutas.conteo()) },
                onAbrirTarea = { tarea ->
                    when (tarea.tipo) {
                        TipoTarea.CONTEO, TipoTarea.RECONTEO -> navController.navigate(
                            Rutas.conteo(tarea.id, tarea.pasillo, tarea.tipo.name)
                        )
                        TipoTarea.RECEPCION -> navController.navigate(Rutas.scanner(tarea.id))
                    }
                }
            )
        }

        // Encargado de bodega
        composable(Rutas.HOME_BODEGA, arguments = argCodigo) {
            BodegaMainScreen(
                onSinJornada = { cerrarSesion(navController) },
                onAbrirEscaner = { navController.navigate(Rutas.scanner()) }
            )
        }

        // Gerencia (sin jornada)
        composable(Rutas.HOME_GERENCIA, arguments = argCodigo) {
            GerenciaMainScreen(
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        // Soporte IT (sin jornada)
        composable(Rutas.HOME_SOPORTE, arguments = argCodigo) { entry ->
            val codigo = entry.arguments?.getString("codigo").orEmpty().ifBlank { "OP-1009" }
            SoporteMainScreen(
                operadorCodigo = codigo,
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        // Scanner (unificado)
        composable(
            route = Rutas.SCANNER_ROUTE,
            arguments = listOf(
                navArgument("tareaId") { type = NavType.IntType; defaultValue = -1 }
            )
        ) {
            ScannerScreen(onVolver = { navController.popBackStack() })
        }

        // Conteo (unificado)
        composable(
            route = Rutas.CONTEO_ROUTE,
            arguments = listOf(
                navArgument("tareaId") { type = NavType.IntType; defaultValue = -1 },
                navArgument("pasillo") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("modo") { type = NavType.StringType; defaultValue = "CONTEO" }
            )
        ) {
            ConteoScreen(onVolver = { navController.popBackStack() })
        }

        // Búsqueda manual
        composable(Rutas.BUSQUEDA) {
            BusquedaManualScreen(onVolver = { navController.popBackStack() })
        }
    }
}
