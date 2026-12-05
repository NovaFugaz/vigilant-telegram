package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.JornadaDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.entity.JornadaDetalle
import com.bexai.bexaiinventory.domain.model.Turno
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JornadaViewModelTest {

    private val db = mockk<AppDataBase>()
    private val sucursalDao = mockk<SucursalDao>(relaxed = true)
    private val jornadaDao = mockk<JornadaDao>(relaxed = true)
    private val detalle = JornadaDetalle("OP-1", "Bodega Central", Turno.MANANA)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.sucursalDao() } returns sucursalDao
        every { db.jornadaDao() } returns jornadaDao
        every { jornadaDao.obtenerJornadaActual(any()) } returns flowOf(null)
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm(codigo: String? = "OP-1"): JornadaViewModel {
        val handle = mockk<SavedStateHandle>()
        every { handle.get<String>("codigo") } returns codigo
        return JornadaViewModel(mockk<Application>(relaxed = true), handle)
    }

    private fun TestScope.observar(vm: JornadaViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect { } }
    }

    @Test
    fun `toma el codigo del operador desde el SavedStateHandle`() = runTest {
        vm("OP-1").codigo shouldBe "OP-1"
    }

    @Test
    fun `sin codigo en los argumentos usa cadena vacia`() = runTest {
        vm(codigo = null).codigo shouldBe ""
    }

    @Test
    fun `estado inicial es Cargando hasta que alguien observa`() = runTest {
        vm().estado.value shouldBe JornadaEstado.Cargando
    }

    @Test
    fun `sin jornada en Room el estado es SinJornada`() = runTest {
        val vm = vm()
        observar(vm)

        vm.estado.value shouldBe JornadaEstado.SinJornada
    }

    @Test
    fun `con jornada en Room el estado es Iniciada con el detalle`() = runTest {
        every { jornadaDao.obtenerJornadaActual("OP-1") } returns flowOf(detalle)
        val vm = vm()
        observar(vm)

        vm.estado.value shouldBe JornadaEstado.Iniciada(detalle)
    }

    @Test
    fun `el estado reacciona cuando la jornada termina`() = runTest {
        val jornada = MutableStateFlow<JornadaDetalle?>(detalle)
        every { jornadaDao.obtenerJornadaActual("OP-1") } returns jornada
        val vm = vm()
        observar(vm)
        vm.estado.value shouldBe JornadaEstado.Iniciada(detalle)

        jornada.value = null

        vm.estado.value shouldBe JornadaEstado.SinJornada
    }

    @Test
    fun `terminarJornada elimina la jornada del operador`() = runTest {
        vm("OP-1").terminarJornada()

        coVerify { jornadaDao.terminarJornada("OP-1") }
    }
}