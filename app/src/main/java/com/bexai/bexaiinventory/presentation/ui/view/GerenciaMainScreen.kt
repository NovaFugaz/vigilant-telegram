package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.runtime.Composable
import com.bexai.bexaiinventory.presentation.ui.components.ActionPerfil
import com.bexai.bexaiinventory.presentation.ui.components.ActionSalida
import com.bexai.bexaiinventory.presentation.ui.navigation.tabsGerencia

@Composable
fun GerenciaMainScreen(operadorCodigo: String = "OP-1008", onCerrarSesion: () -> Unit) {
    RoleScaffold(
        tabs = tabsGerencia,
        topBarActions = {
            ActionPerfil(operadorCodigo = operadorCodigo)
            ActionSalida(
                descripcion = "Cerrar sesión",
                titulo = "¿Cerrar sesión?",
                mensaje = "Volverás a la pantalla de inicio de sesión.",
                textoConfirmar = "Cerrar sesión",
                onConfirmar = onCerrarSesion,
            )
        }
    ) { route ->
        when (route) {
            "gerencia_tablero" -> GerenciaTableroScreen()
            "gerencia_reportes" -> GerenciaReportesScreen()
            "gerencia_alertas" -> AlertasScreen()
            "gerencia_tiendas" -> GerenciaReportesScreen()
            "gerencia_auditoria" -> DiferenciasBodegaScreen()
            else -> UnderConstructionScreen(title = route)
        }
    }
}
