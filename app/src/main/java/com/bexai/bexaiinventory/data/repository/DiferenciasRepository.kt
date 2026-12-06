package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.DiferenciaStockInfo
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ConteoFisicoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.ConteoFisicoRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DiferenciasRepository @Inject constructor(
    private val conteoFisicoDao: ConteoFisicoDao,
    private val productoDao: ProductoDao? = null,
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

    suspend fun syncConteosDesdeApi(context: Context? = null, sucursalId: Long = 1L): Result<Unit> {
        return try {
            val api = resolveApi(context) ?: return Result.failure(IllegalStateException("API no disponible"))
            val response = api.listarConteos(sucursalId)
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                if (dtos.isNotEmpty()) {
                    val entities = dtos.map { dto ->
                        ConteoFisicoEntity(
                            id = dto.id.toInt(),
                            sku = dto.sku ?: "",
                            stockTeorico = dto.stockTeorico ?: 0,
                            conteoFisico = dto.conteoFisico ?: 0,
                            motivo = dto.motivo ?: "Ajuste de inventario",
                            fechaIso = dto.fechaIso ?: "2026-12-04",
                            sucursalId = (dto.sucursalId ?: 1L).toInt()
                        )
                    }
                    conteoFisicoDao.insertarConteos(entities)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedConteos(context: Context? = null) {
        val syncResult = syncConteosDesdeApi(context)
        if (syncResult.isFailure && conteoFisicoDao.contarConteos() == 0) {
            conteoFisicoDao.insertarConteos(MockData.conteosIniciales)
        }
    }

    fun obtenerDescalces(sucursalId: Int = 1): Flow<List<DiferenciaStockInfo>> {
        return conteoFisicoDao.obtenerDescalces(sucursalId)
    }

    suspend fun registrarConteo(conteo: ConteoFisicoEntity, context: Context? = null) {
        conteoFisicoDao.insertarConteo(conteo)
        try {
            val api = resolveApi(context)
            if (api != null) {
                val req = ConteoFisicoRequestDto(
                    sku = conteo.sku,
                    conteoFisico = conteo.conteoFisico,
                    stockTeorico = conteo.stockTeorico,
                    motivo = conteo.motivo,
                    sucursalId = conteo.sucursalId.toLong()
                )
                api.registrarConteo(req)
            }
        } catch (_: Exception) {
        }
    }

    suspend fun aprobarAjuste(id: Int, sku: String, nuevoStock: Int, context: Context? = null) {
        productoDao?.actualizarStock(sku, nuevoStock)
        conteoFisicoDao.eliminarConteo(id)
        try {
            val api = resolveApi(context)
            api?.aprobarConteo(id.toLong(), sku, nuevoStock)
        } catch (_: Exception) {
        }
    }

    suspend fun rechazarAjuste(id: Int, context: Context? = null) {
        conteoFisicoDao.eliminarConteo(id)
        try {
            val api = resolveApi(context)
            api?.rechazarConteo(id.toLong())
        } catch (_: Exception) {
        }
    }
}
