package com.bexai.bexaiinventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bexai.bexaiinventory.data.local.entity.Operador
@Dao
interface OperadorDao {

    @Query("SELECT * FROM operadores WHERE codigo = :codigo LIMIT 1")
    suspend fun findByCode(codigo: String): Operador?

    // candidatos a recibir una tarea de alerta
    @Query("SELECT * FROM operadores WHERE sucursalId = :sucursalId AND rol = 'TERRENO' ORDER BY codigo")
    suspend fun terrenoDeSucursal(sucursalId: Int): List<Operador>

    @Query("SELECT COUNT(*) FROM operadores")
    suspend fun contar(): Int

    @Query("SELECT * FROM operadores ORDER BY codigo")
    fun obtenerTodos(): kotlinx.coroutines.flow.Flow<List<Operador>>

    @Query("UPDATE operadores SET nombre = :nombre, pin = :pin WHERE codigo = :codigo")
    suspend fun actualizarPerfil(codigo: String, nombre: String, pin: String)

    @Query("UPDATE operadores SET pin = :nuevoPin WHERE codigo = :codigo")
    suspend fun actualizarPin(codigo: String, nuevoPin: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun agregarOperador(operador: Operador)
}