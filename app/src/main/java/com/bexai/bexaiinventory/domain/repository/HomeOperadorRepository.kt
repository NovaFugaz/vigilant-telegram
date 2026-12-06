package com.bexai.bexaiinventory.domain.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.MetricasJornada
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HomeOperadorRepository(
    private val metricasDao: MetricasJornadaDao,
    private val tareaDao: TareaDao,
    private var api: InventoryApiService? = null
) {

    private fun resolveApi(context: Context?): InventoryApiService? {
        if (api != null) return api
        if (context != null) {
            return try {
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    RepositoryEntryPoint::class.java
                ).inventoryApiService().also { api = it }
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun metricas(codigo: String): Flow<MetricasJornada> {
        return metricasDao.obtener(codigo).map { entity ->
            entity?.toDomain() ?: MetricasJornada()
        }
    }

    fun tareas(codigo: String): Flow<List<Tarea>> {
        return tareaDao.obtenerPorOperador(codigo).map { lista ->
            lista.map { it.toDomain() }
        }
    }

    suspend fun sincronizarMetricas(codigo: String, context: Context?): Boolean {
        val servicio = resolveApi(context) ?: return false
        return try {
            val res = servicio.obtenerMetricasJornada(codigo)
            val m = res.body()
            if (res.isSuccessful && m != null) {
                metricasDao.guardar(
                    MetricasJornadaEntity(
                        operadorCodigo = codigo,
                        contados = m.contados ?: 0,
                        revision = m.revision ?: 0,
                        incongruencia = m.incongruencia ?: 0,
                        pasillosOk = m.pasillosOk ?: 0,
                        pasillosTotal = m.pasillosTotal ?: 0
                    )
                )
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarTareas(codigo: String, context: Context?): Int? {
        val servicio = resolveApi(context) ?: return null
        return try {
            val res = servicio.listarTareas(codigo)
            val body = res.body()
            if (!res.isSuccessful || body == null) return null

            val pendientes = body.filter { !it.completada }
            tareaDao.eliminarRemotasObsoletas(codigo, pendientes.map { it.id })

            var nuevas = 0
            pendientes.forEach { dto ->
                val idLocal = tareaDao.idLocalDeRemota(dto.id)
                if (idLocal == null) {
                    tareaDao.insertarUna(
                        TareaEntity(
                            operadorCodigo = codigo,
                            titulo = dto.titulo.orEmpty(),
                            detalle = dto.detalle.orEmpty(),
                            accion = runCatching { AccionTarea.valueOf(dto.accion.orEmpty()) }
                                .getOrDefault(AccionTarea.INICIAR),
                            tipo = runCatching { TipoTarea.valueOf(dto.tipo.orEmpty()) }
                                .getOrDefault(TipoTarea.CONTEO),
                            pasillo = dto.pasillo,
                            remoteId = dto.id
                        )
                    )
                    nuevas++
                } else {
                    tareaDao.actualizarDesdeRemota(idLocal, dto.titulo.orEmpty(), dto.detalle.orEmpty(), dto.pasillo)
                }
            }
            nuevas
        } catch (_: Exception) {
            null
        }
    }

    suspend fun datosP(codigo: String, context: Context? = null) {
        val metricasOk = sincronizarMetricas(codigo, context)
        val tareasOk = sincronizarTareas(codigo, context) != null

        if (!metricasOk && metricasDao.contar(codigo) == 0) {
            metricasDao.guardar(MockData.metricasIniciales(codigo))
        }
        if (!tareasOk && tareaDao.contar(codigo) == 0) {
            val seed = MockData.tareasIniciales(codigo)
            if (seed.isNotEmpty()) tareaDao.insertar(seed)
        }
    }

    suspend fun completar(id: Int, context: Context? = null) {
        val remoteId = tareaDao.remoteIdDe(id)
        tareaDao.completar(id)
        if (remoteId != null) {
            try { resolveApi(context)?.completarTarea(remoteId) } catch (_: Exception) { }
        }
    }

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

    suspend fun refrescar(codigo: String, context: Context? = null): Int {
        tareaDao.eliminarCompletadas(codigo)

        val deAlertas = tareaDao.entregarPendientes(codigo)

        sincronizarMetricas(codigo, context)
        val nuevasApi = sincronizarTareas(codigo, context)
        if (nuevasApi != null) return deAlertas + nuevasApi

        val pendientes = tareaDao.titulosPendientes(codigo).toSet()
        val nuevas = MockData.tareasIniciales(codigo).filter { it.titulo !in pendientes }
        if (nuevas.isNotEmpty()) tareaDao.insertar(nuevas)
        return deAlertas + nuevas.size
    }
}