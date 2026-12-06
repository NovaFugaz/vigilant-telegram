package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SolicitudRequestDto(
    @SerializedName("sku") val sku: String,
    @SerializedName("nombreProducto") val nombreProducto: String,
    @SerializedName("cantidad") val cantidad: Int,
    @SerializedName("destino") val destino: String,
    @SerializedName("prioridad") val prioridad: String,
    @SerializedName("observacion") val observacion: String,
    @SerializedName("sucursalId") val sucursalId: Long = 1L
)

data class SolicitudResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("sku") val sku: String?,
    @SerializedName("nombreProducto") val nombreProducto: String?,
    @SerializedName("cantidad") val cantidad: Int?,
    @SerializedName("destino") val destino: String?,
    @SerializedName("prioridad") val prioridad: String?,
    @SerializedName("observacion") val observacion: String?,
    @SerializedName("estado") val estado: String?,
    @SerializedName("fechaIso") val fechaIso: String?,
    @SerializedName("sucursalId") val sucursalId: Long?
)

data class EstadoRequestDto(
    @SerializedName("estado") val estado: String
)
