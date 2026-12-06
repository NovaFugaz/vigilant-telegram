package com.bexai.bexaiinventory.data.repository

import android.content.Context
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.dao.AlertaDao
import com.bexai.bexaiinventory.data.local.dao.ConteoFisicoDao
import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.dao.SucursalDao
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.ReporteApiService
import com.bexai.bexaiinventory.data.remote.dto.BalanceAnioVsMesDto
import com.bexai.bexaiinventory.data.remote.dto.CapacidadCentroDto
import com.bexai.bexaiinventory.data.remote.dto.ReporteGerencialSummaryDto
import com.bexai.bexaiinventory.data.remote.dto.ReporteItemTiendaDto
import com.bexai.bexaiinventory.domain.model.BalanceAnioVsMes
import com.bexai.bexaiinventory.domain.model.CapacidadCentro
import com.bexai.bexaiinventory.domain.model.ReporteItemTienda
import com.bexai.bexaiinventory.httpError
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import retrofit2.Response

class GerenciaRepositoryTest {

    private val api = mockk<ReporteApiService>()
    private val productoDao = mockk<ProductoDao>()
    private val conteoFisicoDao = mockk<ConteoFisicoDao>()
    private val alertaDao = mockk<AlertaDao>()
    private val sucursalDao = mockk<SucursalDao>()

    @AfterEach
    fun tearDown() {
        HiltTestSupport.liberar()
    }

    private fun repo() = GerenciaRepository(
        productoDao = productoDao,
        conteoFisicoDao = conteoFisicoDao,
        alertaDao = alertaDao,
        sucursalDao = sucursalDao,
        reporteApiService = api
    )

    @Test
    fun `constructor con todos los daos crea instancia correctamente`() {
        val repository = GerenciaRepository(
            productoDao = productoDao,
            conteoFisicoDao = conteoFisicoDao,
            alertaDao = alertaDao,
            sucursalDao = sucursalDao,
            reporteApiService = api
        )
        repository shouldNotBe null
    }

    // Summary

    @Test
    fun `summary mapea el DTO y completa los valores fijos del repositorio`() = runTest {
        coEvery { api.getSummary() } returns Response.success(
            ReporteGerencialSummaryDto(
                totalSucursales = 4,
                unidadesTotales = 1234L,
                valorInventarioTotal = 9_500_000.0,
                skusEnQuiebre = 7,
                alertasCriticas = 3
            )
        )

        val summary = repo().obtenerSummaryGerencial().first()

        summary.valorStockTotal shouldBe 9_500_000.0
        summary.capacidadStockUnidades shouldBe 1234
        summary.unidadesRedTotales shouldBe 1234
        summary.sucursalesActivas shouldBe 4
        summary.alertasCriticasCount shouldBe 3
        summary.alertasQuiebresCount shouldBe 7
        summary.capacidadRedTotales shouldBe 5000
        summary.porcentajeOcupacionRed shouldBe 82
        summary.porcentajeCuadratura shouldBe 98.4
        summary.variacionCuadratura shouldBe 0.6
        summary.metaCuadratura shouldBe 99.0
    }

    @Test
    fun `summary con campos nulos usa ceros`() = runTest {
        coEvery { api.getSummary() } returns Response.success(
            ReporteGerencialSummaryDto(
                totalSucursales = null, unidadesTotales = null, valorInventarioTotal = null,
                skusEnQuiebre = null, alertasCriticas = null
            )
        )

        val summary = repo().obtenerSummaryGerencial().first()

        summary.valorStockTotal shouldBe 0.0
        summary.capacidadStockUnidades shouldBe 0
        summary.sucursalesActivas shouldBe 0
        summary.alertasCriticasCount shouldBe 0
        summary.alertasQuiebresCount shouldBe 0
    }

    @Test
    fun `summary cae al mock con error HTTP, cuerpo vacio, excepcion o sin api`() = runTest {
        coEvery { api.getSummary() } returns httpError(500)
        repo().obtenerSummaryGerencial().first() shouldBe MockData.summaryGerencialInicial

        coEvery { api.getSummary() } returns Response.success<ReporteGerencialSummaryDto>(null)
        repo().obtenerSummaryGerencial().first() shouldBe MockData.summaryGerencialInicial

        coEvery { api.getSummary() } throws RuntimeException("sin red")
        repo().obtenerSummaryGerencial().first() shouldBe MockData.summaryGerencialInicial

        GerenciaRepository().obtenerSummaryGerencial().first() shouldBe MockData.summaryGerencialInicial
    }

    @Test
    fun `summary con contexto resuelve via Hilt o cae a mock si falla`() = runTest {
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.reporteApiService() } returns api
        coEvery { api.getSummary() } returns Response.success(
            ReporteGerencialSummaryDto(totalSucursales = 5)
        )
        val context = mockk<Context>(relaxed = true)
        val repository = GerenciaRepository()

        repository.obtenerSummaryGerencial(context).first().sucursalesActivas shouldBe 5

        HiltTestSupport.sinEntryPoint()
        GerenciaRepository().obtenerSummaryGerencial(context).first() shouldBe MockData.summaryGerencialInicial
    }

    // Capacidad de centros

    @Test
    fun `capacidad de centros mapea cada DTO`() = runTest {
        coEvery { api.getCapacidadCentros() } returns Response.success(
            listOf(CapacidadCentroDto(sucursalId = 5L, nombreSucursal = "Central", unidadesAlmacenadas = 40L, capacidadMaximaUnidades = 80L, porcentajeOcupacion = 50.0))
        )

        repo().obtenerCapacidadCentros().first() shouldBe
                listOf(CapacidadCentro(5, "Central", 40, 80, 50, "#4CAF50"))
    }

    @Test
    fun `capacidad de centros usa valores por defecto cuando faltan datos`() = runTest {
        val vacio = CapacidadCentroDto(
            sucursalId = null, nombreSucursal = null, unidadesAlmacenadas = null, capacidadMaximaUnidades = null, porcentajeOcupacion = null
        )
        coEvery { api.getCapacidadCentros() } returns Response.success(listOf(vacio, vacio))

        repo().obtenerCapacidadCentros().first() shouldBe listOf(
            CapacidadCentro(1, "Sucursal 1", 0, 100, 0, "#4CAF50"),
            CapacidadCentro(2, "Sucursal 2", 0, 100, 0, "#4CAF50")
        )
    }

    @Test
    fun `capacidad de centros cae al mock con lista vacia, error o excepcion`() = runTest {
        coEvery { api.getCapacidadCentros() } returns Response.success(emptyList())
        repo().obtenerCapacidadCentros().first() shouldBe MockData.capacidadesCentrosIniciales

        coEvery { api.getCapacidadCentros() } returns Response.success<List<CapacidadCentroDto>>(null)
        repo().obtenerCapacidadCentros().first() shouldBe MockData.capacidadesCentrosIniciales

        coEvery { api.getCapacidadCentros() } returns httpError(404)
        repo().obtenerCapacidadCentros().first() shouldBe MockData.capacidadesCentrosIniciales

        coEvery { api.getCapacidadCentros() } throws RuntimeException("timeout")
        repo().obtenerCapacidadCentros().first() shouldBe MockData.capacidadesCentrosIniciales

        GerenciaRepository().obtenerCapacidadCentros().first() shouldBe MockData.capacidadesCentrosIniciales
    }

    @Test
    fun `capacidad de centros con contexto resuelve via Hilt o cae a mock`() = runTest {
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.reporteApiService() } returns api
        coEvery { api.getCapacidadCentros() } returns Response.success(
            listOf(CapacidadCentroDto(sucursalId = 1L, nombreSucursal = "Centro 1"))
        )
        val context = mockk<Context>(relaxed = true)
        val repository = GerenciaRepository()

        repository.obtenerCapacidadCentros(context).first().first().nombre shouldBe "Centro 1"

        HiltTestSupport.sinEntryPoint()
        GerenciaRepository().obtenerCapacidadCentros(context).first() shouldBe MockData.capacidadesCentrosIniciales
    }

    // Reporte por tienda

    @Test
    fun `reporte de tiendas mapea cada DTO con nombres de campos backend`() = runTest {
        coEvery { api.getTiendas() } returns Response.success(
            listOf(
                ReporteItemTiendaDto(
                    sucursalId = 3L,
                    nombreSucursal = "Viña",
                    valorInventario = 1000.0,
                    unidadesTotales = 10L,
                    mermaValorizadaMes = 50.0,
                    skusBajoMinimo = 2,
                    porcentajeDescalce = 1.5,
                    montoDescalce = 15.0,
                    skusEnQuiebre = 4
                )
            )
        )

        repo().obtenerReporteTiendas().first() shouldBe
                listOf(ReporteItemTienda(3, "Viña", 1000.0, 10, 50.0, 2, 1.5, 15.0, 4))
    }

    @Test
    fun `reporte de tiendas usa valores por defecto cuando faltan datos`() = runTest {
        val vacio = ReporteItemTiendaDto(
            sucursalId = null, nombreSucursal = null, valorInventario = null, unidadesTotales = null,
            mermaValorizadaMes = null, cantidadMermas = null, porcentajeDescalce = null,
            montoDescalce = null, skusEnQuiebre = null
        )
        coEvery { api.getTiendas() } returns Response.success(listOf(vacio, vacio))

        repo().obtenerReporteTiendas().first() shouldBe listOf(
            ReporteItemTienda(1, "Tienda 1", 0.0, 0, 0.0, 0, 0.0, 0.0, 0),
            ReporteItemTienda(2, "Tienda 2", 0.0, 0, 0.0, 0, 0.0, 0.0, 0)
        )
    }

    @Test
    fun `reporte de tiendas cae al mock con lista vacia, error o excepcion`() = runTest {
        coEvery { api.getTiendas() } returns Response.success(emptyList())
        repo().obtenerReporteTiendas().first() shouldBe MockData.reporteTiendasIniciales

        coEvery { api.getTiendas() } returns Response.success<List<ReporteItemTiendaDto>>(null)
        repo().obtenerReporteTiendas().first() shouldBe MockData.reporteTiendasIniciales

        coEvery { api.getTiendas() } returns httpError(500)
        repo().obtenerReporteTiendas().first() shouldBe MockData.reporteTiendasIniciales

        coEvery { api.getTiendas() } throws RuntimeException("sin red")
        repo().obtenerReporteTiendas().first() shouldBe MockData.reporteTiendasIniciales

        GerenciaRepository().obtenerReporteTiendas().first() shouldBe MockData.reporteTiendasIniciales
    }

    @Test
    fun `reporte de tiendas con contexto resuelve via Hilt o cae a mock`() = runTest {
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.reporteApiService() } returns api
        coEvery { api.getTiendas() } returns Response.success(
            listOf(ReporteItemTiendaDto(sucursalId = 1L, nombreSucursal = "Tienda Hilt"))
        )
        val context = mockk<Context>(relaxed = true)
        val repository = GerenciaRepository()

        repository.obtenerReporteTiendas(context).first().first().nombreTienda shouldBe "Tienda Hilt"

        HiltTestSupport.sinEntryPoint()
        GerenciaRepository().obtenerReporteTiendas(context).first() shouldBe MockData.reporteTiendasIniciales
    }

    // Balance

    @Test
    fun `balance mapea el DTO con campos backend`() = runTest {
        coEvery { api.getBalance() } returns Response.success(
            BalanceAnioVsMesDto(
                mermaValorizadaMes = 120.0, mesAnteriorValorStock = 100.0, mermaValorizadaAnio = 900.0,
                porcentajeMermaMesSobreAnio = 20.0, variacionAnioPorcentaje = 5.5
            )
        )

        repo().obtenerBalanceAnioVsMes().first() shouldBe BalanceAnioVsMes(120.0, 100.0, 900.0, 20.0, 5.5)
    }

    @Test
    fun `balance con campos nulos usa ceros`() = runTest {
        coEvery { api.getBalance() } returns Response.success(
            BalanceAnioVsMesDto(
                mermaValorizadaMes = null, mesAnteriorValorStock = null, mermaValorizadaAnio = null,
                porcentajeMermaMesSobreAnio = null, variacionAnioPorcentaje = null
            )
        )

        val balance = repo().obtenerBalanceAnioVsMes().first()
        balance shouldBe BalanceAnioVsMes(0.0, 0.0, 0.0, 0.0, 0.0)
    }

    @Test
    fun `balance cae al mock con error HTTP, cuerpo vacio o excepcion`() = runTest {
        coEvery { api.getBalance() } returns Response.success<BalanceAnioVsMesDto>(null)
        repo().obtenerBalanceAnioVsMes().first() shouldBe MockData.balanceAnioVsMesInicial

        coEvery { api.getBalance() } returns httpError(500)
        repo().obtenerBalanceAnioVsMes().first() shouldBe MockData.balanceAnioVsMesInicial

        coEvery { api.getBalance() } throws RuntimeException("sin red")
        repo().obtenerBalanceAnioVsMes().first() shouldBe MockData.balanceAnioVsMesInicial

        GerenciaRepository().obtenerBalanceAnioVsMes().first() shouldBe MockData.balanceAnioVsMesInicial
    }

    // Resolución de la API vía Hilt

    @Test
    fun `resuelve la API desde Hilt cuando no fue inyectada y la reutiliza`() = runTest {
        val entryPoint = HiltTestSupport.conEntryPoint()
        every { entryPoint.reporteApiService() } returns api
        coEvery { api.getBalance() } returns Response.success(BalanceAnioVsMesDto(mermaValorizadaMes = 100.0))
        val context = mockk<Context>(relaxed = true)
        val repo = GerenciaRepository()

        repo.obtenerBalanceAnioVsMes(context).first().mesActualValorStock shouldBe 100.0
        repo.obtenerBalanceAnioVsMes(context).first().mesActualValorStock shouldBe 100.0

        verify(exactly = 1) { entryPoint.reporteApiService() }
    }

    @Test
    fun `si Hilt no puede resolver la API usa el mock`() = runTest {
        HiltTestSupport.sinEntryPoint()
        val context = mockk<Context>(relaxed = true)

        GerenciaRepository().obtenerBalanceAnioVsMes(context).first() shouldBe MockData.balanceAnioVsMesInicial
    }
}
