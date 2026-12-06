package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SoporteViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDataBase.getDatabase(application)

    val operadores: StateFlow<List<Operador>> = db.operadorDao().obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solicitudesPendientes: StateFlow<List<SolicitudRecuperacionEntity>> = db.solicitudRecuperacionDao().obtenerPendientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun registrarUsuario(
        codigo: String,
        nombre: String,
        pin: String,
        rol: Rol,
        sucursalId: Int,
        turno: Turno,
        onResultado: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            if (codigo.isBlank() || nombre.isBlank() || pin.length < 4) {
                onResultado(false, "Complete todos los campos. El PIN debe tener al menos 4 dígitos.")
                return@launch
            }
            val existe = db.operadorDao().findByCode(codigo.trim().uppercase())
            if (existe != null) {
                onResultado(false, "El código de operador ${codigo.uppercase()} ya existe.")
                return@launch
            }

            val nuevo = Operador(
                codigo = codigo.trim().uppercase(),
                nombre = nombre.trim(),
                pin = pin.trim(),
                rol = rol,
                sucursalId = sucursalId,
                turno = turno
            )
            db.operadorDao().agregarOperador(nuevo)
            onResultado(true, "Usuario ${nuevo.nombre} (${nuevo.codigo}) registrado correctamente.")
        }
    }

    fun resolverSolicitudRecuperacion(solicitudId: Long, codigoOperador: String, nuevoPin: String, onExito: () -> Unit) {
        viewModelScope.launch {
            val pinFinal = nuevoPin.ifBlank { "123456" }
            db.operadorDao().actualizarPin(codigoOperador, pinFinal)
            db.solicitudRecuperacionDao().resolverSolicitud(solicitudId, pinFinal)
            onExito()
        }
    }
}
