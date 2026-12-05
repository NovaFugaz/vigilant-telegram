package com.bexai.bexaiinventory.presentation.viewmodel

import com.bexai.bexaiinventory.data.mapper.toDomain
import com.bexai.bexaiinventory.diferencia
import com.bexai.bexaiinventory.domain.model.Alerta
import com.bexai.bexaiinventory.domain.model.SeveridadAlerta
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Test

class UiStateFiltersTest {

    private fun alerta(id: String, sev: SeveridadAlerta) = Alerta(
        id, "t", "S", "", "P", 0, 5, "U", sev, LocalDate(2026, 12, 4), LocalTime(10, 0, 0)
    )

    private val alertas = listOf(
        alerta("1", SeveridadAlerta.QUIEBRE_CRITICO),
        alerta("2", SeveridadAlerta.STOCK_CRITICO_INMINENTE),
        alerta("3", SeveridadAlerta.DESCALCE_CONTEO),
        alerta("4", SeveridadAlerta.ADVERTENCIA_PREVENTIVA)
    )

    @Test
    fun `alertas filtra por severidad segun el chip seleccionado`() {
        val base = AlertasUiState(alertas = alertas)
        base.alertasFiltradas.size shouldBe 4
        base.copy(filtroSeleccionado = "Quiebres").alertasFiltradas.map { it.id } shouldBe listOf("1")
        base.copy(filtroSeleccionado = "Críticos").alertasFiltradas.map { it.id } shouldBe listOf("2")
        base.copy(filtroSeleccionado = "Descalces").alertasFiltradas.map { it.id } shouldBe listOf("3")
    }

    private val productos = listOf(
        productoEntity("Q", nombre = "Leche entera", stock = 0, minimo = 5).toDomain(),
        productoEntity("C", nombre = "Arroz", stock = 3, minimo = 5).toDomain(),
        productoEntity("N", nombre = "Aceite", stock = 50, minimo = 5).toDomain()
    )

    @Test
    fun `stock filtra por quiebre y critico`() {
        val base = StockUiState(productos = productos)
        base.productosFiltrados.size shouldBe 3
        base.copy(selectedFilter = "Quiebre").productosFiltrados.map { it.sku } shouldBe listOf("Q")
        base.copy(selectedFilter = "Crítico").productosFiltrados.map { it.sku } shouldBe listOf("C")
    }

    @Test
    fun `stock busca por nombre sku o ean sin distinguir mayusculas`() {
        val base = StockUiState(productos = productos)
        base.copy(searchQuery = "LECHE").productosFiltrados.map { it.sku } shouldBe listOf("Q")
        base.copy(searchQuery = "c").productosFiltrados.map { it.sku }.contains("C") shouldBe true
        base.copy(searchQuery = "EAN-N").productosFiltrados.map { it.sku } shouldBe listOf("N")
        base.copy(searchQuery = "zzz").productosFiltrados shouldBe emptyList()
    }

    @Test
    fun `stock combina busqueda y filtro`() {
        val state = StockUiState(productos = productos, searchQuery = "a", selectedFilter = "Crítico")
        state.productosFiltrados.map { it.sku } shouldBe listOf("C")
    }

    private val descalces = listOf(
        diferencia(1, "A", teorico = 10, fisico = 8, motivo = "Merma / Daño"),
        diferencia(2, "B", teorico = 5, fisico = 9, motivo = "Error previo")
    )

    @Test
    fun `diferencias filtra por tipo faltante o sobrante`() {
        val base = DiferenciasBodegaUiState(descalces = descalces)
        base.copy(filtroTipo = "Faltantes (-)").descalcesFiltrados.map { it.id } shouldBe listOf(1)
        base.copy(filtroTipo = "Sobrantes (+)").descalcesFiltrados.map { it.id } shouldBe listOf(2)
        base.descalcesFiltrados.size shouldBe 2
    }

    @Test
    fun `diferencias filtra por motivo y por texto`() {
        val base = DiferenciasBodegaUiState(descalces = descalces)
        base.copy(filtroMotivo = "error previo").descalcesFiltrados.map { it.id } shouldBe listOf(2)
        base.copy(searchQuery = "B").descalcesFiltrados.map { it.id } shouldBe listOf(2)
        base.copy(searchQuery = "   ").descalcesFiltrados.size shouldBe 2
    }
}