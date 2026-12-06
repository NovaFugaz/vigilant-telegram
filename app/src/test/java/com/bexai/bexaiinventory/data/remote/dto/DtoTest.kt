package com.bexai.bexaiinventory.data.remote.dto

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DtoTest {

    @Test
    fun `test AlertaRequestDto and AlertaResponseDto`() {
        val req = AlertaRequestDto(
            tituloAlerta = "Stock Bajo",
            sku = "SKU-100",
            ean13 = "7791234567890",
            nombreProducto = "Arroz",
            stockActual = 2,
            stockRequerido = 10,
            ubicacionNombre = "Pasillo A",
            severidad = "ALTA"
        )
        req.tituloAlerta shouldBe "Stock Bajo"
        req.sku shouldBe "SKU-100"
        req.ean13 shouldBe "7791234567890"
        req.nombreProducto shouldBe "Arroz"
        req.stockActual shouldBe 2
        req.stockRequerido shouldBe 10
        req.ubicacionNombre shouldBe "Pasillo A"
        req.severidad shouldBe "ALTA"

        val res = AlertaResponseDto(
            id = "ALT-1",
            tituloAlerta = "Stock Bajo",
            sku = "SKU-100",
            ean13 = "7791234567890",
            nombreProducto = "Arroz",
            stockActual = 2,
            stockRequerido = 10,
            ubicacionNombre = "Pasillo A",
            severidad = "ALTA",
            atendida = false
        )
        res.id shouldBe "ALT-1"
        res.atendida shouldBe false

        val resDefault = AlertaResponseDto(
            id = "ALT-2",
            tituloAlerta = null,
            sku = null,
            ean13 = null,
            nombreProducto = null,
            stockActual = null,
            stockRequerido = null,
            ubicacionNombre = null,
            severidad = null
        )
        resDefault.atendida shouldBe false
    }

    @Test
    fun `test AuthResponseDto and LoginRequestDto`() {
        val loginReq = LoginRequestDto(codigo = "OP-1", pin = "1234")
        loginReq.codigo shouldBe "OP-1"
        loginReq.pin shouldBe "1234"

        val authRes = AuthResponseDto(
            token = "jwt-token",
            tipo = "Bearer",
            codigo = "OP-1",
            nombre = "Juan Perez",
            pNombre = "Juan",
            apPaterno = "Perez",
            rol = "GERENCIA",
            sucursalId = 1L,
            turno = "MANANA"
        )
        authRes.token shouldBe "jwt-token"
        authRes.tipo shouldBe "Bearer"
        authRes.codigo shouldBe "OP-1"
        authRes.nombre shouldBe "Juan Perez"
        authRes.pNombre shouldBe "Juan"
        authRes.apPaterno shouldBe "Perez"
        authRes.rol shouldBe "GERENCIA"
        authRes.sucursalId shouldBe 1L
        authRes.turno shouldBe "MANANA"

        val authResDefault = AuthResponseDto(
            token = null,
            codigo = null,
            nombre = null,
            pNombre = null,
            apPaterno = null,
            rol = null,
            sucursalId = null,
            turno = null
        )
        authResDefault.tipo shouldBe "Bearer"
    }

    @Test
    fun `test PageResponseDto`() {
        val page = PageResponseDto<String>(
            content = listOf("item1", "item2"),
            page = 0,
            size = 20,
            totalElements = 2,
            totalPages = 1
        )
        page.content.size shouldBe 2
        page.page shouldBe 0
        page.size shouldBe 20
        page.totalElements shouldBe 2L
        page.totalPages shouldBe 1

        val pageDefault = PageResponseDto<String>()
        pageDefault.content.isEmpty() shouldBe true
        pageDefault.page shouldBe 0
        pageDefault.size shouldBe 20
        pageDefault.totalElements shouldBe 0L
        pageDefault.totalPages shouldBe 0
    }

    @Test
    fun `test ProductoDto`() {
        val prod = ProductoDto(
            sku = "SKU-001",
            ean13 = "779123456",
            nombre = "Aceite",
            descripcion = "Aceite de Oliva",
            unidadMedida = "UN",
            valor = 4500.0,
            stockMinimo = 5,
            activo = true
        )
        prod.sku shouldBe "SKU-001"
        prod.ean13 shouldBe "779123456"
        prod.nombre shouldBe "Aceite"
        prod.descripcion shouldBe "Aceite de Oliva"
        prod.unidadMedida shouldBe "UN"
        prod.valor shouldBe 4500.0
        prod.stockMinimo shouldBe 5
        prod.activo shouldBe true

        val prodDefault = ProductoDto(sku = "SKU-002", nombre = "Harina")
        prodDefault.activo shouldBe true
        prodDefault.ean13 shouldBe null
    }

    @Test
    fun `test ReporteGerencialDto classes`() {
        val summary = ReporteGerencialSummaryDto(
            totalSucursales = 5,
            totalProductosActivos = 100,
            unidadesTotales = 5000L,
            valorInventarioTotal = 250000.0,
            skusEnQuiebre = 2,
            skusBajoMinimo = 3,
            alertasActivas = 4,
            alertasCriticas = 1,
            solicitudesPendientes = 6,
            solicitudesUrgentes = 2,
            mermaValorizadaMes = 1500.0
        )
        summary.totalSucursales shouldBe 5
        summary.totalProductosActivos shouldBe 100
        summary.unidadesTotales shouldBe 5000L
        summary.valorInventarioTotal shouldBe 250000.0
        summary.skusEnQuiebre shouldBe 2
        summary.skusBajoMinimo shouldBe 3
        summary.alertasActivas shouldBe 4
        summary.alertasCriticas shouldBe 1
        summary.solicitudesPendientes shouldBe 6
        summary.solicitudesUrgentes shouldBe 2
        summary.mermaValorizadaMes shouldBe 1500.0

        val summaryDefault = ReporteGerencialSummaryDto()
        summaryDefault.totalSucursales shouldBe 0

        val cap = CapacidadCentroDto(
            sucursalId = 1L,
            nombreSucursal = "Central",
            unidadesAlmacenadas = 80L,
            capacidadMaximaUnidades = 100L,
            porcentajeOcupacion = 80.0
        )
        cap.sucursalId shouldBe 1L
        cap.nombre shouldBe "Central"
        cap.ocupado shouldBe 80
        cap.capacidadTotal shouldBe 100
        cap.porcentaje shouldBe 80

        val capDefault = CapacidadCentroDto()
        capDefault.sucursalId shouldBe 1L

        val item = ReporteItemTiendaDto(
            sucursalId = 2L,
            nombreSucursal = "Sucursal 2",
            valorInventario = 12000.0,
            unidadesTotales = 300L,
            mermaValorizadaMes = 50.0,
            cantidadMermas = 2,
            porcentajeDescalce = 1.5,
            montoDescalce = 180.0,
            skusEnQuiebre = 1
        )
        item.sucursalId shouldBe 2L
        item.nombreTienda shouldBe "Sucursal 2"
        item.valorStock shouldBe 12000.0
        item.unidadesStock shouldBe 300
        item.valorMermas shouldBe 50.0
        item.cantidadMermas shouldBe 2
        item.porcentajeDescalce shouldBe 1.5
        item.montoDescalce shouldBe 180.0
        item.quiebresCount shouldBe 1

        val balance = BalanceAnioVsMesDto(
            mermaValorizadaMes = 1000.0,
            mesAnteriorValorStock = 900.0,
            mermaValorizadaAnio = 12000.0,
            porcentajeMermaMesSobreAnio = 11.1,
            variacionAnioPorcentaje = 5.0
        )
        balance.mesActualValorStock shouldBe 1000.0
        balance.mesAnteriorValorStock shouldBe 900.0
        balance.anioActualValorStock shouldBe 12000.0
        balance.variacionMesPorcentaje shouldBe 11.1
        balance.variacionAnioPorcentaje shouldBe 5.0
    }

    @Test
    fun `test deserializacion JSON de backend para DTOs de reporte`() {
        val gson = com.google.gson.Gson()
        val jsonTienda = """
            {
                "sucursalId": 5,
                "nombreSucursal": "Sucursal Central",
                "ciudad": "Santiago",
                "region": "RM",
                "skusRegistrados": 150,
                "unidadesTotales": 2500,
                "valorInventario": 450000.0,
                "skusEnQuiebre": 3,
                "skusBajoMinimo": 8,
                "solicitudesPendientes": 2,
                "mermaValorizadaMes": 1200.0
            }
        """.trimIndent()
        val itemDto = gson.fromJson(jsonTienda, ReporteItemTiendaDto::class.java)
        itemDto.sucursalId shouldBe 5L
        itemDto.nombreSucursal shouldBe "Sucursal Central"
        itemDto.nombreTienda shouldBe "Sucursal Central"
        itemDto.valorInventario shouldBe 450000.0
        itemDto.valorStock shouldBe 450000.0
        itemDto.unidadesTotales shouldBe 2500L
        itemDto.unidadesStock shouldBe 2500
        itemDto.mermaValorizadaMes shouldBe 1200.0
        itemDto.valorMermas shouldBe 1200.0
        itemDto.skusEnQuiebre shouldBe 3
        itemDto.quiebresCount shouldBe 3

        val jsonBalance = """
            {
                "anio": 2025,
                "mes": 3,
                "nombreMes": "Marzo",
                "conteosAnio": 45,
                "conteosMes": 12,
                "mermaUnidadesAnio": 120,
                "mermaUnidadesMes": 15,
                "mermaValorizadaAnio": 50000.0,
                "mermaValorizadaMes": 4500.0,
                "alertasAnio": 10,
                "alertasMes": 2,
                "solicitudesAnio": 8,
                "solicitudesMes": 1,
                "porcentajeMermaMesSobreAnio": 9.0
            }
        """.trimIndent()
        val balanceDto = gson.fromJson(jsonBalance, BalanceAnioVsMesDto::class.java)
        balanceDto.mermaValorizadaMes shouldBe 4500.0
        balanceDto.mesActualValorStock shouldBe 4500.0
        balanceDto.mermaValorizadaAnio shouldBe 50000.0
        balanceDto.anioActualValorStock shouldBe 50000.0
        balanceDto.porcentajeMermaMesSobreAnio shouldBe 9.0
        balanceDto.variacionMesPorcentaje shouldBe 9.0
    }

    @Test
    fun `test SolicitudRequestDto and SolicitudResponseDto`() {
        val req = SolicitudRequestDto(
            sku = "SKU-99",
            nombreProducto = "Azucar",
            cantidad = 20,
            destino = "Bodega B",
            prioridad = "ALTA",
            observacion = "Revisar vencimiento",
            sucursalId = 2L
        )
        req.sku shouldBe "SKU-99"
        req.nombreProducto shouldBe "Azucar"
        req.cantidad shouldBe 20
        req.destino shouldBe "Bodega B"
        req.prioridad shouldBe "ALTA"
        req.observacion shouldBe "Revisar vencimiento"
        req.sucursalId shouldBe 2L

        val reqDefault = SolicitudRequestDto(
            sku = "SKU-99",
            nombreProducto = "Azucar",
            cantidad = 20,
            destino = "Bodega B",
            prioridad = "ALTA",
            observacion = "Revisar vencimiento"
        )
        reqDefault.sucursalId shouldBe 1L

        val res = SolicitudResponseDto(
            id = 100L,
            sku = "SKU-99",
            nombreProducto = "Azucar",
            cantidad = 20,
            destino = "Bodega B",
            prioridad = "ALTA",
            observacion = "Revisar vencimiento",
            estado = "PENDIENTE",
            fechaIso = "2025-05-10",
            sucursalId = 2L
        )
        res.id shouldBe 100L
        res.sku shouldBe "SKU-99"
        res.nombreProducto shouldBe "Azucar"
        res.cantidad shouldBe 20
        res.destino shouldBe "Bodega B"
        res.prioridad shouldBe "ALTA"
        res.observacion shouldBe "Revisar vencimiento"
        res.estado shouldBe "PENDIENTE"
        res.fechaIso shouldBe "2025-05-10"
        res.sucursalId shouldBe 2L
    }
}
