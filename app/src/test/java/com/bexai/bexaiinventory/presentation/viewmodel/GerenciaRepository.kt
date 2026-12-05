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
import kotlin.coroutines.cancellation.CancellationException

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
        val summary: ReporteGerencialSummary? = try {
            val res = resolveApi(context)?.getSummary()
            val dto = if (res != null && res.isSuccessful) res.body() else null
            dto?.let {
                ReporteGerencialSummary(
                    valorStockTotal = it.valorInventarioTotal ?: 0.0,
                    capacidadStockUnidades = (it.unidadesTotales ?: 0L).toInt(),
                    unidadesRedTotales = (it.unidadesTotales ?: 0L).toInt(),
                    capacidadRedTotales = 5000,
                    sucursalesActivas = it.totalSucursales ?: 0,
                    porcentajeOcupacionRed = 82,
                    porcentajeCuadratura = 98.4,
                    variacionCuadratura = +0.6,
                    metaCuadratura = 99.0,
                    alertasCriticasCount = it.alertasCriticas ?: 0,
                    alertasQuiebresCount = it.skusEnQuiebre ?: 0
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        emit(summary ?: MockData.summaryGerencialInicial)
    }

    fun obtenerCapacidadCentros(context: Context? = null): Flow<List<CapacidadCentro>> = flow {
        val lista: List<CapacidadCentro>? = try {
            val res = resolveApi(context)?.getCapacidadCentros()
            val body = if (res != null && res.isSuccessful) res.body() else null
            body?.mapIndexed { index, dto ->
                CapacidadCentro(
                    id = dto.sucursalId?.toInt() ?: (index + 1),
                    nombre = dto.nombre ?: "Sucursal ${index + 1}",
                    ocupado = dto.ocupado ?: 0,
                    capacidadTotal = dto.capacidadTotal ?: 100,
                    porcentaje = dto.porcentaje ?: 0,
                    colorEstadoHex = "#4CAF50"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        emit(lista?.takeIf { it.isNotEmpty() } ?: MockData.capacidadesCentrosIniciales)
    }

    fun obtenerReporteTiendas(context: Context? = null): Flow<List<ReporteItemTienda>> = flow {
        val lista: List<ReporteItemTienda>? = try {
            val res = resolveApi(context)?.getTiendas()
            val body = if (res != null && res.isSuccessful) res.body() else null
            body?.mapIndexed { index, dto ->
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
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        emit(lista?.takeIf { it.isNotEmpty() } ?: MockData.reporteTiendasIniciales)
    }

    fun obtenerBalanceAnioVsMes(context: Context? = null): Flow<BalanceAnioVsMes> = flow {
        val balance: BalanceAnioVsMes? = try {
            val res = resolveApi(context)?.getBalance()
            val dto = if (res != null && res.isSuccessful) res.body() else null
            dto?.let {
                BalanceAnioVsMes(
                    mesActualValorStock = it.mesActualValorStock ?: 0.0,
                    mesAnteriorValorStock = it.mesAnteriorValorStock ?: 0.0,
                    anioActualValorStock = it.anioActualValorStock ?: 0.0,
                    variacionMesPorcentaje = it.variacionMesPorcentaje ?: 0.0,
                    variacionAnioPorcentaje = it.variacionAnioPorcentaje ?: 0.0
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        emit(balance ?: MockData.balanceAnioVsMesInicial)
    }
}