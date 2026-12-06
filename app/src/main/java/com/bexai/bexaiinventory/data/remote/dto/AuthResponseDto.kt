package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthResponseDto(
    @SerializedName("token") val token: String?,
    @SerializedName("tipo") val tipo: String? = "Bearer",
    @SerializedName("codigo") val codigo: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("pNombre") val pNombre: String?,
    @SerializedName("apPaterno") val apPaterno: String?,
    @SerializedName("rol") val rol: String?,
    @SerializedName("sucursalId") val sucursalId: Long?,
    @SerializedName("turno") val turno: String?,
    @SerializedName("sucursalNombre") val sucursalNombre: String? = null,
    @SerializedName("nombreCompleto") val nombreCompleto: String? = null,
    @SerializedName("activo") val activo: Boolean? = true
)

