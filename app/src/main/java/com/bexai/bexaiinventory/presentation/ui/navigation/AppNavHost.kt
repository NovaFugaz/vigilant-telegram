package com.bexai.bexaiinventory.presentation.ui.navigation

import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.presentation.ui.view.HomeOperadorScreen
import com.bexai.bexaiinventory.presentation.ui.view.AlertasScreen
import com.bexai.bexaiinventory.presentation.ui.view.FichaProductoScreen
import com.bexai.bexaiinventory.presentation.ui.view.StockCatalogScreen
import com.bexai.bexaiinventory.presentation.ui.view.UnderConstructionScreen


@Composable
fun AppNavHost (
    navController: NavHostController,
    operadorCodigo: String,
    onAbrirEscaner: () -> Unit = {},
    onAbrirBusqueda: () -> Unit = {},
    onAbrirConteo: () -> Unit = {},
    onAbrirTarea: (Tarea) -> Unit,
    modifier: Modifier = Modifier
){
    NavHost(
        navController = navController,
        startDestination = Screen.Inicio.route,
        modifier = modifier
    ){
      composable(Screen.Inicio.route){
          HomeOperadorScreen(operadorCodigo = operadorCodigo,
              onAbrirScanner = onAbrirEscaner,
              onAbrirBusqueda = onAbrirBusqueda,
              onAbrirConteo = onAbrirConteo,
              onAbrirTarea = onAbrirTarea)
      }
        composable(Screen.Stock.route) {
            StockCatalogScreen(
                onAbrirEscaner = onAbrirEscaner,
                onVerFicha = { sku -> navController.navigate(FichaRoute.crear(sku)) }
            )
        }

        composable(
            route = FichaRoute.ROUTE,
            arguments = listOf(navArgument(FichaRoute.ARG_SKU) { type = NavType.StringType })
        ) {
            FichaProductoScreen(onVolver = { navController.popBackStack() })
        }
      composable(Screen.Alertas.route) {
          AlertasScreen()
      }
    }
}