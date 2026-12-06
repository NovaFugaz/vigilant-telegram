package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SolicitarRecuperacionDialog(
    onDismiss: () -> Unit,
    onEnviarSolicitud: (suspend (codigo: String, nombre: String, motivo: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDataBase.getDatabase(context) }

    var codigoOperador by remember { mutableStateOf("") }
    var nombreOperador by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    var enviadoExito by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recuperar PIN / Contraseña", fontWeight = FontWeight.Bold) },
        text = {
            if (enviadoExito) {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        "✅ Solicitud enviada con éxito a Soporte IT.",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "El Administrador de Sistema (TI) revisará tu solicitud y restablecerá tu PIN.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        "Envía una solicitud al Administrador de Sistema (TI) para restablecer tu contraseña o PIN de acceso.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = codigoOperador,
                        onValueChange = { codigoOperador = it.uppercase() },
                        label = { Text("Código de Operador (ej. OP-1001)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nombreOperador,
                        onValueChange = { nombreOperador = it },
                        label = { Text("Nombre Completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { motivo = it },
                        label = { Text("Detalle o motivo (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMensaje != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorMensaje.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            if (enviadoExito) {
                Button(onClick = onDismiss) {
                    Text("Entendido")
                }
            } else {
                Button(
                    onClick = {
                        if (codigoOperador.isBlank() || nombreOperador.isBlank()) {
                            errorMensaje = "Por favor completa el código y tu nombre."
                            return@Button
                        }
                        scope.launch {
                            if (onEnviarSolicitud != null) {
                                onEnviarSolicitud(codigoOperador.trim(), nombreOperador.trim(), motivo.trim())
                            } else {
                                val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                                db.solicitudRecuperacionDao().insertar(
                                    SolicitudRecuperacionEntity(
                                        operadorCodigo = codigoOperador.trim(),
                                        nombreOperador = nombreOperador.trim(),
                                        mensaje = motivo.ifBlank { "Olvidó PIN de acceso" },
                                        fechaHora = fecha
                                    )
                                )
                            }
                            enviadoExito = true
                        }
                    }
                ) {
                    Text("Enviar Solicitud")
                }
            }
        },
        dismissButton = {
            if (!enviadoExito) {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}
