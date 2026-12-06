package com.bexai.bexaiinventory.domain.model

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Test

class DomainModelsTest {

    @Test
    fun `test UnidadMedida fromString`() {
        UnidadMedida.fromString("UN") shouldBe UnidadMedida.Unidades
        UnidadMedida.fromString("un") shouldBe UnidadMedida.Unidades
        UnidadMedida.fromString("KG") shouldBe UnidadMedida.Kilogramos
        UnidadMedida.fromString("CJ") shouldBe UnidadMedida.Cajas
        UnidadMedida.fromString("LT") shouldBe UnidadMedida.Litros
        UnidadMedida.fromString("DESCONOCIDO") shouldBe UnidadMedida.Unidades

        UnidadMedida.Unidades.permiteDecimal shouldBe false
        UnidadMedida.Kilogramos.permiteDecimal shouldBe true
        UnidadMedida.Cajas.permiteDecimal shouldBe false
        UnidadMedida.Litros.permiteDecimal shouldBe true
    }

    @Test
    fun `test Ubicacion getters`() {
        val u = Ubicacion(zona = "A", pasillo = "01", estante = "B2", nivel = "N3")
        u.codigoLegible shouldBe "Zona A • Pasillo 01 • Est. B2 • Niv. N3"
        u.codigoQrId shouldBe "LOC-A-01-B2-N3"
    }

    @Test
    fun `test Rol enums`() {
        Rol.TERRENO.cargo shouldBe "Operador en Terreno"
        Rol.BODEGA.cargo shouldBe "Encargado de Bodega"
        Rol.GERENCIA.cargo shouldBe "Gerencia Multi-tienda"
        Rol.SOPORTE_IT.cargo shouldBe "Administrador de Sistema (TI)"
        Rol.entries.size shouldBe 4
    }

    @Test
    fun `test Turno enums`() {
        Turno.MANANA.titulo shouldBe "Turno Mañana"
        Turno.MANANA.horario shouldBe "08:00 - 16:30"
        Turno.TARDE.titulo shouldBe "Turno Tarde"
    }

    @Test
    fun `test SeveridadAlerta enums`() {
        SeveridadAlerta.entries.size shouldBe 4
        SeveridadAlerta.valueOf("QUIEBRE_CRITICO") shouldNotBe null
    }

    @Test
    fun `test TipoAlerta enums`() {
        TipoAlerta.entries.size shouldBe 3
        TipoAlerta.valueOf("STOCK_BAJO") shouldNotBe null
        TipoAlerta.valueOf("ETIQUETA_ILEGIBLE") shouldNotBe null
        TipoAlerta.valueOf("DISCREPANCIA_STOCK") shouldNotBe null
    }

    @Test
    fun `test TipoTarea y AccionTarea enums`() {
        TipoTarea.entries.size shouldBe 3
        AccionTarea.entries.size shouldBe 3
    }

    @Test
    fun `test Producto data class`() {
        val u = Ubicacion("Z1", "P01", "E1", "N1")
        val p = Producto(
            sku = "SKU-1", ean13 = "7791", nombre = "Prueba", descripcion = "Desc",
            stockTienda = 10, stockMinimo = 5, unidadMedida = UnidadMedida.Unidades,
            valor = 1000L, Ubicacion = u
        )
        p.sku shouldBe "SKU-1"
        p.nombre shouldBe "Prueba"
        val copyP = p.copy(stockTienda = 15)
        copyP.stockTienda shouldBe 15
    }

    @Test
    fun `test Alerta data class`() {
        val a = Alerta(
            id = "A1", tituloAlerta = "Critico", sku = "SKU-1", ean13 = "7791",
            nombreProducto = "Arroz", stockActual = 2, stockRequerido = 20,
            ubicacionNombre = "P-01", severidad = SeveridadAlerta.QUIEBRE_CRITICO,
            fecha = LocalDate(2025, 5, 10), hora = LocalTime(10, 0), atendida = false
        )
        a.id shouldBe "A1"
        a.atendida shouldBe false
    }

    @Test
    fun `test Operador y LoginDataClass`() {
        val op = Operador(
            id = "OP-1", pNombre = "Juan", appaterno = "Perez", apmaterno = "Gomez",
            fechaIngreso = LocalDate(2023, 1, 1), ultimoLogin = LocalDateTime(2025, 5, 10, 10, 0)
        )
        op.pNombre shouldBe "Juan"

        val login = LoginModel("OP-1", "1234")
        login.codigo shouldBe "OP-1"
    }

    @Test
    fun `test ReporteGerencialSummary data class`() {
        val repo = ReporteGerencialSummary(
            valorStockTotal = 100000.0,
            capacidadStockUnidades = 5000,
            unidadesRedTotales = 4000,
            capacidadRedTotales = 5000,
            sucursalesActivas = 3,
            porcentajeOcupacionRed = 80,
            porcentajeCuadratura = 98.2,
            variacionCuadratura = 0.5,
            metaCuadratura = 99.0,
            alertasCriticasCount = 2,
            alertasQuiebresCount = 1
        )
        repo.sucursalesActivas shouldBe 3
        repo.porcentajeCuadratura shouldBe 98.2
    }
}
