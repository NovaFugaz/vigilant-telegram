package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PerfilUpdateRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("pin") val pin: String? = null
)

data class OperadorResponseDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("pNombre") val pNombre: String? = null,
    @SerializedName("apPaterno") val apPaterno: String? = null,
    @SerializedName("apMaterno") val apMaterno: String? = null,
    @SerializedName("rol") val rol: String? = null,
    @SerializedName("sucursalId") val sucursalId: Long? = null,
    @SerializedName("turno") val turno: String? = null,
    @SerializedName("activo") val activo: Boolean? = true
)

data class OperadorCreateRequestDto(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("pin") val pin: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("sucursalId") val sucursalId: Long,
    @SerializedName("turno") val turno: String
)

data class SolicitudRecuperacionRequestDto(
    @SerializedName("operadorCodigo") val operadorCodigo: String,
    @SerializedName("nombreOperador") val nombreOperador: String,
    @SerializedName("mensaje") val mensaje: String
)

data class SolicitudRecuperacionResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("operadorCodigo") val operadorCodigo: String? = null,
    @SerializedName("nombreOperador") val nombreOperador: String? = null,
    @SerializedName("mensaje") val mensaje: String? = null,
    @SerializedName("fechaHora") val fechaHora: String? = null,
    @SerializedName("atendida") val atendida: Boolean? = false,
    @SerializedName("nuevoPinGenerado") val nuevoPinGenerado: String? = null
)

data class PinResetRequestDto(
    @SerializedName("nuevoPin") val nuevoPin: String
)
