package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.alertaEntity
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import com.bexai.bexaiinventory.operador
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class AsignacionTareaRepositoryTest {

    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val operadorDao = mockk<OperadorDao>()
    private val homeRepo = mockk<HomeOperadorRepository>(relaxed = true)
    private val repo = AsignacionTareaRepository(tareaDao, operadorDao, homeRepo)

    private val quiebre = alertaEntity(id = "A-1").copy(stockActual = 0, stockRequerido = 5, nombreProducto = "Leche")

    @Test
    fun `asigna al operador con menos tareas pendientes`() = runTest {
        coEvery { tareaDao.contarPendientesPorTitulo(any()) } returns 0
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-1"), operador("OP-2"))
        coEvery { tareaDao.contarPendientes("OP-1") } returns 3
        coEvery { tareaDao.contarPendientes("OP-2") } returns 1

        val elegido = repo.asignarPorAlerta(quiebre, pasillo = "4", sucursalId = 1)

        elegido?.codigo shouldBe "OP-2"
        val slot = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(slot)) }
        with(slot.captured) {
            operadorCodigo shouldBe "OP-2"
            titulo shouldBe "Verificar quiebre: Leche"
            tipo shouldBe TipoTarea.RECONTEO
            accion shouldBe AccionTarea.REVISAR
            entregada shouldBe false
            alertaId shouldBe "A-1"
            detalle shouldContain "Pasillo 4"
        }
    }

    @Test
    fun `ante empate elige el codigo menor`() = runTest {
        coEvery { tareaDao.contarPendientesPorTitulo(any()) } returns 0
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-9"), operador("OP-3"))
        coEvery { tareaDao.contarPendientes(any()) } returns 2

        repo.asignarPorAlerta(quiebre, null, 1)?.codigo shouldBe "OP-3"
    }

    @Test
    fun `no duplica la tarea si ya hay una pendiente con el mismo titulo`() = runTest {
        coEvery { tareaDao.contarPendientesPorTitulo("Verificar quiebre: Leche") } returns 1

        repo.asignarPorAlerta(quiebre, "4", 1) shouldBe null
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `devuelve null si la sucursal no tiene operadores de terreno`() = runTest {
        coEvery { tareaDao.contarPendientesPorTitulo(any()) } returns 0
        coEvery { operadorDao.terrenoDeSucursal(1) } returns emptyList()

        repo.asignarPorAlerta(quiebre, "4", 1) shouldBe null
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `stock critico usa otro titulo y omite el pasillo si no se conoce`() = runTest {
        val critica = quiebre.copy(stockActual = 2)
        coEvery { tareaDao.contarPendientesPorTitulo(any()) } returns 0
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-1"))
        coEvery { tareaDao.contarPendientes(any()) } returns 0

        repo.asignarPorAlerta(critica, null, 1)

        val slot = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(slot)) }
        slot.captured.titulo shouldBe "Verificar stock crítico: Leche"
        slot.captured.detalle shouldNotContain "Pasillo"
    }
}