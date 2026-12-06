package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {

    private val db = mockk<AppDataBase>()
    private val productoDao = mockk<ProductoDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.productoDao() } returns productoDao
        every { db.tareaDao() } returns tareaDao
        every { db.metricasJornadaDao() } returns metricasDao
        HiltTestSupport.sinEntryPoint()
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
        HiltTestSupport.liberar()
    }

    private fun vm(tareaId: Int? = null): ScannerViewModel {
        val handle = mockk<SavedStateHandle>()
        every { handle.get<Int>("tareaId") } returns tareaId
        return ScannerViewModel(mockk<Application>(relaxed = true), handle)
    }

    @Test
    fun `esRecepcion depende de si llega tareaId`() = runTest {
        vm().esRecepcion shouldBe false
        vm(tareaId = 7).esRecepcion shouldBe true
    }

    @Test
    fun `escanear un producto existente lo muestra sin abrir el formulario`() = runTest {
        coEvery { productoDao.buscarPorCodigo("S1", 1) } returns productoEntity("S1")
        val vm = vm()

        vm.onCodigoEscaneado("S1")

        vm.uiState.value.productoEncontrado?.sku shouldBe "S1"
        vm.uiState.value.mostrarDialogoNuevo shouldBe false
    }

    @Test
    fun `escanear un codigo desconocido abre el formulario de producto nuevo`() = runTest {
        coEvery { productoDao.buscarPorCodigo("NUEVO", 1) } returns null
        val vm = vm()

        vm.onCodigoEscaneado("NUEVO")

        vm.uiState.value.codigoEscaneado shouldBe "NUEVO"
        vm.uiState.value.productoEncontrado shouldBe null
        vm.uiState.value.mostrarDialogoNuevo shouldBe true
    }

    @Test
    fun `el mismo codigo no se procesa dos veces`() = runTest {
        coEvery { productoDao.buscarPorCodigo("S1", 1) } returns productoEntity("S1")
        val vm = vm()

        vm.onCodigoEscaneado("S1")
        vm.onCodigoEscaneado("S1")

        coVerify(exactly = 1) { productoDao.buscarPorCodigo("S1", 1) }
    }

    @Test
    fun `abrir y cerrar dialogos actualiza el estado`() = runTest {
        coEvery { productoDao.buscarPorCodigo(any(), any()) } returns null
        val vm = vm()
        vm.onCodigoEscaneado("X")

        vm.cerrarDialogo()
        vm.uiState.value.mostrarDialogoNuevo shouldBe false

        vm.abrirDialogoRectificar()
        vm.uiState.value.mostrarDialogoRectificar shouldBe true
        vm.cerrarDialogoRectificar()
        vm.uiState.value.mostrarDialogoRectificar shouldBe false
    }

    @Test
    fun `rectificar stock actualiza Room y refresca el producto en pantalla`() = runTest {
        coEvery { productoDao.buscarPorCodigo("S1", 1) } returnsMany
                listOf(productoEntity("S1", stock = 10), productoEntity("S1", stock = 20))
        val vm = vm()
        vm.onCodigoEscaneado("S1")
        vm.abrirDialogoRectificar()

        vm.rectificarStockProducto("S1", 20)

        coVerify { productoDao.actualizarStock("S1", 20) }
        vm.uiState.value.productoEncontrado?.stockTienda shouldBe 20
        vm.uiState.value.mostrarDialogoRectificar shouldBe false
    }

    @Test
    fun `guardar producto nuevo sin codigo escaneado no hace nada`() = runTest {
        vm().guardarNuevoProducto("Leche", "desc", 5, "P-9")

        coVerify(exactly = 0) { productoDao.insertarProductos(any()) }
    }

    @Test
    fun `guardar producto nuevo lo persiste y cierra el formulario`() = runTest {
        coEvery { productoDao.buscarPorCodigo("NUEVO-1", 1) } returnsMany
                listOf(null, productoEntity("NUEVO-1"))
        val vm = vm()
        vm.onCodigoEscaneado("NUEVO-1")

        vm.guardarNuevoProducto("Leche", "entera", 12, "P-9")

        val slot = slot<List<ProductoEntity>>()
        coVerify { productoDao.insertarProductos(capture(slot)) }
        with(slot.captured.single()) {
            sku shouldBe "NUEVO-1"
            nombre shouldBe "Leche"
            stockTienda shouldBe 12
            stockMinimo shouldBe 5
            pasillo shouldBe "P-9"
        }
        vm.uiState.value.mostrarDialogoNuevo shouldBe false
        vm.uiState.value.mensajeExito shouldBe "Producto guardado exitosamente"
        vm.uiState.value.productoEncontrado?.sku shouldBe "NUEVO-1"
    }

    @Test
    fun `finalizarRecepcion completa la tarea y avisa`() = runTest {
        var avisado = false

        vm(tareaId = 7).finalizarRecepcion { avisado = true }

        coVerify { tareaDao.completar(7) }
        avisado shouldBe true
    }
}