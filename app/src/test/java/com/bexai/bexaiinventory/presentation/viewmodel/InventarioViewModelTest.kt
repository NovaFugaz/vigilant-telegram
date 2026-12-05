package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModelTest {

    private val db = mockk<AppDataBase>()
    private val productoDao = mockk<ProductoDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)

    private val entidades = listOf(
        productoEntity("A", nombre = "Leche entera").copy(pasillo = "B-04"),
        productoEntity("B", nombre = "Arroz").copy(pasillo = "A-12"),
        productoEntity("C", nombre = "Aceite").copy(pasillo = "B-04")
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.productoDao() } returns productoDao
        every { db.tareaDao() } returns tareaDao
        every { db.metricasJornadaDao() } returns metricasDao
        coEvery { productoDao.contarProductos() } returns 3
        every { productoDao.obtenerProductosPorSucursal(1) } returns flowOf(entidades)
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm(tareaId: Int? = null, pasillo: String? = null, modo: String? = null): InventarioViewModel {
        val handle = mockk<SavedStateHandle>()
        every { handle.get<Int>("tareaId") } returns tareaId
        every { handle.get<String>("pasillo") } returns pasillo
        every { handle.get<String>("modo") } returns modo
        return InventarioViewModel(mockk<Application>(relaxed = true), handle)
    }

    //  InventarioUiState

    @Test
    fun `pasillos incluye Todos y los pasillos distintos ordenados`() {
        InventarioUiState(productos = entidades.map { it.toDomain() }).pasillos shouldBe
                listOf("Todos", "A-12", "B-04")
    }

    @Test
    fun `filtra por texto y por pasillo`() {
        val base = InventarioUiState(productos = entidades.map { it.toDomain() })

        base.filtrados.size shouldBe 3
        base.copy(pasillo = "B-04").filtrados.map { it.sku } shouldBe listOf("A", "C")
        base.copy(query = "arroz").filtrados.map { it.sku } shouldBe listOf("B")
        base.copy(query = "EAN-C").filtrados.map { it.sku } shouldBe listOf("C")
        base.copy(query = "a", pasillo = "B-04").filtrados.map { it.sku } shouldBe listOf("A", "C")
        base.copy(query = "zzz").filtrados shouldBe emptyList()
    }

    @Test
    fun `seleccionado devuelve el producto con el sku elegido o null`() {
        val base = InventarioUiState(productos = entidades.map { it.toDomain() })

        base.copy(seleccionadoSku = "B").seleccionado?.nombre shouldBe "Arroz"
        base.copy(seleccionadoSku = "NOPE").seleccionado shouldBe null
        base.seleccionado shouldBe null
    }

    //  Argumentos de navegacion

    @Test
    fun `sin argumentos no es reconteo ni esta vinculado a una tarea`() = runTest {
        val vm = vm()

        vm.esReconteo shouldBe false
        vm.vinculadoATarea shouldBe false
        vm.uiState.value.pasillo shouldBe "Todos"
    }

    @Test
    fun `con argumentos de una tarea precarga el pasillo y el modo`() = runTest {
        val vm = vm(tareaId = 7, pasillo = "B-04", modo = "RECONTEO")

        vm.esReconteo shouldBe true
        vm.vinculadoATarea shouldBe true
        vm.uiState.value.pasillo shouldBe "B-04"
    }

    @Test
    fun `un pasillo en blanco se trata como Todos`() = runTest {
        vm(pasillo = "  ").uiState.value.pasillo shouldBe "Todos"
    }

    //  Carga

    @Test
    fun `estado inicial es cargando`() = runTest {
        every { productoDao.obtenerProductosPorSucursal(1) } returns MutableSharedFlow<List<ProductoEntity>>()

        with(vm().uiState.value) {
            cargando shouldBe true
            productos shouldBe emptyList()
            contados shouldBe emptySet()
            conteoConfirmado shouldBe false
        }
    }

    @Test
    fun `carga los productos y apaga el indicador`() = runTest {
        with(vm().uiState.value) {
            cargando shouldBe false
            productos.map { it.sku } shouldBe listOf("A", "B", "C")
        }
    }

    //  Interacciones

    @Test
    fun `cambiar la busqueda deselecciona el producto`() = runTest {
        val vm = vm()
        vm.onSeleccionar("A")
        vm.uiState.value.seleccionadoSku shouldBe "A"

        vm.onQueryChange("arroz")

        vm.uiState.value.query shouldBe "arroz"
        vm.uiState.value.seleccionadoSku shouldBe null
    }

    @Test
    fun `cambiar de pasillo invalida el conteo confirmado`() = runTest {
        val vm = vm()
        vm.confirmarConteo()
        vm.uiState.value.conteoConfirmado shouldBe true

        vm.onPasilloChange("A-12")

        vm.uiState.value.pasillo shouldBe "A-12"
        vm.uiState.value.conteoConfirmado shouldBe false
    }

    @Test
    fun `rectificar guarda el stock, marca el sku como contado y limpia la seleccion`() = runTest {
        val vm = vm()
        vm.onSeleccionar("A")
        vm.confirmarConteo()

        vm.rectificar("A", 42)

        coVerify { productoDao.actualizarStock("A", 42) }
        with(vm.uiState.value) {
            contados shouldBe setOf("A")
            seleccionadoSku shouldBe null
            conteoConfirmado shouldBe false
        }
    }

    //  Confirmar conteo

    @Test
    fun `confirmar conteo sin tarea solo marca el estado`() = runTest {
        val vm = vm()

        vm.confirmarConteo()

        vm.uiState.value.conteoConfirmado shouldBe true
        coVerify(exactly = 0) { tareaDao.completar(any()) }
    }

    @Test
    fun `confirmar conteo desde una tarea la completa`() = runTest {
        val vm = vm(tareaId = 7)

        vm.confirmarConteo()

        vm.uiState.value.conteoConfirmado shouldBe true
        coVerify { tareaDao.completar(7) }
    }
}