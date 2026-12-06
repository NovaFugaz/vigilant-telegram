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
    @SerializedName("mermaValorizadaMes") val mermaValorizadaMes: Double? = 0.0,
    @SerializedName("capacidadRedTotales") val capacidadRedTotales: Long? = 5000L,
    @SerializedName("porcentajeOcupacionRed") val porcentajeOcupacionRed: Double? = 82.0,
    @SerializedName("porcentajeCuadratura") val porcentajeCuadratura: Double? = 98.4,
    @SerializedName("variacionCuadratura") val variacionCuadratura: Double? = 0.6,
    @SerializedName("metaCuadratura") val metaCuadratura: Double? = 99.0
)

data class CapacidadCentroDto(
    @SerializedName("sucursalId") val sucursalId: Long? = 1,
    @SerializedName(value = "nombreSucursal", alternate = ["nombre"]) val nombreSucursal: String? = "",
    @SerializedName("ciudad") val ciudad: String? = "",
    @SerializedName("region") val region: String? = "",
    @SerializedName("skusDistintos") val skusDistintos: Int? = 0,
    @SerializedName(value = "unidadesAlmacenadas", alternate = ["ocupado"]) val unidadesAlmacenadas: Long? = 0,
    @SerializedName("ubicacionesOcupadas") val ubicacionesOcupadas: Long? = 0,
    @SerializedName(value = "capacidadMaximaUnidades", alternate = ["capacidadTotal"]) val capacidadMaximaUnidades: Long? = 0,
    @SerializedName(value = "porcentajeOcupacion", alternate = ["porcentaje"]) val porcentajeOcupacion: Double? = 0.0,
    @SerializedName("estado") val estado: String? = ""
) {
    val nombre: String? get() = nombreSucursal
    val ocupado: Int? get() = unidadesAlmacenadas?.toInt()
    val capacidadTotal: Int? get() = capacidadMaximaUnidades?.toInt()
    val porcentaje: Int? get() = porcentajeOcupacion?.toInt()
}

data class ReporteItemTiendaDto(
    @SerializedName("sucursalId") val sucursalId: Long? = 1,
    @SerializedName(value = "nombreSucursal", alternate = ["nombreTienda"]) val nombreSucursal: String? = "",
    @SerializedName("ciudad") val ciudad: String? = "",
    @SerializedName("region") val region: String? = "",
    @SerializedName("skusRegistrados") val skusRegistrados: Int? = 0,
    @SerializedName(value = "unidadesTotales", alternate = ["unidadesStock"]) val unidadesTotales: Long? = 0,
    @SerializedName(value = "valorInventario", alternate = ["valorStock"]) val valorInventario: Double? = 0.0,
    @SerializedName(value = "skusEnQuiebre", alternate = ["quiebresCount"]) val skusEnQuiebre: Int? = 0,
    @SerializedName("skusBajoMinimo") val skusBajoMinimo: Int? = 0,
    @SerializedName("solicitudesPendientes") val solicitudesPendientes: Int? = 0,
    @SerializedName(value = "mermaValorizadaMes", alternate = ["valorMermas"]) val mermaValorizadaMes: Double? = 0.0,
    @SerializedName("cantidadMermas") val cantidadMermas: Int? = 0,
    @SerializedName("porcentajeDescalce") val porcentajeDescalce: Double? = 0.0,
    @SerializedName("montoDescalce") val montoDescalce: Double? = 0.0
) {
    val nombreTienda: String? get() = nombreSucursal
    val valorStock: Double? get() = valorInventario
    val unidadesStock: Int? get() = unidadesTotales?.toInt()
    val valorMermas: Double? get() = mermaValorizadaMes
    val quiebresCount: Int? get() = skusEnQuiebre
}

data class BalanceAnioVsMesDto(
    @SerializedName("anio") val anio: Int? = 0,
    @SerializedName("mes") val mes: Int? = 0,
    @SerializedName("nombreMes") val nombreMes: String? = "",
    @SerializedName("conteosAnio") val conteosAnio: Int? = 0,
    @SerializedName("conteosMes") val conteosMes: Int? = 0,
    @SerializedName("mermaUnidadesAnio") val mermaUnidadesAnio: Long? = 0,
    @SerializedName("mermaUnidadesMes") val mermaUnidadesMes: Long? = 0,
    @SerializedName(value = "mermaValorizadaAnio", alternate = ["anioActualValorStock"]) val mermaValorizadaAnio: Double? = 0.0,
    @SerializedName(value = "mermaValorizadaMes", alternate = ["mesActualValorStock"]) val mermaValorizadaMes: Double? = 0.0,
    @SerializedName("alertasAnio") val alertasAnio: Int? = 0,
    @SerializedName("alertasMes") val alertasMes: Int? = 0,
    @SerializedName("solicitudesAnio") val solicitudesAnio: Int? = 0,
    @SerializedName("solicitudesMes") val solicitudesMes: Int? = 0,
    @SerializedName(value = "porcentajeMermaMesSobreAnio", alternate = ["variacionMesPorcentaje"]) val porcentajeMermaMesSobreAnio: Double? = 0.0,
    @SerializedName("mesAnteriorValorStock") val mesAnteriorValorStock: Double? = 0.0,
    @SerializedName("variacionAnioPorcentaje") val variacionAnioPorcentaje: Double? = 0.0
) {
    val mesActualValorStock: Double? get() = mermaValorizadaMes
    val anioActualValorStock: Double? get() = mermaValorizadaAnio
    val variacionMesPorcentaje: Double? get() = porcentajeMermaMesSobreAnio
}

