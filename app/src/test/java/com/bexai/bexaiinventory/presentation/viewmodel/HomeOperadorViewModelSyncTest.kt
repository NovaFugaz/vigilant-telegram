package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.MetricasJornadaDto
import com.bexai.bexaiinventory.data.remote.dto.TareaDto
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeOperadorViewModelSyncTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val db = mockk<AppDataBase>()
    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)
    private val api = mockk<InventoryApiService>()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.metricasJornadaDao() } returns metricasDao
        every { db.tareaDao() } returns tareaDao
        every { metricasDao.obtener(any()) } returns flowOf(null)
        every { tareaDao.obtenerPorOperador(any()) } returns flowOf(emptyList())
        coEvery { metricasDao.contar(any()) } returns 1
        coEvery { tareaDao.contar(any()) } returns 1
        coEvery { tareaDao.idLocalDeRemota(any()) } returns null
        coEvery { tareaDao.entregarPendientes(any()) } returns 0
        coEvery { tareaDao.titulosPendientes(any()) } returns emptyList()

        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.inventoryApiService() } returns api
        coEvery { api.obtenerMetricasJornada(any()) } returns
                Response.success(MetricasJornadaDto(2, 2, 2, 0, 2))
        coEvery { api.listarTareas(any()) } returns Response.success(emptyList<TareaDto>())
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        runCatching { Dispatchers.resetMain() }
    }

    private fun vm(codigo: String = "OP-1001") =
        HomeOperadorViewModel(mockk<Application>(relaxed = true), codigo)

    private fun TestScope.observar(vm: HomeOperadorViewModel) {
        backgroundScope.launch { vm.uiState.collect { } }
    }

    private fun tareaDto(id: Long) = TareaDto(
        id = id, operadorCodigo = "OP-1001", titulo = "Tarea $id", detalle = "detalle",
        accion = "INICIAR", tipo = "CONTEO", sucursalId = 1L, pasillo = "B-04", completada = false
    )

    @Test
    fun `al crearse pide metricas y tareas al backend y guarda las metricas`() = runTest {
        vm("OP-1001")

        coVerify(exactly = 1) { api.obtenerMetricasJornada("OP-1001") }
        coVerify(exactly = 1) { api.listarTareas("OP-1001") }
        coVerify { metricasDao.guardar(MetricasJornadaEntity("OP-1001", 2, 2, 2, 0, 2)) }
    }

    @Test
    fun `si el backend responde no usa el seed del mock aunque Room este vacio`() = runTest {
        coEvery { metricasDao.contar("OP-1001") } returns 0
        coEvery { tareaDao.contar("OP-1001") } returns 0

        vm("OP-1001")

        coVerify(exactly = 0) { metricasDao.guardar(MockData.metricasIniciales("OP-1001")) }
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `sin red y sin datos locales siembra el mock para poder trabajar offline`() = runTest {
        coEvery { api.obtenerMetricasJornada(any()) } throws IOException("sin red")
        coEvery { api.listarTareas(any()) } throws IOException("sin red")
        coEvery { metricasDao.contar("OP-1004") } returns 0
        coEvery { tareaDao.contar("OP-1004") } returns 0

        vm("OP-1004")

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1004")) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }


    @Test
    fun `cargando pasa a false cuando termina la carga del backend`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { api.obtenerMetricasJornada(any()) } coAnswers {
            gate.await()
            Response.success(MetricasJornadaDto(2, 2, 2, 0, 2))
        }
        val vm = vm()
        observar(vm)

        vm.uiState.value.cargando shouldBe true    // esperando al backend

        gate.complete(Unit)
        advanceUntilIdle()

        vm.uiState.value.cargando shouldBe false
    }

    @Test
    fun `cargando termina aunque el backend falle`() = runTest {
        coEvery { api.obtenerMetricasJornada(any()) } throws IOException("sin red")
        coEvery { api.listarTareas(any()) } throws IOException("sin red")
        val vm = vm()
        observar(vm)

        advanceUntilIdle()

        vm.uiState.value.cargando shouldBe false
    }

    @Test
    fun `refrescarTareas con backend informa las tareas nuevas sin simular con el mock`() = runTest {
        coEvery { api.listarTareas(any()) } returns Response.success(listOf(tareaDto(1), tareaDto(2)))
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        advanceUntilIdle()

        vm.uiState.value.syncInfo.mensajeEstado shouldBe "Llegaron 2 tareas nuevas"
        coVerify(exactly = 0) { tareaDao.insertar(any()) }
    }

    @Test
    fun `refrescarTareas con backend sin novedades lo informa`() = runTest {
        coEvery { tareaDao.idLocalDeRemota(any()) } returns 9          // ya existen en Room
        coEvery { api.listarTareas(any()) } returns Response.success(listOf(tareaDto(1), tareaDto(2)))
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        advanceUntilIdle()

        vm.uiState.value.syncInfo.mensajeEstado shouldBe "Sin novedades"
        coVerify(exactly = 0) { tareaDao.insertarUna(any()) }
    }

    @Test
    fun `refrescarTareas tambien vuelve a pedir las metricas`() = runTest {
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        advanceUntilIdle()

        coVerify(exactly = 2) { api.obtenerMetricasJornada("OP-1001") }
    }
}