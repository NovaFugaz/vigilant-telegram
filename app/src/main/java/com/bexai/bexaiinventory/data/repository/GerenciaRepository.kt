package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.ReporteApiService
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.BalanceAnioVsMes
import com.bexai.bexaiinventory.domain.model.CapacidadCentro
import com.bexai.bexaiinventory.domain.model.ReporteGerencialSummary
import com.bexai.bexaiinventory.domain.model.ReporteItemTienda
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GerenciaRepository @Inject constructor(
    private val productoDao: ProductoDao? = null,
    private val conteoFisicoDao: ConteoFisicoDao? = null,
    private val alertaDao: AlertaDao? = null,
    private val sucursalDao: SucursalDao? = null,
    private var reporteApiService: ReporteApiService? = null
) {

    private fun resolveApi(context: Context?): ReporteApiService? {
        if (reporteApiService != null) return reporteApiService
        if (context != null) {
            return try {
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    RepositoryEntryPoint::class.java
                ).reporteApiService().also { reporteApiService = it }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun obtenerSummaryGerencial(context: Context? = null): Flow<ReporteGerencialSummary> = flow {
        val api = resolveApi(context)
        if (api != null) {
            try {
                val res = api.getSummary()
                if (res.isSuccessful && res.body() != null) {
                    val dto = res.body()!!
                    val summary = ReporteGerencialSummary(
                        valorStockTotal = dto.valorInventarioTotal ?: 0.0,
                        capacidadStockUnidades = (dto.unidadesTotales ?: 0L).toInt(),
                        unidadesRedTotales = (dto.unidadesTotales ?: 0L).toInt(),
                        capacidadRedTotales = 5000,
                        sucursalesActivas = dto.totalSucursales ?: 0,
                        porcentajeOcupacionRed = 82,
                        porcentajeCuadratura = 98.4,
                        variacionCuadratura = +0.6,
                        metaCuadratura = 99.0,
                        alertasCriticasCount = dto.alertasCriticas ?: 0,
                        alertasQuiebresCount = dto.skusEnQuiebre ?: 0
                    )
                    emit(summary)
                    return@flow
                }
            } catch (_: Exception) {
            }
        }
        emit(MockData.summaryGerencialInicial)
    }

    fun obtenerCapacidadCentros(context: Context? = null): Flow<List<CapacidadCentro>> = flow {
        val api = resolveApi(context)
        if (api != null) {
            try {
                val res = api.getCapacidadCentros()
                if (res.isSuccessful && res.body() != null) {
                    val list = res.body()!!.mapIndexed { index, dto ->
                        CapacidadCentro(
                            id = dto.sucursalId?.toInt() ?: (index + 1),
                            nombre = dto.nombre ?: "Sucursal ${index + 1}",
                            ocupado = dto.ocupado ?: 0,
                            capacidadTotal = dto.capacidadTotal ?: 100,
                            porcentaje = dto.porcentaje ?: 0,
                            colorEstadoHex = "#4CAF50"
                        )
                    }
                    if (list.isNotEmpty()) {
                        emit(list)
                        return@flow
                    }
                }
            } catch (_: Exception) {
            }
        }
        emit(MockData.capacidadesCentrosIniciales)
    }

    fun obtenerReporteTiendas(context: Context? = null): Flow<List<ReporteItemTienda>> = flow {
        val api = resolveApi(context)
        if (api != null) {
            try {
                val res = api.getTiendas()
                if (res.isSuccessful && res.body() != null) {
                    val list = res.body()!!.mapIndexed { index, dto ->
                        ReporteItemTienda(
                            sucursalId = dto.sucursalId?.toInt() ?: (index + 1),
                            nombreTienda = dto.nombreTienda ?: "Tienda ${index + 1}",
                            valorStock = dto.valorStock ?: 0.0,
                            unidadesStock = dto.unidadesStock ?: 0,
                            valorMermas = dto.valorMermas ?: 0.0,
                            cantidadMermas = dto.cantidadMermas ?: 0,
                            porcentajeDescalce = dto.porcentajeDescalce ?: 0.0,
                            montoDescalce = dto.montoDescalce ?: 0.0,
                            quiebresCount = dto.quiebresCount ?: 0
                        )
                    }
                    if (list.isNotEmpty()) {
                        emit(list)
                        return@flow
                    }
                }
            } catch (_: Exception) {
            }
        }
        emit(MockData.reporteTiendasIniciales)
    }

    fun obtenerBalanceAnioVsMes(context: Context? = null): Flow<BalanceAnioVsMes> = flow {
        val api = resolveApi(context)
        if (api != null) {
            try {
                val res = api.getBalance()
                if (res.isSuccessful && res.body() != null) {
                    val dto = res.body()!!
                    val balance = BalanceAnioVsMes(
                        mesActualValorStock = dto.mesActualValorStock ?: 0.0,
                        mesAnteriorValorStock = dto.mesAnteriorValorStock ?: 0.0,
                        anioActualValorStock = dto.anioActualValorStock ?: 0.0,
                        variacionMesPorcentaje = dto.variacionMesPorcentaje ?: 0.0,
                        variacionAnioPorcentaje = dto.variacionAnioPorcentaje ?: 0.0
                    )
                    emit(balance)
                    return@flow
                }
            } catch (_: Exception) {
            }
        }
        emit(MockData.balanceAnioVsMesInicial)
    }
}
