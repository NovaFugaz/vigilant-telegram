package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.presentation.ui.components.ActionPerfil
import com.bexai.bexaiinventory.presentation.ui.components.ActionSalida
import com.bexai.bexaiinventory.presentation.ui.navigation.tabsSoporte
import com.bexai.bexaiinventory.presentation.viewmodel.SoporteViewModel

@Composable
fun SoporteMainScreen(
    operadorCodigo: String = "OP-1009",
    onCerrarSesion: () -> Unit,
    soporteViewModel: SoporteViewModel = viewModel()
) {
    RoleScaffold(
        tabs = tabsSoporte,
        topBarActions = {
            ActionPerfil(operadorCodigo = operadorCodigo)
            ActionSalida(
                descripcion = "Cerrar sesión",
                titulo = "¿Cerrar sesión?",
                mensaje = "Saldrás de la consola de administración de TI.",
                textoConfirmar = "Cerrar sesión",
                onConfirmar = onCerrarSesion
            )
        }
    ) { route ->
        when (route) {
            "soporte_usuarios" -> SoporteUsuariosScreen(soporteViewModel)
            "soporte_recuperacion" -> SoporteRecuperacionScreen(soporteViewModel)
            else -> UnderConstructionScreen(title = route)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoporteUsuariosScreen(viewModel: SoporteViewModel) {
    val operadores by viewModel.operadores.collectAsState()
    var mostrarModalCrear by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "Gestión de Usuarios y Cuentas",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Administra las cuentas de usuario, registra nuevos operadores y asigna sus roles.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(operadores, key = { it.codigo }) { op ->
                    OperadorCardItem(op)
                }
            }
        }

        FloatingActionButton(
            onClick = { mostrarModalCrear = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Text("+ Registrar Usuario", modifier = Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.onPrimary)
        }

        if (mostrarModalCrear) {
            CrearUsuarioDialog(
                onDismiss = { mostrarModalCrear = false },
                onCrear = { codigo, nombre, pin, rol, sucursal, turno, onResultado ->
                    viewModel.registrarUsuario(codigo, nombre, pin, rol, sucursal, turno, onResultado)
                }
            )
        }
    }
}

@Composable
fun OperadorCardItem(op: Operador) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = op.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text = "${op.codigo} · Sucursal ${op.sucursalId} (${op.turno.name})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = op.rol.cargo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearUsuarioDialog(
    onDismiss: () -> Unit,
    onCrear: (String, String, String, Rol, Int, Turno, (Boolean, String) -> Unit) -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf(Rol.TERRENO) }
    var sucursalId by remember { mutableStateOf(1) }
    var turnoSeleccionado by remember { mutableStateOf(Turno.MANANA) }

    var expandedRol by remember { mutableStateOf(false) }
    var expandedTurno by remember { mutableStateOf(false) }
    var mensajeFeedback by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Usuario", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it.uppercase() },
                    label = { Text("Código Operador (ej. OP-2001)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text("PIN / Contraseña (min 4 dïgitos)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                // Dropdown Rol
                ExposedDropdownMenuBox(
                    expanded = expandedRol,
                    onExpandedChange = { expandedRol = !expandedRol }
                ) {
                    OutlinedTextField(
                        value = rolSeleccionado.cargo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rol") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRol) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRol,
                        onDismissRequest = { expandedRol = false }
                    ) {
                        Rol.entries.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.cargo) },
                                onClick = {
                                    rolSeleccionado = r
                                    expandedRol = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Dropdown Turno
                ExposedDropdownMenuBox(
                    expanded = expandedTurno,
                    onExpandedChange = { expandedTurno = !expandedTurno }
                ) {
                    OutlinedTextField(
                        value = turnoSeleccionado.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Turno") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTurno) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTurno,
                        onDismissRequest = { expandedTurno = false }
                    ) {
                        Turno.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    turnoSeleccionado = t
                                    expandedTurno = false
                                }
                            )
                        }
                    }
                }

                if (mensajeFeedback != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = mensajeFeedback.orEmpty(),
                        color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onCrear(codigo, nombre, pin, rolSeleccionado, sucursalId, turnoSeleccionado) { exito, msg ->
                    esError = !exito
                    mensajeFeedback = msg
                    if (exito) {
                        onDismiss()
                    }
                }
            }) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun SoporteRecuperacionScreen(viewModel: SoporteViewModel) {
    val solicitudes by viewModel.solicitudesPendientes.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Solicitudes de Recuperación de PIN",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Revisa y resuelve las solicitudes de reestablecimiento de contraseña enviadas por los usuarios.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (solicitudes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("🎉 No hay solicitudes de recuperación pendientes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(solicitudes, key = { it.id }) { sol ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "${sol.nombreOperador} (${sol.operadorCodigo})", fontWeight = FontWeight.Bold)
                                Text(text = sol.fechaHora, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(text = "Motivo: ${sol.mensaje}", fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    viewModel.resolverSolicitudRecuperacion(sol.id, sol.operadorCodigo, "123456") {}
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Restablecer PIN a 123456")
                            }
                        }
                    }
                }
            }
        }
    }
}
