package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.presentation.ui.components.CentroAsignadoCard
import com.bexai.bexaiinventory.presentation.ui.components.PrimaryButton
import com.bexai.bexaiinventory.presentation.ui.components.TopBar
import com.bexai.bexaiinventory.presentation.ui.components.TurnoAsignadoCard
import com.bexai.bexaiinventory.presentation.viewmodel.SeleccionViewModel

@Composable
fun SeleccionSucursalScreen(
    operadorCodigo: String,
    onJornadaIniciada: (Rol) -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: SeleccionViewModel = viewModel()
) {
    LaunchedEffect(operadorCodigo) { viewModel.cargar(operadorCodigo) }

    val asignacion = viewModel.asignacion

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        TopBar(subtitle = "Jornada")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text("Tu asignación de hoy", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            when {
                viewModel.error != null -> {
                    Text(viewModel.error!!, color = MaterialTheme.colorScheme.error)
                }
                asignacion == null -> {
                    Text("Cargando asignación...")
                }
                else -> {
                    CentroAsignadoCard(
                        nombre = asignacion.sucursalNombre,
                        direccion = asignacion.direccion
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Turno.values().forEach { turno ->
                            TurnoAsignadoCard(
                                turno = turno,
                                seleccionado = turno == asignacion.turno,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                text = "Comenzar jornada →",
                enabled = viewModel.puedeComenzar,
                onClick = { viewModel.comenzar(operadorCodigo, onJornadaIniciada) },
                modifier = Modifier.fillMaxWidth()
            )

            // menos mal lo deje por si me daba por volver a ocuparlo
            TextButton(onClick = onCerrarSesion) {
                Text(
                    text = "Volver",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(35.dp))
        }
    }
}