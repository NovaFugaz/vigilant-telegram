package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.alertaEntity
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.domain.model.SeveridadAlerta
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlertasViewModelTest {

    private val db = mockk<AppDataBase>()
    private val alertaDao = mockk<AlertaDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.alertaDao() } returns alertaDao
        coEvery { alertaDao.contarAlertas() } returns 2
        every { alertaDao.obtenerTodasLasAlertas() } returns flowOf(
            listOf(
                alertaEntity("A-1", "QUIEBRE_CRITICO"),
                alertaEntity("A-2", "STOCK_CRITICO_INMINENTE", atendida = true),
                alertaEntity("A-3", "DESCALCE_CONTEO")
            )
        )
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = AlertasViewModel(mockk<Application>(relaxed = true))

    @Test
    fun `estado inicial es cargando, sin alertas y filtro Todos`() = runTest {
        every { alertaDao.obtenerTodasLasAlertas() } returns MutableSharedFlow<List<AlertaEntity>>()

        val state = vm().uiState.value

        state.cargando shouldBe true
        state.alertas shouldBe emptyList()
        state.filtroSeleccionado shouldBe "Todos"
    }

    @Test
    fun `carga las alertas de Room mapeadas a dominio y apaga el indicador`() = runTest {
        val state = vm().uiState.value

        state.cargando shouldBe false
        state.alertas.map { it.id } shouldBe listOf("A-1", "A-2", "A-3")
        state.alertas[0].severidad shouldBe SeveridadAlerta.QUIEBRE_CRITICO
        state.alertas[1].atendida shouldBe true
        state.alertas[0].fecha shouldBe LocalDate(2026, 12, 4)
        state.alertas[0].hora shouldBe LocalTime(10, 30, 0)
    }

    @Test
    fun `severidad, fecha u hora invalidas caen a los valores por defecto`() = runTest {
        every { alertaDao.obtenerTodasLasAlertas() } returns flowOf(
            listOf(alertaEntity("X", "INVENTADA").copy(fechaIso = "no-es-fecha", horaIso = "no-es-hora"))
        )

        val alerta = vm().uiState.value.alertas.single()

        alerta.severidad shouldBe SeveridadAlerta.ADVERTENCIA_PREVENTIVA
        alerta.fecha shouldBe LocalDate(2026, 12, 4)
        alerta.hora shouldBe LocalTime(15, 0, 0)
    }

    @Test
    fun `sin API y con Room vacio siembra las alertas de prueba`() = runTest {
        coEvery { alertaDao.contarAlertas() } returns 0

        vm()

        coVerify { alertaDao.insertarAlertas(MockData.alertasIniciales) }
    }

    @Test
    fun `sin API pero con alertas en Room no siembra nada`() = runTest {
        vm()

        coVerify(exactly = 0) { alertaDao.insertarAlertas(any()) }
    }

    @Test
    fun `onFiltroChange actualiza el filtro y la lista filtrada`() = runTest {
        val vm = vm()

        vm.onFiltroChange("Quiebres")
        vm.uiState.value.filtroSeleccionado shouldBe "Quiebres"
        vm.uiState.value.alertasFiltradas.map { it.id } shouldBe listOf("A-1")

        vm.onFiltroChange("Descalces")
        vm.uiState.value.alertasFiltradas.map { it.id } shouldBe listOf("A-3")

        vm.onFiltroChange("Todos")
        vm.uiState.value.alertasFiltradas.size shouldBe 3
    }

    @Test
    fun `atenderAlerta marca la alerta como atendida en Room`() = runTest {
        val vm = vm()

        vm.atenderAlerta("A-1")

        coVerify { alertaDao.marcarComoAtendida("A-1") }
    }
}