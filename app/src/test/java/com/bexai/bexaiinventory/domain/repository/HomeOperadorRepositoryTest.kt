package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.MetricasJornada
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class HomeOperadorRepositoryTest {

    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val repo = HomeOperadorRepository(metricasDao, tareaDao)

    private fun tareaEntity(id: Int, titulo: String, alertaId: String? = null) = TareaEntity(
        id = id, operadorCodigo = "OP-1", titulo = titulo, detalle = "detalle",
        accion = AccionTarea.INICIAR, tipo = TipoTarea.CONTEO, pasillo = "A-1", alertaId = alertaId
    )

    //  Lectura

    @Test
    fun `metricas mapea la entidad a dominio`() = runTest {
        every { metricasDao.obtener("OP-1") } returns flowOf(MetricasJornadaEntity("OP-1", 10, 2, 1, 3, 8))

        repo.metricas("OP-1").first() shouldBe MetricasJornada(10, 2, 1, 3, 8)
    }

    @Test
    fun `metricas devuelve valores en cero si el operador no tiene registro`() = runTest {
        every { metricasDao.obtener("OP-1") } returns flowOf(null)

        repo.metricas("OP-1").first() shouldBe MetricasJornada()
    }

    @Test
    fun `tareas mapea y marca las que vienen de una alerta`() = runTest {
        every { tareaDao.obtenerPorOperador("OP-1") } returns flowOf(
            listOf(tareaEntity(1, "Conteo"), tareaEntity(2, "Verificar quiebre", alertaId = "A-9"))
        )

        repo.tareas("OP-1").first() shouldBe listOf(
            Tarea(1, "Conteo", "detalle", AccionTarea.INICIAR, TipoTarea.CONTEO, "A-1", deAlerta = false),
            Tarea(2, "Verificar quiebre", "detalle", AccionTarea.INICIAR, TipoTarea.CONTEO, "A-1", deAlerta = true)
        )
    }

    //  Datos de prueba

    @Test
    fun `datosP siembra metricas y tareas la primera vez`() = runTest {
        coEvery { metricasDao.contar("OP-1004") } returns 0

        repo.datosP("OP-1004")

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1004")) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `datosP no inserta tareas si el operador no tiene semilla`() = runTest {
        coEvery { metricasDao.contar("OP-1002") } returns 0

        repo.datosP("OP-1002")

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1002")) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `datosP no siembra nada si el backend falla pero ya hay metricas y tareas`() = runTest {
        coEvery { metricasDao.contar("OP-1004") } returns 1
        coEvery { tareaDao.contar("OP-1004") } returns 1

        repo.datosP("OP-1004")

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    //  Acciones sobre tareas

    @Test
    fun `completar iniciar y eliminar delegan en el DAO`() = runTest {
        repo.completar(3)
        repo.inicar(4)
        repo.eliminar(5)

        coVerify { tareaDao.completar(3) }
        coVerify { tareaDao.marcarEnCurso(4) }
        coVerify { tareaDao.eliminar(5) }
    }

    @Test
    fun `agregar inserta una tarea pendiente y entregada`() = runTest {
        repo.agregar("OP-1", "Contar", "detalle", AccionTarea.INICIAR, TipoTarea.CONTEO, pasillo = "A-1")

        val slot = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(slot)) }
        with(slot.captured) {
            operadorCodigo shouldBe "OP-1"
            titulo shouldBe "Contar"
            detalle shouldBe "detalle"
            accion shouldBe AccionTarea.INICIAR
            tipo shouldBe TipoTarea.CONTEO
            pasillo shouldBe "A-1"
            completada shouldBe false
            entregada shouldBe true
            alertaId shouldBe null
        }
    }
    //  Refrescar

    @Test
    fun `refrescar limpia completadas y entrega primero las tareas de alertas`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1004") } returns 2
        coEvery { tareaDao.titulosPendientes("OP-1004") } returns
                MockData.tareasIniciales("OP-1004").map { it.titulo }

        val nuevas = repo.refrescar("OP-1004")

        nuevas shouldBe 2
        coVerifyOrder {
            tareaDao.eliminarCompletadas("OP-1004")
            tareaDao.entregarPendientes("OP-1004")
        }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `refrescar agrega solo las tareas del mock que no estan pendientes`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1004") } returns 1
        coEvery { tareaDao.titulosPendientes("OP-1004") } returns listOf("Conteo Pasillo: A-12")

        val total = repo.refrescar("OP-1004")

        total shouldBe 3
        coVerify {
            tareaDao.insertar(match { lista ->
                lista.map { it.titulo } == listOf("Revisar Lote: #D207", "Recepción Pallet MP-210")
            })
        }
    }

    @Test
    fun `refrescar con operador sin semilla solo cuenta las tareas de alertas`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1002") } returns 0

        repo.refrescar("OP-1002") shouldBe 0
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }
}