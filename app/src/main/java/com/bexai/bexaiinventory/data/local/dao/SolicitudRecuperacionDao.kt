package com.bexai.bexaiinventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bexai.bexaiinventory.data.local.entity.SolicitudRecuperacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudRecuperacionDao {

    @Query("SELECT * FROM solicitudes_recuperacion ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<SolicitudRecuperacionEntity>>

    @Query("SELECT * FROM solicitudes_recuperacion WHERE atendida = 0 ORDER BY id DESC")
    fun obtenerPendientes(): Flow<List<SolicitudRecuperacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(solicitud: SolicitudRecuperacionEntity): Long

    @Query("UPDATE solicitudes_recuperacion SET atendida = 1, nuevoPinGenerado = :nuevoPin WHERE id = :id")
    suspend fun resolverSolicitud(id: Long, nuevoPin: String)

    @Query("DELETE FROM solicitudes_recuperacion WHERE id = :id")
    suspend fun eliminar(id: Long)
}
