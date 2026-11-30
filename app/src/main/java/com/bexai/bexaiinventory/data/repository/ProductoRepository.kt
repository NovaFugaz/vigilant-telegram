package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.data.mapper.toEntity
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.domain.model.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProductoRepository @Inject constructor(
    private val productoDao: ProductoDao,
    private val inventoryApiService: InventoryApiService? = null
) {
    suspend fun syncProductosDesdeApi(sucursalId: Int = 1): Result<Unit> {
        return try {
            val api = inventoryApiService ?: return Result.failure(IllegalStateException("API no disponible"))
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

    suspend fun seedProductos() {
        if (productoDao.contarProductos() == 0) {
            val syncResult = syncProductosDesdeApi()
            if (syncResult.isFailure && productoDao.contarProductos() == 0) {
                productoDao.insertarProductos(MockData.productosIniciales)
            }
        }
    }

    fun obtenerProductos(sucursalId: Int): Flow<List<Producto>> {
        return productoDao.obtenerProductosPorSucursal(sucursalId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun buscarPorCodigo(codigo: String, sucursalId: Int): Producto? {
        val local = productoDao.buscarPorCodigo(codigo, sucursalId)?.toDomain()
        if (local != null) return local

        return try {
            val api = inventoryApiService ?: return null
            val response = api.obtenerProductoPorCodigo(codigo)
            if (response.isSuccessful) {
                response.body()?.let { dto ->
                    val entity = dto.toEntity(sucursalId)
                    productoDao.insertarProductos(listOf(entity))
                    dto.toDomain()
                }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun guardarProducto(productoEntity: ProductoEntity) {
        productoDao.insertarProductos(listOf(productoEntity))
    }

    suspend fun actualizarStock(sku: String, nuevoStock: Int) {
        productoDao.actualizarStock(sku, nuevoStock)
    }
}