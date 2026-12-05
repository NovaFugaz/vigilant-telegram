package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.dao.JornadaDao
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.entity.Jornada
import com.bexai.bexaiinventory.data.local.entity.Sucursal
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.operador
import io.kotest.matchers.shouldBe
import io.mockk.*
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
class SeleccionViewModelTest {

    private val db = mockk<AppDataBase>()
    private val sucursalDao = mockk<SucursalDao>(relaxed = true)
    private val jornadaDao = mockk<JornadaDao>(relaxed = true)
    private val operadorDao = mockk<OperadorDao>(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
        every { db.sucursalDao() } returns sucursalDao
        every { db.jornadaDao() } returns jornadaDao
        every { db.operadorDao() } returns operadorDao
        coEvery { sucursalDao.contarSucursal() } returns 4
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
        Dispatchers.resetMain()
    }

    private fun vm() = SeleccionViewModel(mockk<Application>(relaxed = true))

    private fun operadorConSucursal() {
        coEvery { operadorDao.findByCode("OP-1") } returns operador("OP-1", Rol.BODEGA)
        coEvery { sucursalDao.obtenerPorId(1) } returns Sucursal(1, "Bodega Central", "Calle 1")
    }

    @Test
    fun `estado inicial sin asignacion ni error`() = runTest {
        val vm = vm()

        vm.asignacion shouldBe null
        vm.error shouldBe null
        vm.puedeComenzar shouldBe false
    }

    @Test
    fun `cargar arma la asignacion con sucursal, turno y rol del operador`() = runTest {
        operadorConSucursal()
        val vm = vm()

        vm.cargar("OP-1")

        vm.asignacion shouldBe AsignacionUi(
            sucursalId = 1,
            sucursalNombre = "Bodega Central",
            direccion = "Calle 1",
            turno = Turno.MANANA,
            rol = Rol.BODEGA
        )
        vm.error shouldBe null
        vm.puedeComenzar shouldBe true
    }

    @Test
    fun `cargar con operador inexistente informa que no hay centro asignado`() = runTest {
        coEvery { operadorDao.findByCode("NOPE") } returns null
        val vm = vm()

        vm.cargar("NOPE")

        vm.asignacion shouldBe null
        vm.error shouldBe "No tienes un centro de trabajo asignado. Contacta a tu supervisor."
        vm.puedeComenzar shouldBe false
    }

    @Test
    fun `cargar con sucursal inexistente informa que no hay centro asignado`() = runTest {
        coEvery { operadorDao.findByCode("OP-1") } returns operador("OP-1")
        coEvery { sucursalDao.obtenerPorId(1) } returns null
        val vm = vm()

        vm.cargar("OP-1")

        vm.asignacion shouldBe null
        vm.error shouldBe "No tienes un centro de trabajo asignado. Contacta a tu supervisor."
    }

    @Test
    fun `cargar siembra sucursales y jornadas si la tabla esta vacia`() = runTest {
        coEvery { sucursalDao.contarSucursal() } returns 0
        operadorConSucursal()

        vm().cargar("OP-1")

        coVerify { sucursalDao.agregarSucursal(any()) }
        coVerify(exactly = MockData.jornadasIniciales.size) { jornadaDao.guardarJornada(any()) }
    }

    @Test
    fun `comenzar sin asignacion no hace nada`() = runTest {
        var llamado = false

        vm().comenzar("OP-1") { llamado = true }

        llamado shouldBe false
        coVerify(exactly = 0) { jornadaDao.guardarJornada(any()) }
    }

    @Test
    fun `comenzar guarda la jornada y avisa el rol para navegar`() = runTest {
        operadorConSucursal()
        val vm = vm()
        vm.cargar("OP-1")
        var rolRecibido: Rol? = null

        vm.comenzar("OP-1") { rolRecibido = it }

        coVerify { jornadaDao.guardarJornada(Jornada("OP-1", 1, Turno.MANANA)) }
        rolRecibido shouldBe Rol.BODEGA
    }
}