package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.data.local.dao.JornadaDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.entity.Jornada
import com.bexai.bexaiinventory.data.local.entity.JornadaDetalle
import com.bexai.bexaiinventory.data.local.entity.Sucursal
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.JornadaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.JornadaResponseDto
import com.bexai.bexaiinventory.domain.model.Turno
import retrofit2.Response
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class JornadaRepositoryTest {

    private val sucursalDao = mockk<SucursalDao>(relaxed = true)
    private val jornadaDao = mockk<JornadaDao>(relaxed = true)
    private val repo = JornadaRepository(sucursalDao, jornadaDao)

    @Test
    fun `sucursal expone las sucursales del DAO`() = runTest {
        val lista = listOf(Sucursal(1, "Central", "Calle 1"), Sucursal(2, "Centro", "Calle 2"))
        every { sucursalDao.obtenerTodos() } returns flowOf(lista)

        repo.sucursal().first() shouldBe lista
    }

    @Test
    fun `jornada expone el detalle de la jornada actual`() = runTest {
        val detalle = JornadaDetalle("OP-1", "Central", Turno.TARDE)
        every { jornadaDao.obtenerJornadaActual("OP-1") } returns flowOf(detalle)

        repo.jornada("OP-1").first() shouldBe detalle
    }

    @Test
    fun `jornada emite null si el operador no tiene jornada`() = runTest {
        every { jornadaDao.obtenerJornadaActual("OP-1") } returns flowOf(null)

        repo.jornada("OP-1").first() shouldBe null
    }

    @Test
    fun `terminar elimina la jornada del operador`() = runTest {
        repo.terminar("OP-1")

        coVerify { jornadaDao.terminarJornada("OP-1") }
    }

    @Test
    fun `sucursalPorId y jornadaGuardada delegan en los DAOs`() = runTest {
        val sucursal = Sucursal(2, "Centro", "Calle 2")
        val jornada = Jornada("OP-1", 2, Turno.MANANA)
        coEvery { sucursalDao.obtenerPorId(2) } returns sucursal
        coEvery { jornadaDao.obtenerJornada("OP-1") } returns jornada
        coEvery { jornadaDao.obtenerJornada("NOPE") } returns null

        repo.sucursalPorId(2) shouldBe sucursal
        repo.jornadaGuardada("OP-1") shouldBe jornada
        repo.jornadaGuardada("NOPE") shouldBe null
    }

    @Test
    fun `iniciar guarda la jornada con sucursal y turno`() = runTest {
        repo.iniciar("OP-1", 3, Turno.TARDE)

        coVerify { jornadaDao.guardarJornada(Jornada("OP-1", 3, Turno.TARDE)) }
    }

    @Test
    fun `datitos siembra sucursales y despues las jornadas la primera vez`() = runTest {
        coEvery { sucursalDao.contarSucursal() } returns 0

        repo.datitosSurcursal()

        val slot = slot<List<Sucursal>>()
        coVerify { sucursalDao.agregarSucursal(capture(slot)) }
        slot.captured.map { it.id } shouldBe listOf(1, 2, 3, 4)
        slot.captured.first().nombre shouldBe "Bodega Central Pudahuel"

        coVerify(exactly = MockData.jornadasIniciales.size) { jornadaDao.guardarJornada(any()) }
        MockData.jornadasIniciales.forEach { coVerify { jornadaDao.guardarJornada(it) } }
        coVerifyOrder {
            sucursalDao.agregarSucursal(any())
            jornadaDao.guardarJornada(any())
        }
    }

    @Test
    fun `datitos no siembra nada si ya hay sucursales`() = runTest {
        coEvery { sucursalDao.contarSucursal() } returns 4

        repo.datitosSurcursal()

        coVerify(exactly = 0) { sucursalDao.agregarSucursal(any()) }
        coVerify(exactly = 0) { jornadaDao.guardarJornada(any()) }
    }

    @Test
    fun `iniciar y terminar sincronizan con la API cuando esta disponible`() = runTest {
        val api = mockk<InventoryApiService>()
        coEvery { api.iniciarJornada(any()) } returns Response.success(JornadaResponseDto(id = 1L, activa = true))
        coEvery { api.terminarJornada(any()) } returns Response.success(JornadaResponseDto(id = 1L, activa = false))
        val repoConApi = JornadaRepository(sucursalDao, jornadaDao, api)

        repoConApi.iniciar("OP-1001", 2, Turno.TARDE)
        repoConApi.terminar("OP-1001")

        coVerify {
            api.iniciarJornada(
                JornadaRequestDto(
                    operadorCodigo = "OP-1001",
                    sucursalId = 2L,
                    turno = "TARDE"
                )
            )
        }
        coVerify { api.terminarJornada("OP-1001") }
    }
}