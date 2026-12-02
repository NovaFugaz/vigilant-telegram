package com.bexai.bexaiinventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {

    @Query("SELECT * FROM tareas WHERE operadorCodigo = :codigo AND completada = 0 ORDER BY id")
    fun obtenerPorOperador(codigo: String): Flow<List<TareaEntity>>

    @Query("SELECT COUNT(*) FROM tareas WHERE operadorCodigo = :codigo")
    suspend fun contar(codigo: String): Int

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
}