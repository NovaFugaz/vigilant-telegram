package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SeriePuntoDto(
    @SerializedName("fecha") val fecha: String?,
    @SerializedName("valor") val valor: Double?
)

data class IndicadorFinancieroDto(
    @SerializedName("version") val version: String? = null,
    @SerializedName("autor") val autor: String? = null,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("unidad_medida") val unidadMedida: String? = null,
    @SerializedName("serie") val serie: List<SeriePuntoDto>? = null
)
