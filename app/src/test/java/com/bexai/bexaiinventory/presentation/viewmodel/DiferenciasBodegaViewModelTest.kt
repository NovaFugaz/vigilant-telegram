package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.diferencia
import io.kotest.matchers.shouldBe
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
class DiferenciasBodegaViewModelTest {

    private val db = mockk<AppDataBase>()
    private val conteoDao = mockk<ConteoFisicoDao>(relaxed = true)
    private val productoDao = mockk<ProductoDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.conteoFisicoDao() } returns conteoDao
        every { db.productoDao() } returns productoDao
        coEvery { conteoDao.contarConteos() } returns 1
        every { conteoDao.obtenerDescalces(1) } returns flowOf(
            listOf(
                diferencia(1, "A", teorico = 10, fisico = 8, motivo = "Merma / Daño"),
                diferencia(2, "B", teorico = 5, fisico = 9, motivo = "Error previo")
            )
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = DiferenciasBodegaViewModel(mockk<Application>(relaxed = true))

    @Test
    fun `carga los descalces y apaga el indicador de carga`() = runTest {
        val vm = vm()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.descalces.size shouldBe 2
    }

    @Test
    fun `los filtros del ViewModel afectan la lista filtrada`() = runTest {
        val vm = vm()

        vm.onFiltroTipoChange("Faltantes (-)")
        vm.uiState.value.descalcesFiltrados.map { it.id } shouldBe listOf(1)

        vm.onFiltroTipoChange("Todos")
        vm.onFiltroMotivoChange("Error previo")
        vm.uiState.value.descalcesFiltrados.map { it.id } shouldBe listOf(2)

        vm.onFiltroMotivoChange("Todos")
        vm.onSearchQueryChange("B")
        vm.uiState.value.descalcesFiltrados.map { it.id } shouldBe listOf(2)
    }

    @Test
    fun `aprobar ajuste actualiza stock elimina el conteo y notifica`() = runTest {
        val vm = vm()

        vm.aprobarAjuste(1, "A", 8)

        coVerify { productoDao.actualizarStock("A", 8) }
        coVerify { conteoDao.eliminarConteo(1) }
        vm.uiState.value.mensajeNotificacion shouldBe "Ajuste de stock aprobado para A"
    }

    @Test
    fun `rechazar ajuste elimina el conteo y notifica`() = runTest {
        val vm = vm()

        vm.rechazarAjuste(2)

        coVerify { conteoDao.eliminarConteo(2) }
        vm.uiState.value.mensajeNotificacion shouldBe "Ajuste de conteo rechazado"
    }

    @Test
    fun `limpiarNotificacion borra el mensaje`() = runTest {
        val vm = vm()
        vm.rechazarAjuste(2)

        vm.limpiarNotificacion()

        vm.uiState.value.mensajeNotificacion shouldBe null
    }
}