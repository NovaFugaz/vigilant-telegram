package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.Alerta
import com.bexai.bexaiinventory.domain.model.SeveridadAlerta
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import javax.inject.Inject

class AlertaRepository @Inject constructor(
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

    suspend fun syncAlertasDesdeApi(context: Context? = null): Result<Unit> {
        return try {
            val api = resolveApi(context)
                ?: return Result.failure(IllegalStateException("API no disponible"))
            val response = api.listarAlertas()
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                if (dtos.isNotEmpty()) {
                    val entities = dtos.map { dto ->
                        AlertaEntity(
                            id = dto.id,
                            tituloAlerta = dto.tituloAlerta ?: "Alerta",
                            sku = dto.sku ?: "",
                            ean13 = dto.ean13 ?: "",
                            nombreProducto = dto.nombreProducto ?: "",
                            stockActual = dto.stockActual ?: 0,
                            stockRequerido = dto.stockRequerido ?: 0,
                            ubicacionNombre = dto.ubicacionNombre ?: "",
                            severidadAlerta = dto.severidad ?: "ADVERTENCIA_PREVENTIVA",
                            fechaIso = dto.fechaIso ?: "2026-12-04",
                            horaIso = dto.horaIso ?: "15:00:00",
                            atendida = dto.atendida ?: false
                        )
                    }
                    alertaDao.insertarAlertas(entities)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedAlertas(context: Context? = null) {
        val syncResult = syncAlertasDesdeApi(context)
        if (syncResult.isFailure && alertaDao.contarAlertas() == 0) {
            alertaDao.insertarAlertas(MockData.alertasIniciales)
        }
    }

    fun obtenerAlertas(): Flow<List<Alerta>> {
        return alertaDao.obtenerTodasLasAlertas().map { entities ->
            entities.map { entity ->
                Alerta(
                    id = entity.id,
                    tituloAlerta = entity.tituloAlerta,
                    sku = entity.sku,
                    ean13 = entity.ean13,
                    nombreProducto = entity.nombreProducto,
                    stockActual = entity.stockActual,
                    stockRequerido = entity.stockRequerido,
                    ubicacionNombre = entity.ubicacionNombre,
                    severidad = try {
                        SeveridadAlerta.valueOf(entity.severidadAlerta)
                    } catch (_: Exception) {
                        SeveridadAlerta.ADVERTENCIA_PREVENTIVA
                    },
                    fecha = try {
                        LocalDate.parse(entity.fechaIso)
                    } catch (_: Exception) {
                        LocalDate(2026, 12, 4)
                    },
                    hora = try {
                        LocalTime.parse(entity.horaIso)
                    } catch (_: Exception) {
                        LocalTime(15, 0, 0)
                    },
                    atendida = entity.atendida
                )
            }
        }
    }

    suspend fun atenderAlerta(alertaId: String, context: Context? = null) {
        // Actualizamos primero en Room para respuesta instantánea (Offline-first)
        alertaDao.marcarComoAtendida(alertaId)

        // Sincronizamos con el servidor
        try {
            val api = resolveApi(context)
            api?.atenderAlerta(alertaId)
        } catch (_: Exception) {
        }
    }

    suspend fun eliminarAlerta(alertaId: String, context: Context? = null) {
        alertaDao.eliminarAlerta(alertaId)

        try {
            val api = resolveApi(context)
            api?.eliminarAlerta(alertaId)
        } catch (_: Exception) {
        }
    }
}