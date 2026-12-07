package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudReposicionDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.entity.SolicitudReposicionEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.AlertaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.EstadoRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SolicitudReposicionRepository @Inject constructor(
    private val solicitudReposicionDao: SolicitudReposicionDao,
    private val alertaDao: AlertaDao,
    private var inventoryApiService: InventoryApiService? = null
) {
    private fun resolveApi(context: Context?): InventoryApiService? {
        if (inventoryApiService != null) return inventoryApiService
        if (context != null) {
            return try {
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    RepositoryEntryPoint::class.java
                ).inventoryApiService().also { inventoryApiService = it }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    suspend fun seedSolicitudes(context: Context? = null) {
        val api = resolveApi(context)
        if (api != null) {
            try {
                val res = api.listarSolicitudes(1L)
                if (res.isSuccessful && res.body() != null) {
                    val dtos = res.body()!!
                    if (dtos.isNotEmpty()) {
                        val entities = dtos.map { dto ->
                            SolicitudReposicionEntity(
                                id = dto.id.toInt(),
                                sku = dto.sku ?: "",
                                nombreProducto = dto.nombreProducto ?: "",
                                cantidad = dto.cantidad ?: 1,
                                destino = dto.destino ?: "",
                                prioridad = dto.prioridad ?: "Normal",
                                observacion = dto.observacion ?: "",
                                estado = dto.estado ?: "Pendiente",
                                fechaIso = dto.fechaIso ?: "2026-12-04",
                                sucursalId = (dto.sucursalId ?: 1L).toInt()
                            )
                        }
                        solicitudReposicionDao.insertarSolicitudes(entities)
                        return
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (solicitudReposicionDao.contarSolicitudes() == 0) {
            solicitudReposicionDao.insertarSolicitudes(MockData.solicitudesIniciales)
        }
    }

    fun obtenerSolicitudes(sucursalId: Int = 1): Flow<List<SolicitudReposicionEntity>> {
        return solicitudReposicionDao.obtenerSolicitudes(sucursalId)
    }

    suspend fun emitirSolicitud(solicitud: SolicitudReposicionEntity, context: Context? = null) {
        var solicitudAGuardar = solicitud

        // Sincronización remota para persistir en Room con el ID real del servidor
        try {
            val api = resolveApi(context)
            if (api != null) {
                val req = SolicitudRequestDto(
                    sku = solicitud.sku,
                    nombreProducto = solicitud.nombreProducto,
                    cantidad = solicitud.cantidad,
                    destino = solicitud.destino,
                    prioridad = solicitud.prioridad,
                    observacion = solicitud.observacion,
                    sucursalId = solicitud.sucursalId.toLong()
                )
                val res = api.emitirSolicitud(req)
                val dto = if (res.isSuccessful) res.body() else null
                if (dto != null) {
                    solicitudAGuardar = solicitud.copy(
                        id = dto.id.toInt(),
                        estado = dto.estado ?: solicitud.estado,
                        fechaIso = dto.fechaIso ?: solicitud.fechaIso
                    )
                }
            }
        } catch (_: Exception) {
            // Fallback offline: se guarda el registro localmente
        }

        solicitudReposicionDao.insertarSolicitud(solicitudAGuardar)
    }

    suspend fun emitirAlertaManual(alerta: AlertaEntity, context: Context? = null) {
        // Guardamos en Room localmente
        alertaDao.insertarAlertas(listOf(alerta))

        // Sincronizamos con el backend
        try {
            val api = resolveApi(context)
            if (api != null) {
                val req = AlertaRequestDto(
                    tituloAlerta = alerta.tituloAlerta,
                    sku = alerta.sku,
                    ean13 = alerta.ean13,
                    nombreProducto = alerta.nombreProducto,
                    stockActual = alerta.stockActual,
                    stockRequerido = alerta.stockRequerido,
                    ubicacionNombre = alerta.ubicacionNombre,
                    severidad = alerta.severidadAlerta
                )
                api.emitirAlerta(req)
            }
        } catch (_: Exception) {
        }
    }

    suspend fun actualizarEstadoSolicitud(id: Int, nuevoEstado: String, context: Context? = null) {
        solicitudReposicionDao.actualizarEstado(id, nuevoEstado)
        try {
            val api = resolveApi(context)
            if (api != null) {
                val request = EstadoRequestDto(estado = nuevoEstado)
                api.cambiarEstadoSolicitud(id.toLong(), request)
            }
        } catch (_: Exception) {
        }
    }
}
