package com.bexai.bexaiinventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solicitudes_recuperacion")
data class SolicitudRecuperacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val operadorCodigo: String,
    val nombreOperador: String,
    val mensaje: String,
    val fechaHora: String,
    val atendida: Boolean = false,
    val nuevoPinGenerado: String? = null
)
