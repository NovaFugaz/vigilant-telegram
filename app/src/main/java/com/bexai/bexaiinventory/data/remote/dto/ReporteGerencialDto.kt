package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReporteGerencialSummaryDto(
    @SerializedName("totalSucursales") val totalSucursales: Int? = 0,
    @SerializedName("totalProductosActivos") val totalProductosActivos: Int? = 0,
    @SerializedName("unidadesTotales") val unidadesTotales: Long? = 0,
    @SerializedName("valorInventarioTotal") val valorInventarioTotal: Double? = 0.0,
    @SerializedName("skusEnQuiebre") val skusEnQuiebre: Int? = 0,
    @SerializedName("skusBajoMinimo") val skusBajoMinimo: Int? = 0,
    @SerializedName("alertasActivas") val alertasActivas: Int? = 0,
    @SerializedName("alertasCriticas") val alertasCriticas: Int? = 0,
    @SerializedName("solicitudesPendientes") val solicitudesPendientes: Int? = 0,
    @SerializedName("solicitudesUrgentes") val solicitudesUrgentes: Int? = 0,
    @SerializedName("mermaValorizadaMes") val mermaValorizadaMes: Double? = 0.0
)

data class CapacidadCentroDto(
    @SerializedName("sucursalId") val sucursalId: Long? = 1,
    @SerializedName("nombre") val nombre: String? = "",
    @SerializedName("ocupado") val ocupado: Int? = 0,
    @SerializedName("capacidadTotal") val capacidadTotal: Int? = 0,
    @SerializedName("porcentaje") val porcentaje: Int? = 0
)

data class ReporteItemTiendaDto(
    @SerializedName("sucursalId") val sucursalId: Long? = 1,
    @SerializedName("nombreTienda") val nombreTienda: String? = "",
    @SerializedName("valorStock") val valorStock: Double? = 0.0,
    @SerializedName("unidadesStock") val unidadesStock: Int? = 0,
    @SerializedName("valorMermas") val valorMermas: Double? = 0.0,
    @SerializedName("cantidadMermas") val cantidadMermas: Int? = 0,
    @SerializedName("porcentajeDescalce") val porcentajeDescalce: Double? = 0.0,
    @SerializedName("montoDescalce") val montoDescalce: Double? = 0.0,
    @SerializedName("quiebresCount") val quiebresCount: Int? = 0
)

data class BalanceAnioVsMesDto(
    @SerializedName("mesActualValorStock") val mesActualValorStock: Double? = 0.0,
    @SerializedName("mesAnteriorValorStock") val mesAnteriorValorStock: Double? = 0.0,
    @SerializedName("anioActualValorStock") val anioActualValorStock: Double? = 0.0,
    @SerializedName("variacionMesPorcentaje") val variacionMesPorcentaje: Double? = 0.0,
    @SerializedName("variacionAnioPorcentaje") val variacionAnioPorcentaje: Double? = 0.0
)
