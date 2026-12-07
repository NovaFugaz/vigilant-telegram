package com.bexai.bexaiinventory.data.mapper

import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ProductoMapperTest {

    @Test
    fun toDomainMapsProductoEntityCorrectly() {
        val entity = ProductoEntity(
            sku = "SKU123",
            ean13 = "7791234567890",
            nombre = "Producto Test",
            descripcion = "Descripción de prueba",
            stockTienda = 50,
            stockMinimo = 10,
            unidadMedida = "UN",
            valor = 1500,
            pasillo = "P1",
            estante = "E2",
            nivel = "N3",
            zona = "Z1",
            sucursalId = 1
        )

        val domain = entity.toDomain()

        domain.sku shouldBe "SKU123"
        domain.ean13 shouldBe "7791234567890"
        domain.nombre shouldBe "Producto Test"
        domain.descripcion shouldBe "Descripción de prueba"
        domain.stockTienda shouldBe 50
        domain.stockMinimo shouldBe 10
        domain.unidadMedida shouldBe UnidadMedida.Unidades
        domain.valor shouldBe 1500
        domain.Ubicacion.zona shouldBe "Z1"
        domain.Ubicacion.pasillo shouldBe "P1"
        domain.Ubicacion.estante shouldBe "E2"
        domain.Ubicacion.nivel shouldBe "N3"
    }

    @Test
    fun toDomainMapsProductoDtoWithNonNullValuesCorrectly() {
        val dto = ProductoDto(
            sku = "SKU-DTO-1",
            ean13 = "7790000111122",
            nombre = "Producto DTO",
            descripcion = "Desc DTO",
            unidadMedida = "KG",
            valor = 2500.0,
            stockMinimo = 15,
            activo = true,
            sucursalId = 2L,
            stockTienda = 42,
            pasillo = "P-04",
            estante = "E-02",
            nivel = "3",
            zona = "Bodega Norte"
        )

        val domain = dto.toDomain()

        domain.sku shouldBe "SKU-DTO-1"
        domain.ean13 shouldBe "7790000111122"
        domain.nombre shouldBe "Producto DTO"
        domain.descripcion shouldBe "Desc DTO"
        domain.stockTienda shouldBe 42
        domain.stockMinimo shouldBe 15
        domain.unidadMedida shouldBe UnidadMedida.Kilogramos
        domain.valor shouldBe 2500L
        domain.Ubicacion.zona shouldBe "Bodega Norte"
        domain.Ubicacion.pasillo shouldBe "P-04"
        domain.Ubicacion.estante shouldBe "E-02"
        domain.Ubicacion.nivel shouldBe "3"
    }

    @Test
    fun toDomainMapsProductoDtoWithNullValuesCorrectly() {
        val dto = ProductoDto(
            sku = "SKU-DTO-2",
            ean13 = null,
            nombre = "Producto DTO Nulls",
            descripcion = null,
            unidadMedida = null,
            valor = null,
            stockMinimo = null,
            activo = null
        )

        val domain = dto.toDomain()

        domain.sku shouldBe "SKU-DTO-2"
        domain.ean13 shouldBe ""
        domain.nombre shouldBe "Producto DTO Nulls"
        domain.descripcion shouldBe ""
        domain.stockTienda shouldBe 0
        domain.stockMinimo shouldBe 0
        domain.unidadMedida shouldBe UnidadMedida.Unidades
        domain.valor shouldBe 0L
        domain.Ubicacion.zona shouldBe "Principal"
        domain.Ubicacion.pasillo shouldBe "P-01"
        domain.Ubicacion.estante shouldBe "1"
        domain.Ubicacion.nivel shouldBe "1"
    }

    @Test
    fun toEntityMapsProductoDtoWithDefaultsAndNonNullValuesCorrectly() {
        val dto = ProductoDto(
            sku = "SKU-DTO-3",
            ean13 = "7799988776655",
            nombre = "Producto DTO Entity",
            descripcion = "Desc Entity",
            unidadMedida = "LT",
            valor = 1200.0,
            stockMinimo = 8,
            sucursalId = 3L,
            stockTienda = 19,
            pasillo = "P-07",
            estante = "2",
            nivel = "4",
            zona = "Refrigerados"
        )

        val entity = dto.toEntity()

        entity.sku shouldBe "SKU-DTO-3"
        entity.ean13 shouldBe "7799988776655"
        entity.nombre shouldBe "Producto DTO Entity"
        entity.descripcion shouldBe "Desc Entity"
        entity.stockTienda shouldBe 19
        entity.stockMinimo shouldBe 8
        entity.unidadMedida shouldBe "LT"
        entity.valor shouldBe 1200L
        entity.sucursalId shouldBe 3
        entity.zona shouldBe "Refrigerados"
        entity.pasillo shouldBe "P-07"
        entity.estante shouldBe "2"
        entity.nivel shouldBe "4"
    }

    @Test
    fun toEntityMapsProductoDtoWithCustomSucursalIdAndNullValuesCorrectly() {
        val dto = ProductoDto(
            sku = "SKU-DTO-4",
            ean13 = null,
            nombre = "Producto DTO Entity Nulls",
            descripcion = null,
            unidadMedida = null,
            valor = null,
            stockMinimo = null
        )

        val entity = dto.toEntity(sucursalId = 5)

        entity.sku shouldBe "SKU-DTO-4"
        entity.ean13 shouldBe ""
        entity.nombre shouldBe "Producto DTO Entity Nulls"
        entity.descripcion shouldBe ""
        entity.stockTienda shouldBe 0
        entity.stockMinimo shouldBe 0
        entity.unidadMedida shouldBe "UN"
        entity.valor shouldBe 0L
        entity.sucursalId shouldBe 5
        entity.zona shouldBe "Principal"
        entity.pasillo shouldBe "P-01"
        entity.estante shouldBe "1"
        entity.nivel shouldBe "1"
    }
}

