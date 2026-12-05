package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ConteoFisicoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.diferencia
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class DiferenciasRepositoryTest {

    private val conteoDao = mockk<ConteoFisicoDao>(relaxed = true)
    private val productoDao = mockk<ProductoDao>(relaxed = true)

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
    fun `registrarConteo inserta el conteo`() = runTest {
        val conteo = ConteoFisicoEntity(sku = "S1", stockTeorico = 10, conteoFisico = 8,
            motivo = "Merma / Daño", fechaIso = "2026-12-04", sucursalId = 1)

        DiferenciasRepository(conteoDao).registrarConteo(conteo)

        coVerify { conteoDao.insertarConteo(conteo) }
    }

    @Test
    fun `aprobarAjuste actualiza el stock y elimina el conteo`() = runTest {
        DiferenciasRepository(conteoDao, productoDao).aprobarAjuste(7, "S1", 8)

        coVerify { productoDao.actualizarStock("S1", 8) }
        coVerify { conteoDao.eliminarConteo(7) }
    }

    @Test
    fun `aprobarAjuste sin productoDao igual elimina el conteo`() = runTest {
        DiferenciasRepository(conteoDao, null).aprobarAjuste(7, "S1", 8)

        coVerify { conteoDao.eliminarConteo(7) }
    }

    @Test
    fun `rechazarAjuste solo elimina el conteo`() = runTest {
        DiferenciasRepository(conteoDao, productoDao).rechazarAjuste(3)

        coVerify { conteoDao.eliminarConteo(3) }
        coVerify(exactly = 0) { productoDao.actualizarStock(any(), any()) }
    }
}