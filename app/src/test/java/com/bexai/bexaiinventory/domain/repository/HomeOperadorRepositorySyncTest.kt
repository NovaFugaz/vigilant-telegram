package com.bexai.bexaiinventory.domain.repository

import android.content.Context
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.MetricasJornadaDto
import com.bexai.bexaiinventory.data.remote.dto.TareaDto
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import com.bexai.bexaiinventory.httpError
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import retrofit2.Response
import java.io.IOException

class HomeOperadorRepositorySyncTest {

    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val api = mockk<InventoryApiService>()

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
    }

    private fun repo(api: InventoryApiService? = this.api) =
        HomeOperadorRepository(metricasDao, tareaDao, api)

    private fun tareaDto(
        id: Long,
        titulo: String? = "Tarea $id",
        detalle: String? = "detalle",
        accion: String? = "INICIAR",
        tipo: String? = "CONTEO",
        pasillo: String? = "B-04",
        completada: Boolean = false
    ) = TareaDto(
        id = id, operadorCodigo = "OP-1001", titulo = titulo, detalle = detalle,
        accion = accion, tipo = tipo, sucursalId = 1L, pasillo = pasillo, completada = completada
    )

    private fun metricasOk(m: MetricasJornadaDto = MetricasJornadaDto(2, 2, 2, 0, 2)) {
        coEvery { api.obtenerMetricasJornada(any()) } returns Response.success(m)
    }

    private fun tareasOk(vararg dtos: TareaDto) {
        coEvery { api.listarTareas(any()) } returns Response.success(dtos.toList())
    }

    private fun backendCaido() {
        coEvery { api.obtenerMetricasJornada(any()) } throws IOException("sin red")
        coEvery { api.listarTareas(any()) } throws IOException("sin red")
    }

    private fun ningunaTareaExisteLocalmente() {
        coEvery { tareaDao.idLocalDeRemota(any()) } returns null
    }

    @Test
    fun `sincronizarMetricas guarda la entidad con los valores del backend`() = runTest {
        metricasOk(MetricasJornadaDto(contados = 48, revision = 14, incongruencia = 2, pasillosOk = 6, pasillosTotal = 8))

        repo().sincronizarMetricas("OP-1001", null) shouldBe true

        coVerify { metricasDao.guardar(MetricasJornadaEntity("OP-1001", 48, 14, 2, 6, 8)) }
    }

    @Test
    fun `sincronizarMetricas reemplaza los nulos del backend por cero`() = runTest {
        metricasOk(MetricasJornadaDto(contados = 3, revision = null, incongruencia = null, pasillosOk = null, pasillosTotal = null))

        repo().sincronizarMetricas("OP-1001", null) shouldBe true

        coVerify { metricasDao.guardar(MetricasJornadaEntity("OP-1001", 3, 0, 0, 0, 0)) }
    }

    @Test
    fun `sincronizarMetricas con error HTTP devuelve false y no guarda`() = runTest {
        coEvery { api.obtenerMetricasJornada(any()) } returns httpError<MetricasJornadaDto>(404)

        repo().sincronizarMetricas("OP-1001", null) shouldBe false

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
    }

    @Test
    fun `sincronizarMetricas con cuerpo vacio devuelve false`() = runTest {
        coEvery { api.obtenerMetricasJornada(any()) } returns Response.success<MetricasJornadaDto>(null)

        repo().sincronizarMetricas("OP-1001", null) shouldBe false

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
    }

    @Test
    fun `sincronizarMetricas sin red devuelve false y no propaga la excepcion`() = runTest {
        coEvery { api.obtenerMetricasJornada(any()) } throws IOException("sin red")

        repo().sincronizarMetricas("OP-1001", null) shouldBe false

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
    }

    @Test
    fun `sincronizarMetricas sin API ni contexto devuelve false`() = runTest {
        repo(api = null).sincronizarMetricas("OP-1001", null) shouldBe false

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
    }

    @Test
    fun `sincronizarTareas inserta las nuevas con su remoteId y devuelve cuantas llegaron`() = runTest {
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(id = 5, titulo = "Conteo Diario Pasillo 04", detalle = "12 SKUs", accion = "CONTINUAR", tipo = "CONTEO", pasillo = "B-04"))

        repo().sincronizarTareas("OP-1001", null) shouldBe 1

        val slot = slot<TareaEntity>()
        coVerify(exactly = 1) { tareaDao.insertarUna(capture(slot)) }
        with(slot.captured) {
            operadorCodigo shouldBe "OP-1001"
            titulo shouldBe "Conteo Diario Pasillo 04"
            detalle shouldBe "12 SKUs"
            accion shouldBe AccionTarea.CONTINUAR
            tipo shouldBe TipoTarea.CONTEO
            pasillo shouldBe "B-04"
            remoteId shouldBe 5L
            completada shouldBe false
            entregada shouldBe true
            alertaId shouldBe null
        }
    }

    @Test
    fun `sincronizarTareas ignora las completadas del backend`() = runTest {
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(id = 1), tareaDto(id = 2, completada = true))

        repo().sincronizarTareas("OP-1001", null) shouldBe 1

        coVerify(exactly = 1) { tareaDao.insertarUna(match { it.remoteId == 1L }) }
        coVerify { tareaDao.eliminarRemotasObsoletas("OP-1001", listOf(1L)) }
    }

    @Test
    fun `sincronizarTareas actualiza la existente sin duplicarla ni contarla como nueva`() = runTest {
        coEvery { tareaDao.idLocalDeRemota(5L) } returns 42
        tareasOk(tareaDto(id = 5, titulo = "Nuevo titulo", detalle = "Nuevo detalle", pasillo = "A-12"))

        repo().sincronizarTareas("OP-1001", null) shouldBe 0

        coVerify { tareaDao.actualizarDesdeRemota(42, "Nuevo titulo", "Nuevo detalle", "A-12") }
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `sincronizarTareas solo cuenta como nuevas las que no existian`() = runTest {
        coEvery { tareaDao.idLocalDeRemota(1L) } returns 10
        coEvery { tareaDao.idLocalDeRemota(2L) } returns null
        tareasOk(tareaDto(id = 1), tareaDto(id = 2))

        repo().sincronizarTareas("OP-1001", null) shouldBe 1

        coVerify(exactly = 1) { tareaDao.insertarUna(any()) }
        coVerify(exactly = 1) { tareaDao.actualizarDesdeRemota(10, any(), any(), any()) }
    }

    @Test
    fun `sincronizarTareas usa valores por defecto si accion o tipo son desconocidos`() = runTest {
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(id = 1, accion = "VOLAR", tipo = "INVENTADO", detalle = null, titulo = null))

        repo().sincronizarTareas("OP-1001", null)

        val slot = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(slot)) }
        slot.captured.accion shouldBe AccionTarea.INICIAR
        slot.captured.tipo shouldBe TipoTarea.CONTEO
        slot.captured.detalle shouldBe ""
        slot.captured.titulo shouldBe ""
    }

    @Test
    fun `sincronizarTareas con una recepcion sin pasillo la guarda con pasillo null`() = runTest {
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(id = 3, tipo = "RECEPCION", pasillo = null))

        repo().sincronizarTareas("OP-1001", null)

        val slot = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(slot)) }
        slot.captured.tipo shouldBe TipoTarea.RECEPCION
        slot.captured.pasillo shouldBe null
    }

    @Test
    fun `sincronizarTareas con lista vacia devuelve 0 y limpia las remotas obsoletas`() = runTest {
        tareasOk()

        repo().sincronizarTareas("OP-1001", null) shouldBe 0

        coVerify { tareaDao.eliminarRemotasObsoletas("OP-1001", emptyList()) }
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `sincronizarTareas elimina las obsoletas antes de insertar las nuevas`() = runTest {
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(id = 1), tareaDto(id = 2))

        repo().sincronizarTareas("OP-1001", null)

        coVerifyOrder {
            tareaDao.eliminarRemotasObsoletas("OP-1001", listOf(1L, 2L))
            tareaDao.insertarUna(any())
        }
    }

    @Test
    fun `sincronizarTareas con error HTTP devuelve null y no toca Room`() = runTest {
        coEvery { api.listarTareas(any()) } returns httpError<List<TareaDto>>(401)

        repo().sincronizarTareas("OP-1001", null) shouldBe null

        coVerify(exactly = 0) { tareaDao.eliminarRemotasObsoletas(any(), any()) }
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `sincronizarTareas con cuerpo vacio devuelve null`() = runTest {
        coEvery { api.listarTareas(any()) } returns Response.success<List<TareaDto>>(null)

        repo().sincronizarTareas("OP-1001", null) shouldBe null

        coVerify(exactly = 0) { tareaDao.eliminarRemotasObsoletas(any(), any()) }
    }

    @Test
    fun `sincronizarTareas sin red devuelve null y no propaga la excepcion`() = runTest {
        coEvery { api.listarTareas(any()) } throws IOException("sin red")

        repo().sincronizarTareas("OP-1001", null) shouldBe null
    }

    @Test
    fun `sincronizarTareas sin API ni contexto devuelve null`() = runTest {
        repo(api = null).sincronizarTareas("OP-1001", null) shouldBe null

        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `datosP con backend OK guarda lo del backend y no usa el MockData`() = runTest {
        metricasOk(MetricasJornadaDto(2, 2, 2, 0, 2))
        tareasOk(tareaDto(id = 1))
        ningunaTareaExisteLocalmente()
        coEvery { metricasDao.contar(any()) } returns 0   // aunque no hubiera fila previa
        coEvery { tareaDao.contar(any()) } returns 0

        repo().datosP("OP-1001")

        coVerify(exactly = 1) { metricasDao.guardar(any()) }
        coVerify { metricasDao.guardar(MetricasJornadaEntity("OP-1001", 2, 2, 2, 0, 2)) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `datosP con backend OK pero sin tareas no siembra el mock - el backend manda`() = runTest {
        metricasOk()
        tareasOk()
        coEvery { tareaDao.contar(any()) } returns 0

        repo().datosP("OP-1004")

        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `datosP sin red y sin datos locales siembra el mock de metricas y tareas`() = runTest {
        backendCaido()
        coEvery { metricasDao.contar("OP-1004") } returns 0
        coEvery { tareaDao.contar("OP-1004") } returns 0

        repo().datosP("OP-1004")

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1004")) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `datosP sin red pero con datos locales no pisa nada`() = runTest {
        backendCaido()
        coEvery { metricasDao.contar("OP-1004") } returns 1
        coEvery { tareaDao.contar("OP-1004") } returns 3

        repo().datosP("OP-1004")

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `datosP resiembra las tareas aunque ya exista la fila de metricas`() = runTest {
        backendCaido()
        coEvery { metricasDao.contar("OP-1004") } returns 1
        coEvery { tareaDao.contar("OP-1004") } returns 0

        repo().datosP("OP-1004")

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `datosP con metricas del backend y tareas caidas siembra solo las tareas del mock`() = runTest {
        metricasOk(MetricasJornadaDto(2, 2, 2, 0, 2))
        coEvery { api.listarTareas(any()) } throws IOException("sin red")
        coEvery { tareaDao.contar("OP-1004") } returns 0

        repo().datosP("OP-1004")

        coVerify { metricasDao.guardar(MetricasJornadaEntity("OP-1004", 2, 2, 2, 0, 2)) }
        coVerify(exactly = 0) { metricasDao.guardar(MockData.metricasIniciales("OP-1004")) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `datosP sin red para un operador sin semilla guarda metricas en cero y no inserta tareas`() = runTest {
        backendCaido()
        coEvery { metricasDao.contar("OP-1002") } returns 0
        coEvery { tareaDao.contar("OP-1002") } returns 0

        repo().datosP("OP-1002")

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1002")) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `completar marca local y avisa al backend usando el remoteId`() = runTest {
        coEvery { tareaDao.remoteIdDe(3) } returns 77L
        coEvery { api.completarTarea(77L) } returns Response.success(tareaDto(77, completada = true))

        repo().completar(3)

        coVerifyOrder {
            tareaDao.completar(3)
            api.completarTarea(77L)
        }
    }

    @Test
    fun `completar una tarea local sin remoteId no llama al backend`() = runTest {
        coEvery { tareaDao.remoteIdDe(4) } returns null

        repo().completar(4)

        coVerify { tareaDao.completar(4) }
        coVerify(exactly = 0) { api.completarTarea(any()) }
    }

    @Test
    fun `completar no propaga el error si el backend no responde`() = runTest {
        coEvery { tareaDao.remoteIdDe(3) } returns 77L
        coEvery { api.completarTarea(any()) } throws IOException("sin red")

        repo().completar(3)

        coVerify { tareaDao.completar(3) }
    }

    @Test
    fun `completar con HTTP 500 igual deja la tarea completada en Room`() = runTest {
        coEvery { tareaDao.remoteIdDe(3) } returns 77L
        coEvery { api.completarTarea(77L) } returns httpError<TareaDto>(500)

        repo().completar(3)

        coVerify { tareaDao.completar(3) }
    }

    @Test
    fun `completar sin API disponible solo completa en Room`() = runTest {
        coEvery { tareaDao.remoteIdDe(3) } returns 77L

        repo(api = null).completar(3)

        coVerify { tareaDao.completar(3) }
    }

    @Test
    fun `refrescar con backend OK suma alertas y tareas nuevas sin usar el mock`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1001") } returns 1
        metricasOk()
        ningunaTareaExisteLocalmente()
        tareasOk(tareaDto(1), tareaDto(2))

        repo().refrescar("OP-1001") shouldBe 3

        coVerify(exactly = 0) { tareaDao.insertar(any()) }
        coVerify(exactly = 1) { api.obtenerMetricasJornada("OP-1001") }
        coVerifyOrder {
            tareaDao.eliminarCompletadas("OP-1001")
            tareaDao.entregarPendientes("OP-1001")
            api.listarTareas("OP-1001")
        }
    }

    @Test
    fun `refrescar con backend OK y sin novedades solo cuenta las de alertas`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1001") } returns 0
        metricasOk()
        coEvery { tareaDao.idLocalDeRemota(any()) } returns 9
        tareasOk(tareaDto(1), tareaDto(2))

        repo().refrescar("OP-1001") shouldBe 0

        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `refrescar con backend caido vuelve al comportamiento simulado del mock`() = runTest {
        backendCaido()
        coEvery { tareaDao.entregarPendientes("OP-1004") } returns 1
        coEvery { tareaDao.titulosPendientes("OP-1004") } returns emptyList()

        val total = repo().refrescar("OP-1004")

        total shouldBe 1 + MockData.tareasIniciales("OP-1004").size
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `sin API inyectada la resuelve por EntryPoint con el contexto y la cachea`() = runTest {
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.inventoryApiService() } returns api
        metricasOk()
        val context = mockk<Context>(relaxed = true)
        val repo = repo(api = null)

        repo.sincronizarMetricas("OP-1001", context) shouldBe true
        repo.sincronizarMetricas("OP-1001", context) shouldBe true

        verify(exactly = 1) { entryPoint.inventoryApiService() }
    }

    @Test
    fun `si Hilt no esta disponible el contexto no rompe y se comporta como sin API`() = runTest {
        HiltTestSupport.sinEntryPoint()
        val context = mockk<Context>(relaxed = true)

        repo(api = null).sincronizarMetricas("OP-1001", context) shouldBe false
        repo(api = null).sincronizarTareas("OP-1001", context) shouldBe null
    }
}