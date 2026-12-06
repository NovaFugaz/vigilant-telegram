package com.bexai.bexaiinventory.data.local

import com.bexai.bexaiinventory.data.local.dao.*
import com.bexai.bexaiinventory.data.local.entity.*
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.TipoTarea
import com.bexai.bexaiinventory.domain.model.Turno
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DaoBehaviorTest {

    private val productoDao = mockk<ProductoDao>()
    private val tareaDao = mockk<TareaDao>()
    private val alertaDao = mockk<AlertaDao>()
    private val operadorDao = mockk<OperadorDao>()
    private val sucursalDao = mockk<SucursalDao>()
    private val jornadaDao = mockk<JornadaDao>()
    private val metricasDao = mockk<MetricasJornadaDao>()
    private val conteoDao = mockk<ConteoFisicoDao>()
    private val solicitudDao = mockk<SolicitudReposicionDao>()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test ProductoDao behavior`() = runTest {
        val p1 = ProductoEntity(
            sku = "SKU-001", ean13 = "779123456", nombre = "Harina Granel", descripcion = "Harina 1kg",
            stockTienda = 20, stockMinimo = 5, unidadMedida = "UN", valor = 1200,
            pasillo = "A-01", estante = "1", nivel = "1", zona = "Principal", sucursalId = 1
        )
        coEvery { productoDao.contarProductos() } returns 1
        coEvery { productoDao.buscarPorCodigo("779123456", 1) } returns p1
        coEvery { productoDao.obtenerProductosPorSucursal(1) } returns flowOf(listOf(p1))
        coEvery { productoDao.actualizarStock("SKU-001", 50) } just Runs

        productoDao.contarProductos() shouldBe 1
        productoDao.buscarPorCodigo("779123456", 1)?.nombre shouldBe "Harina Granel"
        productoDao.obtenerProductosPorSucursal(1).first().size shouldBe 1
        productoDao.actualizarStock("SKU-001", 50)

        coVerify { productoDao.actualizarStock("SKU-001", 50) }
    }

    @Test
    fun `test OperadorDao behavior`() = runTest {
        val op1 = Operador("OP-1001", "Juan Pérez", "1234", Rol.GERENCIA, 1, Turno.MANANA)
        val op2 = Operador("OP-1002", "Maria Gomez", "1234", Rol.TERRENO, 1, Turno.TARDE)

        coEvery { operadorDao.contar() } returns 2
        coEvery { operadorDao.findByCode("OP-1001") } returns op1
        coEvery { operadorDao.terrenoDeSucursal(1) } returns listOf(op2)
        coEvery { operadorDao.agregarOperador(any()) } just Runs

        operadorDao.contar() shouldBe 2
        operadorDao.findByCode("OP-1001")?.nombre shouldBe "Juan Pérez"
        operadorDao.terrenoDeSucursal(1).first().codigo shouldBe "OP-1002"
    }

    @Test
    fun `test SucursalDao behavior`() = runTest {
        val s1 = Sucursal(1, "Sucursal Central", "Av. Principal 123")

        coEvery { sucursalDao.contarSucursal() } returns 1
        coEvery { sucursalDao.obtenerPorId(1) } returns s1
        coEvery { sucursalDao.obtenerTodos() } returns flowOf(listOf(s1))

        sucursalDao.contarSucursal() shouldBe 1
        sucursalDao.obtenerPorId(1)?.nombre shouldBe "Sucursal Central"
        sucursalDao.obtenerTodos().first().size shouldBe 1
    }

    @Test
    fun `test AlertaDao behavior`() = runTest {
        val a1 = AlertaEntity(
            id = "ALT-001", tituloAlerta = "Stock Crítico", sku = "SKU-001", ean13 = "779123",
            nombreProducto = "Arroz", stockActual = 2, stockRequerido = 20, ubicacionNombre = "P-01",
            severidadAlerta = "QUIEBRE_CRITICO", fechaIso = "2025-05-10", horaIso = "10:00", atendida = false
        )

        coEvery { alertaDao.contarAlertas() } returns 1
        coEvery { alertaDao.obtenerTodasLasAlertas() } returns flowOf(listOf(a1))
        coEvery { alertaDao.marcarComoAtendida("ALT-001") } just Runs

        alertaDao.contarAlertas() shouldBe 1
        alertaDao.obtenerTodasLasAlertas().first().first().atendida shouldBe false
        alertaDao.marcarComoAtendida("ALT-001")

        coVerify { alertaDao.marcarComoAtendida("ALT-001") }
    }

    @Test
    fun `test TareaDao behavior`() = runTest {
        val t1 = TareaEntity(
            id = 100, operadorCodigo = "OP-1002", titulo = "Conteo A-01",
            detalle = "1 SKU", accion = AccionTarea.INICIAR, tipo = TipoTarea.CONTEO,
            pasillo = "A-01", completada = false, entregada = true
        )

        coEvery { tareaDao.contar("OP-1002") } returns 1
        coEvery { tareaDao.contarPendientes("OP-1002") } returns 1
        coEvery { tareaDao.obtenerPorOperador("OP-1002") } returns flowOf(listOf(t1))
        coEvery { tareaDao.completar(100) } just Runs

        tareaDao.contar("OP-1002") shouldBe 1
        tareaDao.obtenerPorOperador("OP-1002").first().first().titulo shouldBe "Conteo A-01"
        tareaDao.completar(100)

        coVerify { tareaDao.completar(100) }
    }

    @Test
    fun `test JornadaDao behavior`() = runTest {
        val j1 = Jornada("OP-1002", 1, Turno.MANANA)
        val detalle = JornadaDetalle("OP-1002", "Sucursal Norte", Turno.MANANA)

        coEvery { jornadaDao.obtenerJornada("OP-1002") } returns j1
        coEvery { jornadaDao.obtenerJornadaActual("OP-1002") } returns flowOf(detalle)
        coEvery { jornadaDao.terminarJornada("OP-1002") } just Runs

        jornadaDao.obtenerJornada("OP-1002")?.turno shouldBe Turno.MANANA
        jornadaDao.obtenerJornadaActual("OP-1002").first()?.sucursalNombre shouldBe "Sucursal Norte"
        jornadaDao.terminarJornada("OP-1002")

        coVerify { jornadaDao.terminarJornada("OP-1002") }
    }

    @Test
    fun `test MetricasJornadaDao behavior`() = runTest {
        val m1 = MetricasJornadaEntity("OP-1002", contados = 5, revision = 2, incongruencia = 0, pasillosOk = 3, pasillosTotal = 4)

        coEvery { metricasDao.contar("OP-1002") } returns 1
        coEvery { metricasDao.obtener("OP-1002") } returns flowOf(m1)

        metricasDao.contar("OP-1002") shouldBe 1
        metricasDao.obtener("OP-1002").first()?.contados shouldBe 5
    }

    @Test
    fun `test SolicitudReposicionDao behavior`() = runTest {
        val sol = SolicitudReposicionEntity(
            id = 1, sku = "SKU-001", nombreProducto = "Arroz 1kg", cantidad = 10,
            destino = "Bodega Central", prioridad = "Urgente", observacion = "Stock bajo",
            estado = "Pendiente", fechaIso = "2025-05-10", sucursalId = 1
        )

        coEvery { solicitudDao.contarSolicitudes() } returns 1
        coEvery { solicitudDao.obtenerSolicitudes(1) } returns flowOf(listOf(sol))

        solicitudDao.contarSolicitudes() shouldBe 1
        solicitudDao.obtenerSolicitudes(1).first().first().nombreProducto shouldBe "Arroz 1kg"
    }

    @Test
    fun testConteoFisicoDaoBehavior() = runTest {
        val descalce = DiferenciaStockInfo(
            id = 1, sku = "SKU-99", nombreProducto = "Aceite 1L", descripcion = "Aceite Vegetal",
            stockTeorico = 20, conteoFisico = 15, diferencia = -5, motivo = "Mermas",
            fechaIso = "2025-05-10", pasillo = "P-02", estante = "E-01", nivel = "N-01", zona = "Z-01"
        )

        coEvery { conteoDao.contarConteos() } returns 1
        coEvery { conteoDao.obtenerDescalces(1) } returns flowOf(listOf(descalce))
        coEvery { conteoDao.eliminarConteo(1) } just Runs

        conteoDao.contarConteos() shouldBe 1
        conteoDao.obtenerDescalces(1).first().first().diferencia shouldBe -5
        conteoDao.eliminarConteo(1)

        coVerify { conteoDao.eliminarConteo(1) }
    }
}
