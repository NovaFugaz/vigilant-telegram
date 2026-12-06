package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.MutableCreationExtras
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.MetricasJornadaDao
import com.bexai.bexaiinventory.data.local.dao.TareaDao
import com.bexai.bexaiinventory.data.local.entity.MetricasJornadaEntity
import com.bexai.bexaiinventory.data.local.entity.TareaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.MetricasJornada
import com.bexai.bexaiinventory.domain.model.TipoTarea
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.*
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
import com.bexai.bexaiinventory.HiltTestSupport

@OptIn(ExperimentalCoroutinesApi::class)
class HomeOperadorViewModelTest {

    private val db = mockk<AppDataBase>()
    private val metricasDao = mockk<MetricasJornadaDao>(relaxed = true)
    private val tareaDao = mockk<TareaDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.metricasJornadaDao() } returns metricasDao
        every { db.tareaDao() } returns tareaDao
        every { metricasDao.obtener(any()) } returns flowOf(null)
        every { tareaDao.obtenerPorOperador(any()) } returns flowOf(emptyList())
        coEvery { metricasDao.contar(any()) } returns 1
        coEvery { tareaDao.contar(any()) } returns 1
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm(codigo: String = "OP-1") =
        HomeOperadorViewModel(mockk<Application>(relaxed = true), codigo)
    private fun TestScope.observar(vm: HomeOperadorViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect { } }
    }

    //  Estado

    @Test
    fun `estado inicial antes de suscribirse es el valor por defecto`() = runTest {
        vm().uiState.value shouldBe HomeOperadorUiState()
    }

    @Test
    fun `sin datos en Room expone metricas en cero y sin tareas`() = runTest {
        val vm = vm()
        observar(vm)

        with(vm.uiState.value) {
            metricas shouldBe MetricasJornada()
            tareas shouldBe emptyList()
            mostrarAvisoEncargado shouldBe false
        }
    }

    @Test
    fun `expone metricas y tareas del operador`() = runTest {
        every { metricasDao.obtener("OP-1004") } returns
                flowOf(MetricasJornadaEntity("OP-1004", 92, 7, 0, 7, 8))
        every { tareaDao.obtenerPorOperador("OP-1004") } returns flowOf(
            listOf(
                TareaEntity(
                    id = 1, operadorCodigo = "OP-1004", titulo = "Conteo Pasillo: A-12", detalle = "0 / 1",
                    accion = AccionTarea.INICIAR, tipo = TipoTarea.CONTEO, pasillo = "A-12"
                )
            )
        )
        val vm = vm("OP-1004")
        observar(vm)

        vm.uiState.value.metricas shouldBe MetricasJornada(92, 7, 0, 7, 8)
        vm.uiState.value.tareas.single().titulo shouldBe "Conteo Pasillo: A-12"
    }

    //  Init / acciones

    @Test
    fun `al crearse siembra los datos de prueba si el operador no tiene metricas`() = runTest {
        coEvery { metricasDao.contar("OP-1004") } returns 0
        coEvery { tareaDao.contar("OP-1004") } returns 0

        vm("OP-1004")
        advanceUntilIdle()

        coVerify { metricasDao.guardar(MockData.metricasIniciales("OP-1004")) }
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `al crearse no siembra si ya hay datos`() = runTest {
        vm("OP-1004")
        advanceUntilIdle()

        coVerify(exactly = 0) { metricasDao.guardar(any()) }
    }

    @Test
    fun `iniciarTarea marca la tarea en curso`() = runTest {
        vm().iniciarTarea(5)

        coVerify { tareaDao.marcarEnCurso(5) }
    }

    //  Refrescar

    @Test
    fun `refrescar informa las tareas que llegaron de alertas`() = runTest {
        coEvery { tareaDao.entregarPendientes("OP-1") } returns 2
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        vm.uiState.value.syncInfo.isSincronizando shouldBe true

        advanceUntilIdle()

        with(vm.uiState.value.syncInfo) {
            isSincronizando shouldBe false
            mensajeEstado shouldBe "Llegaron 2 tareas nuevas"
            ultimaSincronizacion shouldNotBe null
        }
    }

    @Test
    fun `refrescar sin novedades lo informa`() = runTest {
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        advanceUntilIdle()

        vm.uiState.value.syncInfo.mensajeEstado shouldBe "Sin novedades"
    }

    @Test
    fun `refrescar suma las tareas nuevas del mock`() = runTest {
        val esperadas = MockData.tareasIniciales("OP-1004").size
        val vm = vm("OP-1004")
        observar(vm)

        vm.refrescarTareas()
        advanceUntilIdle()

        vm.uiState.value.syncInfo.mensajeEstado shouldBe "Llegaron $esperadas tareas nuevas"
        coVerify { tareaDao.insertar(MockData.tareasIniciales("OP-1004")) }
    }

    @Test
    fun `refrescar mientras ya sincroniza se ignora`() = runTest {
        val vm = vm()
        observar(vm)

        vm.refrescarTareas()
        vm.refrescarTareas()
        advanceUntilIdle()

        coVerify(exactly = 1) { tareaDao.eliminarCompletadas("OP-1") }
    }

    @Test
    fun `al quinto refresco se muestra el aviso al encargado y se puede cerrar`() = runTest {
        val vm = vm()
        observar(vm)

        repeat(4) {
            vm.refrescarTareas()
            advanceUntilIdle()
        }
        vm.uiState.value.mostrarAvisoEncargado shouldBe false

        vm.refrescarTareas()
        advanceUntilIdle()
        vm.uiState.value.mostrarAvisoEncargado shouldBe true

        vm.cerrarAviso()
        vm.uiState.value.mostrarAvisoEncargado shouldBe false
    }

    @Test
    fun `factory crea el ViewModel con la Application y el codigo`() {
        val extras = MutableCreationExtras().apply {
            this[APPLICATION_KEY] = mockk<Application>(relaxed = true)
        }

        val vm = HomeOperadorViewModel.factory("OP-9").create(HomeOperadorViewModel::class.java, extras)

        vm.shouldBeInstanceOf<HomeOperadorViewModel>()
        verify { metricasDao.obtener("OP-9") }
    }
}