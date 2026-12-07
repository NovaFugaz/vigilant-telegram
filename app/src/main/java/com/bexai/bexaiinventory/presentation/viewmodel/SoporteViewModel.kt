package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import com.bexai.bexaiinventory.data.remote.api.AuthApiService
import com.bexai.bexaiinventory.data.remote.dto.OperadorCreateRequestDto
import com.bexai.bexaiinventory.data.remote.dto.PinResetRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import dagger.hilt.android.EntryPointAccessors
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

    init {
        sincronizar()
    }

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

    fun sincronizar() {
        viewModelScope.launch {
            val api = resolveAuthApi() ?: return@launch

            try {
                val resOperadores = api.listarOperadores()
                if (resOperadores.isSuccessful && resOperadores.body() != null) {
                    resOperadores.body()!!.forEach { dto ->
                        val existente = db.operadorDao().findByCode(dto.codigo)
                        val nombreCompleto = dto.nombre
                            ?: listOfNotNull(dto.pNombre, dto.apPaterno).joinToString(" ").ifBlank { dto.codigo }
                        val operador = Operador(
                            codigo = dto.codigo,
                            nombre = nombreCompleto,
                            pin = existente?.pin ?: "",
                            rol = parseRol(dto.rol),
                            sucursalId = (dto.sucursalId ?: 1L).toInt(),
                            turno = parseTurno(dto.turno)
                        )
                        db.operadorDao().agregarOperador(operador)
                    }
                }
            } catch (_: Exception) {
            }

            try {
                val resRecuperaciones = api.listarRecuperaciones(atendida = false)
                if (resRecuperaciones.isSuccessful && resRecuperaciones.body() != null) {
                    resRecuperaciones.body()!!.forEach { dto ->
                        db.solicitudRecuperacionDao().insertar(
                            SolicitudRecuperacionEntity(
                                id = dto.id,
                                operadorCodigo = dto.operadorCodigo ?: "",
                                nombreOperador = dto.nombreOperador ?: "",
                                mensaje = dto.mensaje ?: "",
                                fechaHora = dto.fechaHora ?: "",
                                atendida = dto.atendida ?: false,
                                nuevoPinGenerado = dto.nuevoPinGenerado
                            )
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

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
            val codigoLimpio = codigo.trim().uppercase()
            val nombreLimpio = nombre.trim()
            val pinLimpio = pin.trim()

            if (codigoLimpio.isBlank() || nombreLimpio.isBlank() || pinLimpio.length !in 4..6 || !pinLimpio.all { it.isDigit() }) {
                onResultado(false, "Complete todos los campos. El PIN debe tener entre 4 y 6 dígitos numéricos.")
                return@launch
            }
            val existe = db.operadorDao().findByCode(codigoLimpio)
            if (existe != null) {
                onResultado(false, "El código de operador $codigoLimpio ya existe.")
                return@launch
            }

            try {
                val api = resolveAuthApi()
                if (api != null) {
                    val response = api.crearOperador(
                        OperadorCreateRequestDto(
                            codigo = codigoLimpio,
                            nombre = nombreLimpio,
                            pin = pinLimpio,
                            rol = rol.name,
                            sucursalId = sucursalId.toLong(),
                            turno = turno.name
                        )
                    )
                    if (!response.isSuccessful && response.code() in 400..499 && response.code() != 401) {
                        val msg = if (response.code() == 409) {
                            "El código de operador $codigoLimpio ya existe en el servidor."
                        } else {
                            "Error al registrar en el servidor (HTTP ${response.code()}). Verifica el formato del código (ej. OP-2001)."
                        }
                        onResultado(false, msg)
                        return@launch
                    }
                }
            } catch (_: Exception) {
                // Fallback offline: se guarda localmente en Room
            }

            val nuevo = Operador(
                codigo = codigoLimpio,
                nombre = nombreLimpio,
                pin = pinLimpio,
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

            try {
                val api = resolveAuthApi()
                api?.resolverRecuperacion(solicitudId, PinResetRequestDto(nuevoPin = pinFinal))
            } catch (_: Exception) {
            }

            onExito()
        }
    }

    private fun parseRol(rolStr: String?): Rol {
        if (rolStr.isNullOrBlank()) return Rol.TERRENO
        return try {
            Rol.valueOf(rolStr.uppercase())
        } catch (_: Exception) {
            Rol.TERRENO
        }
    }

    private fun parseTurno(turnoStr: String?): Turno {
        if (turnoStr.isNullOrBlank()) return Turno.MANANA
        return try {
            Turno.valueOf(turnoStr.uppercase())
        } catch (_: Exception) {
            Turno.MANANA
        }
    }
}
