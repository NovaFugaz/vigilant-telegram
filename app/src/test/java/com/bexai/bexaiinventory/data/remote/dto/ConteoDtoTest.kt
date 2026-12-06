package com.bexai.bexaiinventory.data.remote.dto

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ConteoDtoTest {

    @Test
    fun `test ConteoFisicoRequestDto constructor and properties`() {
        val req = ConteoFisicoRequestDto(
            sku = "SKU-100",
            conteoFisico = 15,
            stockTeorico = 20,
            operadorCodigo = "OP-1001",
            pasillo = "Pasillo 3",
            motivo = "Merma / Daño",
            sucursalId = 1L
        )

        req.sku shouldBe "SKU-100"
        req.conteoFisico shouldBe 15
        req.stockTeorico shouldBe 20
        req.operadorCodigo shouldBe "OP-1001"
        req.pasillo shouldBe "Pasillo 3"
        req.motivo shouldBe "Merma / Daño"
        req.sucursalId shouldBe 1L
    }

    @Test
    fun `test ConteoFisicoResponseDto constructor and properties`() {
        val res = ConteoFisicoResponseDto(
            id = 101L,
            sku = "SKU-100",
            conteoFisico = 15,
            stockTeorico = 20,
            diferencia = -5,
            operadorCodigo = "OP-1001",
            pasillo = "Pasillo 3",
            motivo = "Merma / Daño",
            fechaIso = "2026-12-04",
            sucursalId = 1L
        )

        res.id shouldBe 101L
        res.sku shouldBe "SKU-100"
        res.conteoFisico shouldBe 15
        res.stockTeorico shouldBe 20
        res.diferencia shouldBe -5
        res.operadorCodigo shouldBe "OP-1001"
        res.pasillo shouldBe "Pasillo 3"
        res.motivo shouldBe "Merma / Daño"
        res.fechaIso shouldBe "2026-12-04"
        res.sucursalId shouldBe 1L
    }
}
