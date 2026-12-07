package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProductoDto(
    @SerializedName("sku") val sku: String,
    @SerializedName("ean13") val ean13: String? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("descripcion") val descripcion: String? = null,
    @SerializedName("unidadMedida") val unidadMedida: String? = null,
    @SerializedName("valor") val valor: Double? = null,
    @SerializedName("stockMinimo") val stockMinimo: Int? = null,
    @SerializedName("activo") val activo: Boolean? = true,
    @SerializedName("sucursalId") val sucursalId: Long? = null,
    @SerializedName("stockTienda") val stockTienda: Int? = null,
    @SerializedName("pasillo") val pasillo: String? = null,
    @SerializedName("estante") val estante: String? = null,
    @SerializedName("nivel") val nivel: String? = null,
    @SerializedName("zona") val zona: String? = null
)

data class ActualizarStockRequestDto(
    @SerializedName("sucursalId") val sucursalId: Int,
    @SerializedName("nuevoStock") val nuevoStock: Int
)
