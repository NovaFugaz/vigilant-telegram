package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bexai.bexaiinventory.presentation.viewmodel.PerfilViewModel

@Composable
fun ActionPerfil(
    operadorCodigo: String,
    modifier: Modifier = Modifier
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    IconButton(onClick = { mostrarDialogo = true }, modifier = modifier) {
        Icon(
            painter = painterResource(id = android.R.drawable.ic_menu_myplaces),
            contentDescription = "Mi Perfil",
            tint = Color.White
        )
    }

    if (mostrarDialogo) {
        MiPerfilDialog(
            operadorCodigo = operadorCodigo,
            onDismiss = { mostrarDialogo = false }
        )
    }
}

@Composable
fun MiPerfilDialog(
    operadorCodigo: String,
    onDismiss: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(operadorCodigo) {
        viewModel.cargarPerfil(operadorCodigo)
    }

    val op = uiState.operador

    var nombre by remember(op) { mutableStateOf(op?.nombre.orEmpty()) }
    var pin by remember(op) { mutableStateOf(op?.pin.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Mi Perfil de Usuario", fontWeight = FontWeight.Bold) },
        text = {
            if (uiState.cargando || op == null) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Código: ${op.codigo}", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "Rol: ${op.rol.cargo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Sucursal: ${op.sucursalId} | Turno: ${op.turno}", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre Completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text("PIN / Contraseña") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.mensajeError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = uiState.mensajeError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    if (uiState.mensajeExito != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = uiState.mensajeExito.orEmpty(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.guardarCambios(operadorCodigo, nombre, pin)
                },
                enabled = op != null
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
