package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.httpError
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
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class BodegaStockViewModelTest {

    private val db = mockk<AppDataBase>()
    private val productoDao = mockk<ProductoDao>(relaxed = true)

    //  Datos
    private val entidades = listOf(
        productoEntity("Q", nombre = "Taladro", stock = 0, minimo = 5).copy(descripcion = "Herramientas"),
        productoEntity("C", nombre = "Martillo", stock = 3, minimo = 5).copy(descripcion = "Herramientas"),
        productoEntity("L", nombre = "Sierra", stock = 5, minimo = 5).copy(descripcion = "Herramientas"),
        productoEntity("N", nombre = "Pintura", stock = 50, minimo = 5).copy(descripcion = "Pinturas"),
        productoEntity("X", nombre = "Sin categoria", stock = 9, minimo = 5).copy(descripcion = "")
    )
    private val productos = entidades.map { it.toDomain() }

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.productoDao() } returns productoDao
        coEvery { productoDao.contarProductos() } returns 5
        every { productoDao.obtenerProductosPorSucursal(1) } returns flowOf(entidades)
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = BodegaStockViewModel(mockk<Application>(relaxed = true))

    //  BodegaStockUiState

    @Test
    fun `categorias disponibles incluye Todas y omite descripciones vacias y repetidas`() {
        BodegaStockUiState(productos = productos).categoriasDisponibles shouldBe
                listOf("Todas", "Herramientas", "Pinturas")
    }

    @Test
    fun `filtra por estado de stock incluyendo el limite como critico`() {
        val base = BodegaStockUiState(productos = productos)

        base.productosFiltrados.size shouldBe 5
        base.copy(selectedEstado = "Quiebre").productosFiltrados.map { it.sku } shouldBe listOf("Q")
        base.copy(selectedEstado = "Crítico").productosFiltrados.map { it.sku } shouldBe listOf("C", "L")
        base.copy(selectedEstado = "Normal").productosFiltrados.map { it.sku } shouldBe listOf("N", "X")
    }

    @Test
    fun `filtra por categoria sin distinguir mayusculas`() {
        val base = BodegaStockUiState(productos = productos)

        base.copy(selectedCategoria = "pinturas").productosFiltrados.map { it.sku } shouldBe listOf("N")
        base.copy(selectedCategoria = "Todas").productosFiltrados.size shouldBe 5
    }

    @Test
    fun `busca por sku nombre o descripcion y una busqueda en blanco devuelve todo`() {
        val base = BodegaStockUiState(productos = productos)

        base.copy(searchQuery = "martillo").productosFiltrados.map { it.sku } shouldBe listOf("C")
        base.copy(searchQuery = "PINTURAS").productosFiltrados.map { it.sku } shouldBe listOf("N")
        base.copy(searchQuery = "q").productosFiltrados.map { it.sku }.contains("Q") shouldBe true
        base.copy(searchQuery = "   ").productosFiltrados.size shouldBe 5
        base.copy(searchQuery = "zzz").productosFiltrados shouldBe emptyList()
    }

    @Test
    fun `combina busqueda, categoria y estado`() {
        val state = BodegaStockUiState(
            productos = productos,
            searchQuery = "sie",
            selectedCategoria = "Herramientas",
            selectedEstado = "Crítico"
        )

        state.productosFiltrados.map { it.sku } shouldBe listOf("L")
    }

    //  ViewModel

    @Test
    fun `estado inicial es cargando con filtros por defecto`() = runTest {
        every { productoDao.obtenerProductosPorSucursal(1) } returns MutableSharedFlow<List<ProductoEntity>>()

        with(vm().uiState.value) {
            cargando shouldBe true
            productos shouldBe emptyList()
            searchQuery shouldBe ""
            selectedCategoria shouldBe "Todas"
            selectedEstado shouldBe "Todos"
        }
    }

    @Test
    fun `carga los productos de la sucursal 1 y apaga el indicador`() = runTest {
        with(vm().uiState.value) {
            cargando shouldBe false
            productos.map { it.sku } shouldBe listOf("Q", "C", "L", "N", "X")
        }
    }

    @Test
    fun `sin API y con Room vacio siembra los productos de prueba`() = runTest {
        coEvery { productoDao.contarProductos() } returns 0

        vm()

        coVerify { productoDao.insertarProductos(MockData.productosIniciales) }
    }

    @Test
    fun `los cambios de busqueda, categoria y estado se reflejan en el estado`() = runTest {
        val vm = vm()

        vm.onSearchQueryChange("sierra")
        vm.onCategoriaChange("Herramientas")
        vm.onEstadoChange("Crítico")

        with(vm.uiState.value) {
            searchQuery shouldBe "sierra"
            selectedCategoria shouldBe "Herramientas"
            selectedEstado shouldBe "Crítico"
            productosFiltrados.map { it.sku } shouldBe listOf("L")
        }
    }

    @Test
    fun `resincronizar con API guarda los productos y apaga el indicador`() = runTest {
        val api = mockk<InventoryApiService>()
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.inventoryApiService() } returns api
        coEvery { api.listarProductos(any(), any(), any()) } returns
                Response.success(PageResponseDto(content = listOf(ProductoDto(sku = "NUEVO", nombre = "Nuevo"))))
        val vm = vm()
        clearMocks(productoDao, answers = false)

        vm.resincronizar()

        coVerify(exactly = 1) { productoDao.insertarProductos(match { it.single().sku == "NUEVO" }) }
        vm.uiState.value.cargando shouldBe false
    }

    @Test
    fun `resincronizar con fallo de red igual apaga el indicador`() = runTest {
        val api = mockk<InventoryApiService>()
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.inventoryApiService() } returns api
        coEvery { api.listarProductos(any(), any(), any()) } returns httpError(500)
        val vm = vm()

        vm.resincronizar()

        vm.uiState.value.cargando shouldBe false
        // los productos locales se mantienen
        vm.uiState.value.productos.size shouldBe 5
    }
}