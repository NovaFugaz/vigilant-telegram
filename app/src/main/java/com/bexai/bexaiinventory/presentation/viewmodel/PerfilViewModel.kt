package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.Operador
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

    fun cargarPerfil(codigo: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true)
            val op = db.operadorDao().findByCode(codigo)
            _uiState.value = _uiState.value.copy(operador = op, cargando = false)
        }
    }

    fun guardarCambios(codigo: String, nuevoNombre: String, nuevoPin: String) {
        viewModelScope.launch {
            if (nuevoNombre.isBlank() || nuevoPin.length < 4) {
                _uiState.value = _uiState.value.copy(mensajeError = "El nombre no puede estar vacío y el PIN debe tener al menos 4 dígitos.")
                return@launch
            }
            db.operadorDao().actualizarPerfil(codigo, nuevoNombre.trim(), nuevoPin.trim())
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
