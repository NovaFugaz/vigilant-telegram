package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.presentation.ui.navigation.FichaRoute
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.CompletableDeferred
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
class FichaProductoViewModelTest {

    private val db = mockk<AppDataBase>()
    private val productoDao = mockk<ProductoDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.productoDao() } returns productoDao
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm(sku: String? = "SKU-1"): FichaProductoViewModel {
        val handle = mockk<SavedStateHandle>()
        every { handle.get<String>(FichaRoute.ARG_SKU) } returns sku
        return FichaProductoViewModel(mockk<Application>(relaxed = true), handle)
    }

    @Test
    fun `mientras busca el producto el estado esta cargando`() = runTest {
        val gate = CompletableDeferred<ProductoEntity?>()
        coEvery { productoDao.buscarPorCodigo("SKU-1", 1) } coAnswers { gate.await() }

        val vm = vm()

        vm.uiState.value.cargando shouldBe true
        vm.uiState.value.producto shouldBe null

        gate.complete(productoEntity("SKU-1"))

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.producto?.sku shouldBe "SKU-1"
    }

    @Test
    fun `carga la ficha del producto mapeada a dominio`() = runTest {
        coEvery { productoDao.buscarPorCodigo("SKU-1", 1) } returns
                productoEntity("SKU-1", nombre = "Leche", stock = 12, minimo = 4)

        with(vm().uiState.value) {
            cargando shouldBe false
            producto?.nombre shouldBe "Leche"
            producto?.stockTienda shouldBe 12
            producto?.stockMinimo shouldBe 4
            producto?.unidadMedida shouldBe UnidadMedida.Unidades
            producto?.Ubicacion?.pasillo shouldBe "P-01"
        }
    }

    @Test
    fun `si el producto no existe deja el producto en null y apaga el indicador`() = runTest {
        coEvery { productoDao.buscarPorCodigo("SKU-1", 1) } returns null

        with(vm().uiState.value) {
            cargando shouldBe false
            producto shouldBe null
        }
    }

    @Test
    fun `sin sku en los argumentos busca con cadena vacia`() = runTest {
        coEvery { productoDao.buscarPorCodigo("", 1) } returns null

        vm(sku = null)

        coVerify { productoDao.buscarPorCodigo("", 1) }
    }
}