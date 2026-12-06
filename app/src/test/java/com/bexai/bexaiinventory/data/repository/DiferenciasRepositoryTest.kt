package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ConteoFisicoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.ConteoFisicoRequestDto
import com.bexai.bexaiinventory.data.remote.dto.ConteoFisicoResponseDto
import com.bexai.bexaiinventory.diferencia
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import retrofit2.Response

class DiferenciasRepositoryTest {

    private val conteoDao = mockk<ConteoFisicoDao>(relaxed = true)
    private val productoDao = mockk<ProductoDao>(relaxed = true)
    private val apiService = mockk<InventoryApiService>(relaxed = true)

    @Test
    fun `seed carga conteos mock solo si la tabla esta vacia`() = runTest {
        coEvery { conteoDao.contarConteos() } returns 0
        DiferenciasRepository(conteoDao).seedConteos()
        coVerify { conteoDao.insertarConteos(MockData.conteosIniciales) }
    }

    @Test
    fun `seed no inserta si ya hay conteos`() = runTest {
        coEvery { conteoDao.contarConteos() } returns 5
        DiferenciasRepository(conteoDao).seedConteos()
        coVerify(exactly = 0) { conteoDao.insertarConteos(any()) }
    }

    @Test
    fun `obtenerDescalces delega en el DAO con la sucursal`() = runTest {
        every { conteoDao.obtenerDescalces(2) } returns flowOf(listOf(diferencia()))

        DiferenciasRepository(conteoDao).obtenerDescalces(2).first().size shouldBe 1
    }

    @Test
    fun `registrarConteo inserta el conteo e invoca API si disponible`() = runTest {
        val conteo = ConteoFisicoEntity(sku = "S1", stockTeorico = 10, conteoFisico = 8,
            motivo = "Merma / Daño", fechaIso = "2026-12-04", sucursalId = 1)

        DiferenciasRepository(conteoDao, productoDao, apiService).registrarConteo(conteo)

        coVerify { conteoDao.insertarConteo(conteo) }
        coVerify { apiService.registrarConteo(any()) }
    }

    @Test
    fun `aprobarAjuste actualiza el stock, elimina el conteo y notifica API`() = runTest {
        DiferenciasRepository(conteoDao, productoDao, apiService).aprobarAjuste(7, "S1", 8)

        coVerify { productoDao.actualizarStock("S1", 8) }
        coVerify { conteoDao.eliminarConteo(7) }
        coVerify { apiService.aprobarConteo(7L, "S1", 8) }
    }

    @Test
    fun `rechazarAjuste elimina el conteo y notifica API`() = runTest {
        DiferenciasRepository(conteoDao, productoDao, apiService).rechazarAjuste(3)

        coVerify { conteoDao.eliminarConteo(3) }
        coVerify { apiService.rechazarConteo(3L) }
    }

    @Test
    fun `syncConteosDesdeApi inserta descalces provenientes del servidor`() = runTest {
        val dto = ConteoFisicoResponseDto(
            id = 1L, sku = "S10", conteoFisico = 12, stockTeorico = 15, diferencia = -3,
            operadorCodigo = "OP-1", pasillo = "A1", motivo = "Merma", fechaIso = "2026-12-04", sucursalId = 1L
        )
        coEvery { apiService.listarConteos(1L) } returns Response.success(listOf(dto))

        val repo = DiferenciasRepository(conteoDao, productoDao, apiService)
        val res = repo.syncConteosDesdeApi(sucursalId = 1L)

        res.isSuccess shouldBe true
        coVerify { conteoDao.insertarConteos(any()) }
    }
}
