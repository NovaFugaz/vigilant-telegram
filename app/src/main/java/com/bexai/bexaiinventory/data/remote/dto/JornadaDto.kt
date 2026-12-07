package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JornadaRequestDto(
    @SerializedName("operadorCodigo") val operadorCodigo: String,
    @SerializedName("sucursalId") val sucursalId: Long,
    @SerializedName("turno") val turno: String
)

data class JornadaResponseDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("operadorCodigo") val operadorCodigo: String? = null,
    @SerializedName("sucursalId") val sucursalId: Long? = null,
    @SerializedName("turno") val turno: String? = null,
    @SerializedName("activa") val activa: Boolean? = null
)
