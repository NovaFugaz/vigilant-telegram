package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.httpError
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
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
class StockViewModelTest {

    private val db = mockk<AppDataBase>()
    private val productoDao = mockk<ProductoDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.productoDao() } returns productoDao
        coEvery { productoDao.contarProductos() } returns 3
        every { productoDao.obtenerProductosPorSucursal(1) } returns flowOf(
            listOf(
                productoEntity("Q", nombre = "Leche entera", stock = 0, minimo = 5),
                productoEntity("C", nombre = "Arroz", stock = 3, minimo = 5),
                productoEntity("N", nombre = "Aceite", stock = 50, minimo = 5)
            )
        )
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = StockViewModel(mockk<Application>(relaxed = true))

    private fun conApi(): InventoryApiService {
        val api = mockk<InventoryApiService>()
        val entryPoint = HiltTestSupport.conEntryPoint() // pisa el "sin API" del setUp
        every { entryPoint.inventoryApiService() } returns api
        return api
    }

    @Test
    fun `estado inicial es cargando y sin sincronizar`() = runTest {
        every { productoDao.obtenerProductosPorSucursal(1) } returns MutableSharedFlow<List<ProductoEntity>>()

        val state = vm().uiState.value

        state.cargando shouldBe true
        state.productos shouldBe emptyList()
        state.searchQuery shouldBe ""
        state.selectedFilter shouldBe "Todos"
        state.syncInfo.isSincronizando shouldBe false
        state.syncInfo.ultimaSincronizacion shouldBe null
    }

    @Test
    fun `carga los productos de la sucursal 1 y apaga el indicador`() = runTest {
        val state = vm().uiState.value

        state.cargando shouldBe false
        state.productos.map { it.sku } shouldBe listOf("Q", "C", "N")
    }

    @Test
    fun `sin API y con Room vacio siembra los productos de prueba`() = runTest {
        coEvery { productoDao.contarProductos() } returns 0

        vm()

        coVerify { productoDao.insertarProductos(MockData.productosIniciales) }
    }

    @Test
    fun `busqueda y filtro actualizan la lista filtrada`() = runTest {
        val vm = vm()

        vm.onSearchQueryChange("arroz")
        vm.uiState.value.searchQuery shouldBe "arroz"
        vm.uiState.value.productosFiltrados.map { it.sku } shouldBe listOf("C")

        vm.onSearchQueryChange("")
        vm.onFilterChange("Quiebre")
        vm.uiState.value.selectedFilter shouldBe "Quiebre"
        vm.uiState.value.productosFiltrados.map { it.sku } shouldBe listOf("Q")

        vm.onFilterChange("Crítico")
        vm.uiState.value.productosFiltrados.map { it.sku } shouldBe listOf("C")
    }

    @Test
    fun `sincronizar sin API informa fallo y mantiene el modo local`() = runTest {
        val vm = vm()

        vm.actualizarSincronizacion()

        with(vm.uiState.value.syncInfo) {
            isSincronizando shouldBe false
            mensajeEstado shouldBe "Fallo al sincronizar (modo local activo)"
            ultimaSincronizacion shouldNotBe null
        }
    }

    @Test
    fun `sincronizar con error HTTP informa fallo`() = runTest {
        val api = conApi()
        coEvery { api.listarProductos(any(), any(), any()) } returns httpError(500)
        val vm = vm()

        vm.actualizarSincronizacion()

        vm.uiState.value.syncInfo.mensajeEstado shouldBe "Fallo al sincronizar (modo local activo)"
    }

    @Test
    fun `sincronizar con API disponible informa exito y guarda la fecha`() = runTest {
        val api = conApi()
        coEvery { api.listarProductos(any(), any(), any()) } returns
                Response.success(PageResponseDto(content = listOf(ProductoDto(sku = "S1", nombre = "Leche"))))
        val vm = vm()

        vm.actualizarSincronizacion()

        with(vm.uiState.value.syncInfo) {
            isSincronizando shouldBe false
            mensajeEstado shouldBe "Sincronización Exitosa"
            ultimaSincronizacion shouldNotBe null
        }
        coVerify { productoDao.insertarProductos(match { it.single().sku == "S1" }) }
    }
}