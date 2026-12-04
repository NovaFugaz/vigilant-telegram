package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.BalanceAnioVsMesDto
import com.bexai.bexaiinventory.data.remote.dto.CapacidadCentroDto
import com.bexai.bexaiinventory.data.remote.dto.ReporteGerencialSummaryDto
import com.bexai.bexaiinventory.data.remote.dto.ReporteItemTiendaDto
import retrofit2.Response
import retrofit2.http.GET

interface ReporteApiService {

    @GET("api/report/reportes/gerencial/summary")
    suspend fun getSummary(): Response<ReporteGerencialSummaryDto>

    @GET("api/report/reportes/gerencial/capacidad-centros")
    suspend fun getCapacidadCentros(): Response<List<CapacidadCentroDto>>

    @GET("api/report/reportes/gerencial/tiendas")
    suspend fun getTiendas(): Response<List<ReporteItemTiendaDto>>

    @GET("api/report/reportes/gerencial/balance")
    suspend fun getBalance(): Response<BalanceAnioVsMesDto>
}
