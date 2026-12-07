package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AlertaRequestDto(
    @SerializedName("tituloAlerta") val tituloAlerta: String,
    @SerializedName("sku") val sku: String,
    @SerializedName("ean13") val ean13: String,
    @SerializedName("nombreProducto") val nombreProducto: String,
    @SerializedName("stockActual") val stockActual: Int,
    @SerializedName("stockRequerido") val stockRequerido: Int,
    @SerializedName("ubicacionNombre") val ubicacionNombre: String,
    @SerializedName("severidad") val severidad: String
)

data class AlertaResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("tituloAlerta") val tituloAlerta: String?,
    @SerializedName("sku") val sku: String?,
    @SerializedName("ean13") val ean13: String?,
    @SerializedName("nombreProducto") val nombreProducto: String?,
    @SerializedName("stockActual") val stockActual: Int?,
    @SerializedName("stockRequerido") val stockRequerido: Int?,
    @SerializedName("ubicacionNombre") val ubicacionNombre: String?,
    @SerializedName("severidad") val severidad: String?,
    @SerializedName("atendida") val atendida: Boolean? = false,
    @SerializedName("fechaIso") val fechaIso: String? = null,
    @SerializedName("horaIso") val horaIso: String? = null
)
