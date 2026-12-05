package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudReposicionDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.entity.SolicitudReposicionEntity
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.operador
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldStartWith
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudReposicionViewModelTest {

    private val db = mockk<AppDataBase>()
    private val solicitudDao = mockk<SolicitudReposicionDao>(relaxed = true)
    private val alertaDao = mockk<AlertaDao>(relaxed = true)
    private val productoDao = mockk<ProductoDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val operadorDao = mockk<OperadorDao>(relaxed = true)
    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)

    private val solicitudExistente = SolicitudReposicionEntity(
        id = 1, sku = "S1", nombreProducto = "Leche", cantidad = 5, destino = "Bodega Central",
        prioridad = "Normal", observacion = "", fechaIso = "2026-12-04", sucursalId = 1
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.solicitudReposicionDao() } returns solicitudDao
        every { db.alertaDao() } returns alertaDao
        every { db.productoDao() } returns productoDao
        every { db.tareaDao() } returns tareaDao
        every { db.operadorDao() } returns operadorDao
        every { db.metricasJornadaDao() } returns metricasDao

        coEvery { solicitudDao.contarSolicitudes() } returns 1
        coEvery { productoDao.contarProductos() } returns 3
        every { solicitudDao.obtenerSolicitudes(1) } returns flowOf(listOf(solicitudExistente))
        every { productoDao.obtenerProductosPorSucursal(1) } returns flowOf(
            listOf(
                productoEntity("NORMAL", stock = 10, minimo = 5),
                productoEntity("LIMITE", stock = 5, minimo = 5),
                productoEntity("QUIEBRE", stock = 0, minimo = 5)
            )
        )
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = SolicitudReposicionViewModel(mockk<Application>(relaxed = true))

    // ---------- Carga ----------

    @Test
    fun `carga solicitudes y separa los productos bajo el minimo`() = runTest {
        val state = vm().uiState.value

        state.cargando shouldBe false
        state.mensajeExito shouldBe null
        state.solicitudes shouldBe listOf(solicitudExistente)
        state.todosLosProductos.map { it.sku } shouldBe listOf("NORMAL", "LIMITE", "QUIEBRE")
        // stock <= minimo cuenta como bajo minimo (incluye el limite exacto)
        state.productosBajoMinimo.map { it.sku } shouldBe listOf("LIMITE", "QUIEBRE")
    }

    @Test
    fun `sin API y con tablas vacias siembra solicitudes y productos de prueba`() = runTest {
        coEvery { solicitudDao.contarSolicitudes() } returns 0
        coEvery { productoDao.contarProductos() } returns 0

        vm()

        coVerify { solicitudDao.insertarSolicitudes(MockData.solicitudesIniciales) }
        coVerify { productoDao.insertarProductos(MockData.productosIniciales) }
    }

    //  Emitir solicitud

    @Test
    fun `emitirSolicitud guarda la solicitud pendiente y avisa`() = runTest {
        val vm = vm()

        vm.emitirSolicitud("SKU-1", "Leche", 12, "Bodega Central", "Urgente", "reponer ya")

        val slot = slot<SolicitudReposicionEntity>()
        coVerify { solicitudDao.insertarSolicitud(capture(slot)) }
        with(slot.captured) {
            sku shouldBe "SKU-1"
            nombreProducto shouldBe "Leche"
            cantidad shouldBe 12
            destino shouldBe "Bodega Central"
            prioridad shouldBe "Urgente"
            observacion shouldBe "reponer ya"
            estado shouldBe "Pendiente"
            sucursalId shouldBe 1
            fechaIso shouldMatch Regex("""\d{4}-\d{2}-\d{2}""")
        }
        vm.uiState.value.mensajeExito shouldBe "Solicitud de reposición registrada para SKU-1"
    }

    @Test
    fun `limpiarMensaje borra el mensaje de exito`() = runTest {
        val vm = vm()
        vm.emitirSolicitud("SKU-1", "Leche", 1, "Bodega Central", "Normal", "")

        vm.limpiarMensaje()

        vm.uiState.value.mensajeExito shouldBe null
    }

    //  Alerta de quiebre inminente

    @Test
    fun `quiebre activo emite alerta critica y asigna la tarea a un operador de terreno`() = runTest {
        coEvery { productoDao.buscarPorCodigo("SKU-1", 1) } returns productoEntity("SKU-1")
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-1"))
        coEvery { tareaDao.contarPendientesPorTitulo(any()) } returns 0
        val vm = vm()

        vm.emitirAlertaQuiebreInminente("SKU-1", "Leche", stockActual = 0, stockRequerido = 5, ubicacion = "Pasillo 1")

        val alertas = slot<List<AlertaEntity>>()
        coVerify { alertaDao.insertarAlertas(capture(alertas)) }
        with(alertas.captured.single()) {
            id shouldStartWith "ALT-MANUAL-"
            tituloAlerta shouldBe "QUIEBRE ACTIVO DECLARADO"
            severidadAlerta shouldBe "QUIEBRE_CRITICO"
            sku shouldBe "SKU-1"
            nombreProducto shouldBe "Leche"
            stockActual shouldBe 0
            stockRequerido shouldBe 5
            ubicacionNombre shouldBe "Pasillo 1"
            atendida shouldBe false
            horaIso shouldMatch Regex("""\d{2}:\d{2}:\d{2}""")
        }

        val tarea = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(tarea)) }
        tarea.captured.operadorCodigo shouldBe "OP-1"
        tarea.captured.titulo shouldBe "Verificar quiebre: Leche"
        tarea.captured.pasillo shouldBe "P-01" // pasillo del producto en Room

        vm.uiState.value.mensajeExito shouldBe
                "Alerta de quiebre inminente emitida a gerencia para Leche. Tarea asignada a Operador OP-1"
    }

    @Test
    fun `con stock mayor a cero la alerta es de stock critico inminente`() = runTest {
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-1"))
        val vm = vm()

        vm.emitirAlertaQuiebreInminente("SKU-1", "Leche", stockActual = 2, stockRequerido = 5, ubicacion = "Pasillo 1")

        val alertas = slot<List<AlertaEntity>>()
        coVerify { alertaDao.insertarAlertas(capture(alertas)) }
        alertas.captured.single().tituloAlerta shouldBe "STOCK CRÍTICO INMINENTE"
        alertas.captured.single().severidadAlerta shouldBe "STOCK_CRITICO_INMINENTE"

        val tarea = slot<TareaEntity>()
        coVerify { tareaDao.insertarUna(capture(tarea)) }
        tarea.captured.titulo shouldBe "Verificar stock crítico: Leche"
    }

    @Test
    fun `si no hay operadores de terreno el mensaje no menciona tarea asignada`() = runTest {
        coEvery { operadorDao.terrenoDeSucursal(1) } returns emptyList()
        val vm = vm()

        vm.emitirAlertaQuiebreInminente("SKU-1", "Leche", 0, 5, "Pasillo 1")

        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
        vm.uiState.value.mensajeExito shouldBe "Alerta de quiebre inminente emitida a gerencia para Leche"
    }

    @Test
    fun `si ya hay una tarea pendiente igual no se asigna otra`() = runTest {
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(operador("OP-1"))
        coEvery { tareaDao.contarPendientesPorTitulo("Verificar quiebre: Leche") } returns 1
        val vm = vm()

        vm.emitirAlertaQuiebreInminente("SKU-1", "Leche", 0, 5, "Pasillo 1")

        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
        vm.uiState.value.mensajeExito shouldBe "Alerta de quiebre inminente emitida a gerencia para Leche"
    }
}