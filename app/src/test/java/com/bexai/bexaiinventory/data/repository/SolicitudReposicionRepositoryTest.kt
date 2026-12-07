package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.alertaEntity
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.SolicitudReposicionDao
import com.bexai.bexaiinventory.data.local.entity.SolicitudReposicionEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.AlertaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.AlertaResponseDto
import com.bexai.bexaiinventory.data.remote.dto.EstadoRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudResponseDto
import com.bexai.bexaiinventory.httpError
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import retrofit2.Response

class SolicitudReposicionRepositoryTest {

    private val solicitudDao = mockk<SolicitudReposicionDao>(relaxed = true)
    private val alertaDao = mockk<AlertaDao>(relaxed = true)
    private val api = mockk<InventoryApiService>()

    private val solicitud = SolicitudReposicionEntity(
        sku = "S1", nombreProducto = "Leche", cantidad = 5, destino = "Bodega Central",
        prioridad = "Urgente", observacion = "obs", fechaIso = "2026-12-04", sucursalId = 2
    )

    private fun repo(api: InventoryApiService? = this.api) =
        SolicitudReposicionRepository(solicitudDao, alertaDao, api)

    @Test
    fun `emitirSolicitud guarda en Room y envia el DTO correcto`() = runTest {
        coEvery { api.emitirSolicitud(any()) } returns Response.success<SolicitudResponseDto>(null)

        repo().emitirSolicitud(solicitud)

        coVerify { solicitudDao.insertarSolicitud(solicitud) }
        val slot = slot<SolicitudRequestDto>()
        coVerify { api.emitirSolicitud(capture(slot)) }
        with(slot.captured) {
            sku shouldBe "S1"
            cantidad shouldBe 5
            prioridad shouldBe "Urgente"
            sucursalId shouldBe 2L
        }
    }

    @Test
    fun `emitirSolicitud guarda en Room con el id remoto cuando el servidor responde con DTO`() = runTest {
        val remoto = SolicitudResponseDto(
            id = 77L,
            sku = "S1",
            nombreProducto = "Leche",
            cantidad = 5,
            destino = "Bodega Central",
            prioridad = "Urgente",
            observacion = "obs",
            estado = "Pendiente",
            fechaIso = "2026-12-06",
            sucursalId = 2L
        )
        coEvery { api.emitirSolicitud(any()) } returns Response.success(remoto)

        repo().emitirSolicitud(solicitud)

        val slot = slot<SolicitudReposicionEntity>()
        coVerify { solicitudDao.insertarSolicitud(capture(slot)) }
        slot.captured.id shouldBe 77
        slot.captured.fechaIso shouldBe "2026-12-06"
    }

    @Test
    fun `emitirSolicitud no propaga errores de red y conserva el dato local`() = runTest {
        coEvery { api.emitirSolicitud(any()) } throws RuntimeException("sin red")

        repo().emitirSolicitud(solicitud)

        coVerify { solicitudDao.insertarSolicitud(solicitud) }
    }

    @Test
    fun `emitirSolicitud sin api solo guarda local`() = runTest {
        repo(null).emitirSolicitud(solicitud)

        coVerify { solicitudDao.insertarSolicitud(solicitud) }
        coVerify(exactly = 0) { api.emitirSolicitud(any()) }
    }

    @Test
    fun `emitirAlertaManual guarda local y envia severidad al backend`() = runTest {
        coEvery { api.emitirAlerta(any()) } returns Response.success<AlertaResponseDto>(null)
        val alerta = alertaEntity(id = "ALT-1", severidad = "STOCK_CRITICO_INMINENTE")

        repo().emitirAlertaManual(alerta)

        coVerify { alertaDao.insertarAlertas(listOf(alerta)) }
        val slot = slot<AlertaRequestDto>()
        coVerify { api.emitirAlerta(capture(slot)) }
        slot.captured.severidad shouldBe "STOCK_CRITICO_INMINENTE"
    }

    @Test
    fun `emitirAlertaManual tolera fallo del backend`() = runTest {
        coEvery { api.emitirAlerta(any()) } throws RuntimeException("500")

        repo().emitirAlertaManual(alertaEntity())

        coVerify { alertaDao.insertarAlertas(any()) }
    }

    @Test
    fun `seed usa los datos del servidor y no consulta Room`() = runTest {
        val dto = SolicitudResponseDto(42L, null, null, null, null, null, null, null, null, null)
        coEvery { api.listarSolicitudes(1L) } returns Response.success(listOf(dto))

        repo().seedSolicitudes()

        val slot = slot<List<SolicitudReposicionEntity>>()
        coVerify { solicitudDao.insertarSolicitudes(capture(slot)) }
        with(slot.captured.single()) {
            id shouldBe 42
            cantidad shouldBe 1
            prioridad shouldBe "Normal"
            estado shouldBe "Pendiente"
            fechaIso shouldBe "2026-12-04"
            sucursalId shouldBe 1
        }
        coVerify(exactly = 0) { solicitudDao.contarSolicitudes() }
    }

    @Test
    fun `seed carga mock si el servidor no trae datos y Room esta vacio`() = runTest {
        coEvery { api.listarSolicitudes(any()) } returns Response.success(emptyList())
        coEvery { solicitudDao.contarSolicitudes() } returns 0

        repo().seedSolicitudes()

        coVerify { solicitudDao.insertarSolicitudes(MockData.solicitudesIniciales) }
    }

    @Test
    fun `seed no carga mock si ya hay datos y el servidor falla`() = runTest {
        coEvery { api.listarSolicitudes(any()) } returns httpError(500)
        coEvery { solicitudDao.contarSolicitudes() } returns 4

        repo().seedSolicitudes()

        coVerify(exactly = 0) { solicitudDao.insertarSolicitudes(any()) }
    }

    @Test
    fun `seed sin api carga mock cuando Room esta vacio`() = runTest {
        coEvery { solicitudDao.contarSolicitudes() } returns 0

        repo(null).seedSolicitudes()

        coVerify { solicitudDao.insertarSolicitudes(MockData.solicitudesIniciales) }
    }

    @Test
    fun `actualizarEstadoSolicitud actualiza DAO local e invoca API con EstadoRequestDto`() = runTest {
        val requestEsperado = EstadoRequestDto(estado = "Completada")
        coEvery { api.cambiarEstadoSolicitud(10L, requestEsperado) } returns Response.success<SolicitudResponseDto>(null)

        repo().actualizarEstadoSolicitud(10, "Completada")

        coVerify { solicitudDao.actualizarEstado(10, "Completada") }
        coVerify { api.cambiarEstadoSolicitud(10L, requestEsperado) }
    }

    @Test
    fun `actualizarEstadoSolicitud tolera fallo de red y mantiene estado local`() = runTest {
        coEvery { api.cambiarEstadoSolicitud(any(), any()) } throws RuntimeException("sin red")

        repo().actualizarEstadoSolicitud(10, "Completada")

        coVerify { solicitudDao.actualizarEstado(10, "Completada") }
    }
}