package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.remote.api.IndicadoresApiService
import com.bexai.bexaiinventory.data.remote.dto.IndicadorFinancieroDto
import com.bexai.bexaiinventory.domain.model.IndicadorFinanciero
import com.bexai.bexaiinventory.domain.model.IndicadoresEconomicosState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IndicadoresRepository @Inject constructor(
    private val apiService: IndicadoresApiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend fun obtenerIndicadores(): IndicadoresEconomicosState = withContext(ioDispatcher) {
        val dolarRes = runCatching { apiService.getDolar() }.getOrNull()
        val ufRes = runCatching { apiService.getUf() }.getOrNull()

        val dolarModel = if (dolarRes?.isSuccessful == true) mapDtoToDomain(dolarRes.body(), "dolar", "Dólar Observado") else null
        val ufModel = if (ufRes?.isSuccessful == true) mapDtoToDomain(ufRes.body(), "uf", "Unidad de Fomento (UF)") else null

        IndicadoresEconomicosState(
            dolar = dolarModel ?: fallbackDolar(),
            uf = ufModel ?: fallbackUf(),
            cargando = false,
            error = if (dolarModel == null && ufModel == null) "Respuesta remota no disponible" else null
        )
    }

    private fun mapDtoToDomain(dto: IndicadorFinancieroDto?, codigoDef: String, nombreDef: String): IndicadorFinanciero? {
        if (dto == null) return null
        val ultimoPunto = dto.serie?.firstOrNull() ?: return null
        val valor = ultimoPunto.valor ?: return null
        val fecha = ultimoPunto.fecha ?: "Hoy"

        return IndicadorFinanciero(
            codigo = dto.codigo ?: codigoDef,
            nombre = dto.nombre ?: nombreDef,
            valorActual = valor,
            fecha = fecha
        )
    }

    private fun fallbackDolar() = IndicadorFinanciero("dolar", "Dólar Observado", 995.50, "Referencial")
    private fun fallbackUf() = IndicadorFinanciero("uf", "Unidad de Fomento (UF)", 41350.00, "Referencial")
}
