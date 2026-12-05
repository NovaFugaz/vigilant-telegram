package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import android.content.Context
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.util.GerenciaPdfExporter
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class GerenciaViewModelAccionesTest {

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    private fun vm() = GerenciaViewModel(mockk<Application>(relaxed = true))

    @Test
    fun `sin API carga los datos mock y termina de cargar`() = runTest {
        val vm = vm()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.summary shouldBe MockData.summaryGerencialInicial
        vm.uiState.value.balance shouldBe MockData.balanceAnioVsMesInicial
    }

    @Test
    fun `recargarDatos termina notificando la sincronizacion`() = runTest {
        val vm = vm()

        vm.recargarDatos(mockk<Context>(relaxed = true))
        advanceUntilIdle()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.mensajeNotificacion shouldBe "Sincronizado"
    }

    @Test
    fun `limpiarNotificacion borra el mensaje`() = runTest {
        val vm = vm()
        vm.recargarDatos(mockk<Context>(relaxed = true))
        advanceUntilIdle()

        vm.limpiarNotificacion()

        vm.uiState.value.mensajeNotificacion shouldBe null
    }

    @Test
    fun `exportar PDF con exito guarda el archivo, notifica y lo abre`() = runTest {
        val archivo = File("tablero.pdf")
        mockkObject(GerenciaPdfExporter)
        every {
            GerenciaPdfExporter.exportarReporteGerencial(
                context = any(), tituloReporte = any(), summary = any(),
                tiendas = any(), capacidades = any(), balance = any()
            )
        } returns archivo
        every { GerenciaPdfExporter.abrirPdf(any(), any()) } just Runs
        val vm = vm()
        val ctx = mockk<Context>(relaxed = true)

        vm.exportarTableroPdf(ctx)

        vm.uiState.value.pdfGenerado shouldBe archivo
        vm.uiState.value.mensajeNotificacion shouldBe "PDF exportado correctamente."
        verify { GerenciaPdfExporter.abrirPdf(ctx, archivo) }
    }

    @Test
    fun `exportar PDF con fallo notifica el error y no lo abre`() = runTest {
        mockkObject(GerenciaPdfExporter)
        every {
            GerenciaPdfExporter.exportarReporteGerencial(
                context = any(), tituloReporte = any(), summary = any(),
                tiendas = any(), capacidades = any(), balance = any()
            )
        } returns null
        val vm = vm()

        vm.exportarTableroPdf(mockk<Context>(relaxed = true))

        vm.uiState.value.pdfGenerado shouldBe null
        vm.uiState.value.mensajeNotificacion shouldBe "Error al generar el archivo PDF."
        verify(exactly = 0) { GerenciaPdfExporter.abrirPdf(any(), any()) }
    }
}