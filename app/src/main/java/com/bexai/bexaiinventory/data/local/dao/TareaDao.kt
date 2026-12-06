package com.bexai.bexaiinventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao
{
    // las alertas aparecen cuando el operador sincroniza
    @Query("SELECT * FROM tareas WHERE operadorCodigo = :codigo AND completada = 0 AND entregada = 1 ORDER BY id")
    fun obtenerPorOperador(codigo: String): Flow<List<TareaEntity>>

    @Query("SELECT COUNT(*) FROM tareas WHERE operadorCodigo = :codigo")
    suspend fun contar(codigo: String): Int

    // 2 alertas seguidas no van a la misma persona
    @Query("SELECT COUNT(*) FROM tareas WHERE operadorCodigo = :codigo AND completada = 0")
    suspend fun contarPendientes(codigo: String): Int

    @Query("SELECT COUNT(*) FROM tareas WHERE titulo = :titulo AND completada = 0")
    suspend fun contarPendientesPorTitulo(titulo: String): Int

    @Query("UPDATE tareas SET entregada = 1 WHERE operadorCodigo = :codigo AND entregada = 0")
    suspend fun entregarPendientes(codigo: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(tareas: List<TareaEntity>)

    // tareas
    @Insert
    suspend fun insertarUna(tareaDao: TareaEntity)

    @Query("UPDATE tareas SET completada = 1 WHERE id = :id")
    suspend fun completar(id: Int)

    @Query("UPDATE tareas SET accion = 'CONTINUAR' WHERE id = :id AND accion = 'INICIAR'")
    suspend fun marcarEnCurso(id: Int)

    @Query("DELETE FROM tareas WHERE id = :id")
    suspend fun eliminar(id: Int)

    @Query("SELECT titulo FROM tareas WHERE operadorCodigo = :codigo AND completada = 0")
    suspend fun titulosPendientes(codigo: String): List<String>

    @Query("DELETE FROM tareas WHERE operadorCodigo = :codigo AND completada = 1")
    suspend fun eliminarCompletadas(codigo: String)

    @Query("SELECT id FROM tareas WHERE remoteId = :remoteId LIMIT 1")
    suspend fun idLocalDeRemota(remoteId: Long): Int?

    @Query("SELECT remoteId FROM tareas WHERE id = :id")
    suspend fun remoteIdDe(id: Int): Long?

    @Query("UPDATE tareas SET titulo = :titulo, detalle = :detalle, pasillo = :pasillo WHERE id = :id AND completada = 0")
    suspend fun actualizarDesdeRemota(id: Int, titulo: String, detalle: String, pasillo: String?)

    @Query("DELETE FROM tareas WHERE operadorCodigo = :codigo AND remoteId IS NOT NULL AND completada = 0 AND remoteId NOT IN (:vigentes)")
    suspend fun eliminarRemotasObsoletas(codigo: String, vigentes: List<Long>)
}