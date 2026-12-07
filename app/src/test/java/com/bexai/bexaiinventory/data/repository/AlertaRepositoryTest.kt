package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.alertaEntity
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.AlertaResponseDto
import com.bexai.bexaiinventory.domain.model.SeveridadAlerta
import com.bexai.bexaiinventory.httpError
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Test
import retrofit2.Response

class AlertaRepositoryTest {

    private val dao = mockk<AlertaDao>(relaxed = true)
    private val api = mockk<InventoryApiService>()

    private fun dtoVacio(id: String) =
        AlertaResponseDto(id, null, null, null, null, null, null, null, null, null)

    @Test
    fun `sync guarda alertas del servidor con valores por defecto`() = runTest {
        coEvery { api.listarAlertas(any()) } returns Response.success(listOf(dtoVacio("A-1")))

        val result = AlertaRepository(dao, api).syncAlertasDesdeApi()

        result.isSuccess shouldBe true
        val slot = slot<List<AlertaEntity>>()
        coVerify { dao.insertarAlertas(capture(slot)) }
        with(slot.captured.single()) {
            id shouldBe "A-1"
            tituloAlerta shouldBe "Alerta"
            severidadAlerta shouldBe "ADVERTENCIA_PREVENTIVA"
            fechaIso shouldBe "2026-12-04"
            horaIso shouldBe "15:00:00"
            atendida shouldBe false
        }
    }

    @Test
    fun `sync preserva fechaIso y horaIso reales del servidor`() = runTest {
        val dto = dtoVacio("A-2").copy(fechaIso = "2026-05-10", horaIso = "09:45:12")
        coEvery { api.listarAlertas(any()) } returns Response.success(listOf(dto))

        val result = AlertaRepository(dao, api).syncAlertasDesdeApi()

        result.isSuccess shouldBe true
        val slot = slot<List<AlertaEntity>>()
        coVerify { dao.insertarAlertas(capture(slot)) }
        with(slot.captured.single()) {
            fechaIso shouldBe "2026-05-10"
            horaIso shouldBe "09:45:12"
        }
    }

    @Test
    fun `sync con lista vacia es exitoso y no inserta`() = runTest {
        coEvery { api.listarAlertas(any()) } returns Response.success(emptyList())

        AlertaRepository(dao, api).syncAlertasDesdeApi().isSuccess shouldBe true
        coVerify(exactly = 0) { dao.insertarAlertas(any()) }
    }

    @Test
    fun `sync con error HTTP devuelve failure`() = runTest {
        coEvery { api.listarAlertas(any()) } returns httpError(500)

        AlertaRepository(dao, api).syncAlertasDesdeApi().isFailure shouldBe true
    }

    @Test
    fun `sync sin api disponible devuelve failure`() = runTest {
        AlertaRepository(dao, null).syncAlertasDesdeApi().isFailure shouldBe true
    }

    @Test
    fun `sync con excepcion de red devuelve failure`() = runTest {
        coEvery { api.listarAlertas(any()) } throws RuntimeException("sin red")

        AlertaRepository(dao, api).syncAlertasDesdeApi().isFailure shouldBe true
    }

    @Test
    fun `seed inserta datos mock si la api falla y Room esta vacio`() = runTest {
        coEvery { dao.contarAlertas() } returns 0

        AlertaRepository(dao, null).seedAlertas()

        coVerify { dao.insertarAlertas(MockData.alertasIniciales) }
    }

    @Test
    fun `seed no pisa datos existentes si la api falla`() = runTest {
        coEvery { dao.contarAlertas() } returns 3

        AlertaRepository(dao, null).seedAlertas()

        coVerify(exactly = 0) { dao.insertarAlertas(any()) }
    }

    @Test
    fun `obtenerAlertas mapea a dominio y usa defaults ante datos invalidos`() = runTest {
        val entity = alertaEntity(severidad = "XYZ").copy(fechaIso = "mala", horaIso = "mala")
        every { dao.obtenerTodasLasAlertas() } returns flowOf(listOf(entity))

        val alerta = AlertaRepository(dao).obtenerAlertas().first().single()

        alerta.severidad shouldBe SeveridadAlerta.ADVERTENCIA_PREVENTIVA
        alerta.fecha shouldBe LocalDate(2026, 12, 4)
        alerta.hora shouldBe LocalTime(15, 0, 0)
    }

    @Test
    fun `obtenerAlertas respeta severidad y fecha validas`() = runTest {
        every { dao.obtenerTodasLasAlertas() } returns flowOf(listOf(alertaEntity(severidad = "DESCALCE_CONTEO")))

        val alerta = AlertaRepository(dao).obtenerAlertas().first().single()

        alerta.severidad shouldBe SeveridadAlerta.DESCALCE_CONTEO
        alerta.hora shouldBe LocalTime(10, 30, 0)
    }

    @Test
    fun `atenderAlerta marca en Room y avisa al servidor`() = runTest {
        coEvery { api.atenderAlerta("A-1") } returns Response.success<AlertaResponseDto>(null)

        AlertaRepository(dao, api).atenderAlerta("A-1")

        coVerify { dao.marcarComoAtendida("A-1") }
        coVerify { api.atenderAlerta("A-1") }
    }

    @Test
    fun `atenderAlerta no falla si el servidor no responde`() = runTest {
        coEvery { api.atenderAlerta(any()) } throws RuntimeException("sin red")

        AlertaRepository(dao, api).atenderAlerta("A-1")

        coVerify { dao.marcarComoAtendida("A-1") }
    }

    @Test
    fun `eliminarAlerta borra en Room y avisa al servidor`() = runTest {
        coEvery { api.eliminarAlerta("A-1") } returns Response.success(Unit)

        AlertaRepository(dao, api).eliminarAlerta("A-1")

        coVerify { dao.eliminarAlerta("A-1") }
        coVerify { api.eliminarAlerta("A-1") }
    }

    @Test
    fun `eliminarAlerta no falla si el servidor no responde`() = runTest {
        coEvery { api.eliminarAlerta(any()) } throws RuntimeException("sin red")

        AlertaRepository(dao, api).eliminarAlerta("A-1")

        coVerify { dao.eliminarAlerta("A-1") }
    }

}