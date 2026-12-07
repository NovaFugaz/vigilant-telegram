package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRecuperacionRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.LoginModel
import com.bexai.bexaiinventory.domain.repository.OperadorRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoginViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: OperadorRepository = OperadorRepository(
        AppDataBase.getDatabase(application).operadorDao()
    )
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(LoginModel())
    val uiState: StateFlow<LoginModel> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { repository.datitos() }
    }

    // codigo del funcionario
    fun onCodigoChange(nuevoC: String) {
        _uiState.update { it.copy(codigo = nuevoC.uppercase().trim(), codigoError = null) }
    }

    // para el pin
    fun onPinChange(nuevoP: String) {
        val pin = nuevoP.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(pin = pin, pinError = null) }
    }

    fun validar() {
        val estado = _uiState.value
        if (estado.cargando) return

        if (estado.codigo.isBlank()) {
            _uiState.update { it.copy(codigoError = "Ingrese su código de operador") }
            return
        }

        if (estado.pin.length !in 4..6) {
            _uiState.update { it.copy(pinError = "El PIN debe tener entre 4 y 6 dígitos") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }

            val result = repository.login(estado.codigo, estado.pin, getApplication())
            result.fold(
                onSuccess = { operador ->
                    _uiState.update { it.copy(cargando = false, operador = operador) }
                },
                onFailure = { error ->
                    val mensaje = error.message ?: "Error al iniciar sesión"
                    if (mensaje.contains("PIN", ignoreCase = true)) {
                        _uiState.update { it.copy(cargando = false, pinError = mensaje) }
                    } else {
                        _uiState.update { it.copy(cargando = false, codigoError = mensaje) }
                    }
                }
            )
        }
    }

    suspend fun solicitarRecuperacion(codigo: String, nombre: String, motivo: String) {
        val mensajeFinal = motivo.ifBlank { "Olvidó PIN de acceso" }
        val fechaFallback = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        var entity = SolicitudRecuperacionEntity(
            operadorCodigo = codigo.trim().uppercase(),
            nombreOperador = nombre.trim(),
            mensaje = mensajeFinal,
            fechaHora = fechaFallback
        )

        try {
            val api = EntryPointAccessors.fromApplication(
                getApplication<Application>().applicationContext,
                RepositoryEntryPoint::class.java
            ).authApiService()

            val response = api.solicitarRecuperacion(
                SolicitudRecuperacionRequestDto(
                    operadorCodigo = entity.operadorCodigo,
                    nombreOperador = entity.nombreOperador,
                    mensaje = entity.mensaje
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                entity = entity.copy(
                    id = dto.id,
                    fechaHora = dto.fechaHora ?: fechaFallback,
                    atendida = dto.atendida ?: false
                )
            }
        } catch (_: Exception) {
            // Fallback local en Room
        }

        try {
            AppDataBase.getDatabase(getApplication()).solicitudRecuperacionDao().insertar(entity)
        } catch (_: Exception) {
        }
    }
}