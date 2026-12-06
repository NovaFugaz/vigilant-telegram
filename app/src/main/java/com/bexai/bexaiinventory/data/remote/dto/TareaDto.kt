package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TareaDto(
    @SerializedName("id") val id: Long,
    @SerializedName("operadorCodigo") val operadorCodigo: String?,
    @SerializedName("titulo") val titulo: String?,
    @SerializedName("detalle") val detalle: String?,
    @SerializedName("accion") val accion: String?,
    @SerializedName("tipo") val tipo: String?,
    @SerializedName("sucursalId") val sucursalId: Long?,
    @SerializedName("pasillo") val pasillo: String?,
    @SerializedName("completada") val completada: Boolean = false
)

data class MetricasJornadaDto(
    @SerializedName("contados") val contados: Int?,
    @SerializedName("revision") val revision: Int?,
    @SerializedName("incongruencia") val incongruencia: Int?,
    @SerializedName("pasillosOk") val pasillosOk: Int?,
    @SerializedName("pasillosTotal") val pasillosTotal: Int?
)