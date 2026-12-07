package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.remote.api.AuthApiService
import com.bexai.bexaiinventory.data.remote.dto.PerfilUpdateRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PerfilUiState(
    val operador: Operador? = null,
    val cargando: Boolean = false,
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDataBase.getDatabase(application)
    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private fun resolveAuthApi(): AuthApiService? {
        return try {
            EntryPointAccessors.fromApplication(
                getApplication<Application>().applicationContext,
                RepositoryEntryPoint::class.java
            ).authApiService()
        } catch (_: Exception) {
            null
        }
    }

    fun cargarPerfil(codigo: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true)
            val op = db.operadorDao().findByCode(codigo)
            _uiState.value = _uiState.value.copy(operador = op, cargando = false)
        }
    }

    fun guardarCambios(codigo: String, nuevoNombre: String, nuevoPin: String) {
        viewModelScope.launch {
            val nombreLimpio = nuevoNombre.trim()
            val pinLimpio = nuevoPin.trim()
            if (nombreLimpio.isBlank() || pinLimpio.length !in 4..6 || !pinLimpio.all { it.isDigit() }) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "El nombre no puede estar vacío y el PIN debe tener entre 4 y 6 dígitos numéricos."
                )
                return@launch
            }

            try {
                val api = resolveAuthApi()
                if (api != null) {
                    val response = api.actualizarPerfil(
                        PerfilUpdateRequestDto(nombre = nombreLimpio, pin = pinLimpio)
                    )
                    if (!response.isSuccessful && response.code() in 400..499 && response.code() != 401) {
                        _uiState.value = _uiState.value.copy(
                            mensajeError = "No se pudo actualizar el perfil en el servidor (HTTP ${response.code()}).",
                            mensajeExito = null
                        )
                        return@launch
                    }
                }
            } catch (_: Exception) {
                // Fallback offline: se actualiza localmente en Room
            }

            db.operadorDao().actualizarPerfil(codigo, nombreLimpio, pinLimpio)
            val opActualizado = db.operadorDao().findByCode(codigo)
            _uiState.value = _uiState.value.copy(
                operador = opActualizado,
                mensajeExito = "Perfil actualizado correctamente.",
                mensajeError = null
            )
        }
    }

    fun limpiarMensajes() {
        _uiState.value = _uiState.value.copy(mensajeExito = null, mensajeError = null)
    }
}
