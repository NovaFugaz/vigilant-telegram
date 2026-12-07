package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.data.mapper.toDto
import com.bexai.bexaiinventory.data.mapper.toEntity
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.ActualizarStockRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.Producto
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProductoRepository @Inject constructor(
    private val productoDao: ProductoDao,
    private var inventoryApiService: InventoryApiService? = null
) {

    private fun resolveApi(context: Context?): InventoryApiService? {
        if (inventoryApiService != null) return inventoryApiService
        if (context != null) {
            return try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    RepositoryEntryPoint::class.java
                )
                entryPoint.inventoryApiService().also { inventoryApiService = it }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    suspend fun syncProductosDesdeApi(context: Context? = null, sucursalId: Int = 1): Result<Unit> {
        return try {
            val api = resolveApi(context) ?: return Result.failure(IllegalStateException("API no disponible"))
            val response = api.listarProductos(size = 100)
            if (response.isSuccessful) {
                val items = response.body()?.content ?: emptyList()
                if (items.isNotEmpty()) {
                    val entities = items.map { it.toEntity(sucursalId) }
                    productoDao.insertarProductos(entities)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error HTTP: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedProductos(context: Context? = null) {
        val syncResult = syncProductosDesdeApi(context)
        if (syncResult.isFailure && productoDao.contarProductos() == 0) {
            productoDao.insertarProductos(MockData.productosIniciales)
        }
    }

    fun obtenerProductos(sucursalId: Int): Flow<List<Producto>> {
        return productoDao.obtenerProductosPorSucursal(sucursalId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun buscarPorCodigo(codigo: String, sucursalId: Int, context: Context? = null): Producto? {
        val local = productoDao.buscarPorCodigo(codigo, sucursalId)?.toDomain()
        if (local != null) return local

        return try {
            val api = resolveApi(context) ?: return null
            val response = api.obtenerProductoPorCodigo(codigo)
            if (response.isSuccessful) {
                response.body()?.let { dto ->
                    val entity = dto.toEntity(sucursalId)
                    productoDao.insertarProductos(listOf(entity))
                    dto.toDomain()
                }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun guardarProducto(productoEntity: ProductoEntity, context: Context? = null) {
        productoDao.insertarProductos(listOf(productoEntity))
        try {
            val api = resolveApi(context)
            api?.crearProducto(productoEntity.toDto())
        } catch (_: Exception) {
        }
    }

    suspend fun actualizarStock(
        sku: String,
        nuevoStock: Int,
        sucursalId: Int,
        context: Context? = null
    ): Result<Unit> {
        return try {
            val api = resolveApi(context)
            if (api != null) {
                val request = ActualizarStockRequestDto(
                    sucursalId = sucursalId,
                    nuevoStock = nuevoStock
                )
                val response = api.actualizarStock(sku, request)

                if (response.isSuccessful) {
                    productoDao.actualizarStock(sku, nuevoStock)
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Error HTTP ${response.code()}: ${response.message()}"))
                }
            } else {
                productoDao.actualizarStock(sku, nuevoStock)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
