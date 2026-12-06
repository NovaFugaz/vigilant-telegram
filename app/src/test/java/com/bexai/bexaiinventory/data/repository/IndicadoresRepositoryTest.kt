package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.remote.api.IndicadoresApiService
import com.bexai.bexaiinventory.data.remote.dto.IndicadorFinancieroDto
import com.bexai.bexaiinventory.data.remote.dto.SeriePuntoDto
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class IndicadoresRepositoryTest {

    private val apiService = mockk<IndicadoresApiService>()
    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository = IndicadoresRepository(apiService, testDispatcher)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `obtenerIndicadores retorna datos del servidor correctamente`() = runTest {
        val dolarDto = IndicadorFinancieroDto(
            codigo = "dolar",
            nombre = "Dólar observado",
            serie = listOf(SeriePuntoDto(fecha = "2026-12-04", valor = 1026.10))
        )
        val ufDto = IndicadorFinancieroDto(
            codigo = "uf",
            nombre = "Unidad de fomento (UF)",
            serie = listOf(SeriePuntoDto(fecha = "2026-12-06", valor = 41481.24))
        )

        coEvery { apiService.getDolar() } returns Response.success(dolarDto)
        coEvery { apiService.getUf() } returns Response.success(ufDto)

        val result = repository.obtenerIndicadores()

        result.cargando shouldBe false
        result.error shouldBe null

        result.dolar shouldNotBe null
        result.dolar?.codigo shouldBe "dolar"
        result.dolar?.valorActual shouldBe 1026.10
        result.dolar?.fecha shouldBe "2026-12-04"

        result.uf shouldNotBe null
        result.uf?.codigo shouldBe "uf"
        result.uf?.valorActual shouldBe 41481.24
        result.uf?.fecha shouldBe "2026-12-06"
    }

    @Test
    fun `obtenerIndicadores responde con fallback en caso de error de red`() = runTest {
        coEvery { apiService.getDolar() } throws RuntimeException("Error de red de prueba")
        coEvery { apiService.getUf() } throws RuntimeException("Error de red de prueba")

        val result = repository.obtenerIndicadores()

        result.cargando shouldBe false
        result.dolar shouldNotBe null
        result.uf shouldNotBe null
        result.dolar?.valorActual shouldBe 995.50
        result.uf?.valorActual shouldBe 41350.00
    }
}
