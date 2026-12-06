package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudRecuperacionDao
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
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
class SoporteViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val db = mockk<AppDataBase>(relaxed = true)
    private val operadorDao = mockk<OperadorDao>(relaxed = true)
    private val solicitudDao = mockk<SolicitudRecuperacionDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.operadorDao() } returns operadorDao
        every { db.solicitudRecuperacionDao() } returns solicitudDao

        every { operadorDao.obtenerTodos() } returns flowOf(emptyList())
        every { solicitudDao.obtenerPendientes() } returns flowOf(emptyList())
    }

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    @Test
    fun `registrarUsuario rechaza datos vacios`() = runTest {
        val vm = SoporteViewModel(app)
        var exitoResult = true
        var msgResult = ""

        vm.registrarUsuario("", "", "12", Rol.TERRENO, 1, Turno.MANANA) { exito, msg ->
            exitoResult = exito
            msgResult = msg
        }

        exitoResult shouldBe false
        msgResult.contains("Complete todos los campos") shouldBe true
    }

    @Test
    fun `registrarUsuario con exito agrega nuevo operador`() = runTest {
        coEvery { operadorDao.findByCode("OP-2001") } returns null
        val vm = SoporteViewModel(app)
        var exitoResult = false

        vm.registrarUsuario("OP-2001", "Nuevo Operador", "123456", Rol.TERRENO, 1, Turno.MANANA) { exito, _ ->
            exitoResult = exito
        }

        exitoResult shouldBe true
        coVerify { operadorDao.agregarOperador(match { it.codigo == "OP-2001" }) }
    }

    @Test
    fun `resolverSolicitudRecuperacion actualiza pin y marca solicitud`() = runTest {
        val vm = SoporteViewModel(app)
        var callbackEjecutado = false

        vm.resolverSolicitudRecuperacion(1L, "OP-1001", "654321") {
            callbackEjecutado = true
        }

        callbackEjecutado shouldBe true
        coVerify { operadorDao.actualizarPin("OP-1001", "654321") }
        coVerify { solicitudDao.resolverSolicitud(1L, "654321") }
    }
}
