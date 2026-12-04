package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.domain.model.LoginModel
import com.bexai.bexaiinventory.domain.repository.OperadorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

        if (estado.pin.length != 6) {
            _uiState.update { it.copy(pinError = "El PIN debe tener 6 dígitos") }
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
}