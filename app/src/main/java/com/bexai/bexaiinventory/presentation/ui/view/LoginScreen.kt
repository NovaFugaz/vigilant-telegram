package com.bexai.bexaiinventory.presentation.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.presentation.ui.components.FormTextField
import com.bexai.bexaiinventory.presentation.ui.components.SolicitarRecuperacionDialog
import com.bexai.bexaiinventory.presentation.ui.components.LoginHeader
import com.bexai.bexaiinventory.presentation.ui.components.PrimaryButton
import com.bexai.bexaiinventory.presentation.ui.components.RoleOptionCard
import com.bexai.bexaiinventory.presentation.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    logeado: (String, Rol) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val operador = estado.operador
    val camposActivos = !estado.cargando && operador == null

    // Para ver / ocultar el PIN
    var pinVisible by remember { mutableStateOf(false) }

    // Para la animación de entrada de la tarjeta del formulario
    var mostrarFormulario by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrarFormulario = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        LoginHeader()

        Spacer(Modifier.height(35.dp))

        AnimatedVisibility(
            visible = mostrarFormulario,
            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Inicio de Sesión",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ingresa con tu código y PIN",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))

                    FormTextField(
                        value = estado.codigo,
                        onValueChange = { viewModel.onCodigoChange(it) },
                        label = "Código de operador",
                        placeholder = "OP-0000",
                        error = estado.codigoError,
                        enabled = camposActivos,
                        leadingIcon = Icons.Default.Person
                    )

                    FormTextField(
                        value = estado.pin,
                        onValueChange = { viewModel.onPinChange(it) },
                        label = "PIN (4 a 6 dígitos)",
                        error = estado.pinError,
                        enabled = camposActivos,
                        leadingIcon = Icons.Default.Lock,
                        visualTransformation = if (pinVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { pinVisible = !pinVisible }) {
                                Icon(
                                    imageVector = if (pinVisible) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    contentDescription = if (pinVisible) "Ocultar PIN" else "Mostrar PIN"
                                )
                            }
                        }
                    )

                    var mostrarRecuperacion by remember { mutableStateOf(false) }

                    if (mostrarRecuperacion) {
                        SolicitarRecuperacionDialog(
                            onDismiss = { mostrarRecuperacion = false },
                            onEnviarSolicitud = { codigo, nombre, motivo ->
                                viewModel.solicitarRecuperacion(codigo, nombre, motivo)
                            }
                        )
                    }

                    TextButton(
                        onClick = { mostrarRecuperacion = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("¿Olvidaste tu PIN / Contraseña?", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(Modifier.height(8.dp))

                    when {
                        estado.cargando -> {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(8.dp))
                            Text("Buscando operador...")
                        }

                        operador != null -> {
                            // La tarjeta del rol aparece con animación
                            AnimatedVisibility(
                                visibleState = remember {
                                    MutableTransitionState(false).apply { targetState = true }
                                },
                                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 2 }
                            ) {
                                RoleOptionCard(
                                    title = operador.rol.cargo,
                                    subtitle = "${operador.nombre} · ${operador.codigo}",
                                    selected = true
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            PrimaryButton(
                                text = "Continuar",
                                onClick = { logeado(operador.codigo, operador.rol) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        else -> {
                            PrimaryButton(
                                text = "Iniciar Sesión",
                                onClick = { viewModel.validar() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

    }
}