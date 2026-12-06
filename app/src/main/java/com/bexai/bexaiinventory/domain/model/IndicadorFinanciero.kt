package com.bexai.bexaiinventory.domain.model

data class IndicadorFinanciero(
    val codigo: String,
    val nombre: String,
    val valorActual: Double,
    val fecha: String
)

data class IndicadoresEconomicosState(
    val dolar: IndicadorFinanciero? = null,
    val uf: IndicadorFinanciero? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
