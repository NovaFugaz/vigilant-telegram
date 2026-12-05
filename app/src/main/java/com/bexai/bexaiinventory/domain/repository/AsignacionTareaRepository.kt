package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.TipoTarea

class AsignacionTareaRepository(
    private val tareaDao: TareaDao,
    private val operadorDao: OperadorDao,
    private val homeRepo: HomeOperadorRepository
) {
    suspend fun asignarPorAlerta(alerta: AlertaEntity, pasillo: String?, sucursalId: Int): Operador? {
        val esQuiebre = alerta.stockActual == 0
        val titulo = "Verificar ${if (esQuiebre) "quiebre" else "stock crítico"}: ${alerta.nombreProducto}"

        if (tareaDao.contarPendientesPorTitulo(titulo) > 0) return null

        val candidatos = operadorDao.terrenoDeSucursal(sucursalId)
        candidatos.forEach { homeRepo.datosP(it.codigo) }

        val elegido = candidatos
            .map { it to tareaDao.contarPendientes(it.codigo) }
            .minWithOrNull(compareBy<Pair<Operador, Int>>({ it.second }, { it.first.codigo }))
            ?.first ?: return null

        val ubicacion = pasillo?.let { "Pasillo $it · " }.orEmpty()
        tareaDao.insertarUna(
            TareaEntity(
                operadorCodigo = elegido.codigo,
                titulo = titulo,
                detalle = "${ubicacion}Sistema: ${alerta.stockActual} u. / Mín: ${alerta.stockRequerido} u.",
                accion = AccionTarea.REVISAR,
                tipo = TipoTarea.RECONTEO,
                pasillo = pasillo,
                alertaId = alerta.id,
                entregada = false   // llega cuando el operador sincroniza
            )
        )
        return elegido
    }
}