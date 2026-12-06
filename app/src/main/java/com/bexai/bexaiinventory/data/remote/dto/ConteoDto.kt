package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ConteoFisicoRequestDto(
    @SerializedName("sku") val sku: String,
    @SerializedName("conteoFisico") val conteoFisico: Int,
    @SerializedName("stockTeorico") val stockTeorico: Int,
    @SerializedName("operadorCodigo") val operadorCodigo: String = "",
    @SerializedName("pasillo") val pasillo: String = "",
    @SerializedName("motivo") val motivo: String = "",
    @SerializedName("sucursalId") val sucursalId: Long = 1L
)

data class ConteoFisicoResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("sku") val sku: String?,
    @SerializedName("conteoFisico") val conteoFisico: Int?,
    @SerializedName("stockTeorico") val stockTeorico: Int?,
    @SerializedName("diferencia") val diferencia: Int?,
    @SerializedName("operadorCodigo") val operadorCodigo: String?,
    @SerializedName("pasillo") val pasillo: String?,
    @SerializedName("motivo") val motivo: String?,
    @SerializedName("fechaIso") val fechaIso: String?,
    @SerializedName("sucursalId") val sucursalId: Long?
)
