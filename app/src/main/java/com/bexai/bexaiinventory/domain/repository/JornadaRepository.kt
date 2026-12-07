package com.bexai.bexaiinventory.domain.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.JornadaDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.entity.Jornada
import com.bexai.bexaiinventory.data.local.entity.Sucursal
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.JornadaRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.Turno
import dagger.hilt.android.EntryPointAccessors

class JornadaRepository(
    private val sucursalDao: SucursalDao,
    private val jornadaDao: JornadaDao,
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

    fun sucursal() = sucursalDao.obtenerTodos()
    fun jornada(codigo: String) = jornadaDao.obtenerJornadaActual(codigo)

    suspend fun terminar(codigo: String, context: Context? = null) {
        jornadaDao.terminarJornada(codigo)
        try {
            val api = resolveApi(context)
            api?.terminarJornada(operadorCodigo = codigo)
        } catch (_: Exception) {
        }
    }

    suspend fun sucursalPorId(id: Int): Sucursal? = sucursalDao.obtenerPorId(id)

    suspend fun jornadaGuardada(codigo: String): Jornada? = jornadaDao.obtenerJornada(codigo)

    suspend fun iniciar(
        operadorCodigo: String,
        sucursalId: Int,
        turno: Turno,
        context: Context? = null
    ) {
        jornadaDao.guardarJornada(Jornada(operadorCodigo, sucursalId, turno))
        try {
            val api = resolveApi(context)
            api?.iniciarJornada(
                JornadaRequestDto(
                    operadorCodigo = operadorCodigo,
                    sucursalId = sucursalId.toLong(),
                    turno = turno.name
                )
            )
        } catch (_: Exception) {
        }
    }

    // datos de prueba
    suspend fun datitosSurcursal() {
        if (sucursalDao.contarSucursal() == 0) {
            sucursalDao.agregarSucursal(
                listOf(
                    Sucursal(1, "Bodega Central Pudahuel", "Sector Industrial Poniente"),
                    Sucursal(2, "Sucursal Santiago Centro", "Av. L.B. O'Higgins"),
                    Sucursal(3, "Sucursal Viña del Mar", "Mall Fondito-Marino Poniente"),
                    Sucursal(4, "Sucursal Concepción", "Av. ejemplo123")
                )
            )
            // las jornadas se siembran después de las sucursales y solo la primera vez
            MockData.jornadasIniciales.forEach { jornadaDao.guardarJornada(it) }
        }
    }
}