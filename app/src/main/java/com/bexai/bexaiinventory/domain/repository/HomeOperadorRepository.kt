package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.MetricasJornada
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HomeOperadorRepository(
    private val metricasDao: MetricasJornadaDao,
    private val tareaDao: TareaDao
) {

    fun metricas(codigo: String): Flow<MetricasJornada> {
        return metricasDao.obtener(codigo).map { entity ->
            entity?.toDomain() ?: MetricasJornada()
        }
    }

    // Escucha las tareas usando el obtenerPorOperador
    fun tareas(codigo: String): Flow<List<Tarea>> {
        return tareaDao.obtenerPorOperador(codigo).map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun datosP(codigo: String) {
        if (metricasDao.contar(codigo) == 0) {
            metricasDao.guardar(MockData.metricasIniciales(codigo))

            val tareasSeed = MockData.tareasIniciales(codigo)
            if (tareasSeed.isNotEmpty()) tareaDao.insertar(tareasSeed)
        }
    }

    suspend fun completar(id: Int) = tareaDao.completar(id)
    suspend fun inicar(id: Int) = tareaDao.marcarEnCurso(id)
    suspend fun eliminar(id: Int) = tareaDao.eliminar(id)

    suspend fun agregar(
        codigo: String,
        titulo: String,
        detalle: String,
        accion: AccionTarea,
        tipo: TipoTarea,
        pasillo: String? = null
    ) = tareaDao.insertarUna(
        TareaEntity(
            operadorCodigo = codigo, titulo = titulo, detalle = detalle, accion = accion, tipo = tipo, pasillo = pasillo
        )
    )

    // esta es la que simula que el operador sincroniza y recibe tareas nuevas:
    // primero las que mandó el encargado por alerta, y luego las de MockData
    suspend fun refrescar(codigo: String): Int {
        tareaDao.eliminarCompletadas(codigo)

        val deAlertas = tareaDao.entregarPendientes(codigo)

        val pendientes = tareaDao.titulosPendientes(codigo).toSet()
        val nuevas = MockData.tareasIniciales(codigo).filter { it.titulo !in pendientes }

        if (nuevas.isNotEmpty()) tareaDao.insertar(nuevas)
        return deAlertas + nuevas.size
    }
}
