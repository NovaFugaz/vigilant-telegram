package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SupportComponentsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun accionesConteoBar_rendersButtonsAndTriggersCallbacks() {
        var confirmed = false
        var returned = false

        composeTestRule.setContent {
            BexAInventarioTheme {
                AccionesConteoBar(
                    textoConfirmar = "Confirmar (10 items)",
                    onConfirmar = { confirmed = true },
                    onVolver = { returned = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Confirmar (10 items)").assertIsDisplayed().performClick()
        assertTrue(confirmed)

        composeTestRule.onNodeWithText("Volver al inicio").assertIsDisplayed().performClick()
        assertTrue(returned)
    }

    @Test
    fun actionSalida_showsIconAndDialogOnTap() {
        var confirmed = false

        composeTestRule.setContent {
            BexAInventarioTheme {
                ActionSalida(
                    descripcion = "Icono Salida",
                    titulo = "¿Cerrar Sesión?",
                    mensaje = "Deseas salir",
                    textoConfirmar = "Salir",
                    onConfirmar = { confirmed = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Icono Salida").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("¿Cerrar Sesión?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Deseas salir").assertIsDisplayed()

        composeTestRule.onNodeWithText("Salir").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun etiquetaChip_rendersText() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                EtiquetaChip(texto = "URGENTE")
            }
        }
        composeTestRule.onNodeWithText("URGENTE").assertIsDisplayed()
    }

    @Test
    fun fichaDato_rendersLabelAndValue() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FichaDato(label = "SKU", valor = "SKU-9901")
            }
        }
        composeTestRule.onNodeWithText("SKU").assertIsDisplayed()
        composeTestRule.onNodeWithText("SKU-9901").assertIsDisplayed()
    }

    @Test
    fun fichaSeccionCard_rendersTitleAndContent() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FichaSeccionCard(titulo = "Detalle del Producto") {
                    Text("Contenido de prueba")
                }
            }
        }
        composeTestRule.onNodeWithText("Detalle del Producto").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contenido de prueba").assertIsDisplayed()
    }

    @Test
    fun gerenciaKpiCard_rendersMainValueAndSubtext() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                GerenciaKpiCard(
                    titulo = "Capacidad Bodega",
                    valorPrincipal = "85%",
                    badgeTexto = "Óptimo",
                    badgeColorContainer = Color.Green,
                    badgeColorContent = Color.White,
                    subtexto = "17.000 / 20.000 u.",
                    progreso = 0.85f,
                    progresoColor = Color.Green
                )
            }
        }
        composeTestRule.onNodeWithText("CAPACIDAD BODEGA").assertIsDisplayed()
        composeTestRule.onNodeWithText("85%").assertIsDisplayed()
        composeTestRule.onNodeWithText("Óptimo").assertIsDisplayed()
        composeTestRule.onNodeWithText("17.000 / 20.000 u.").assertIsDisplayed()
    }

    @Test
    fun loginHeader_rendersTitleAndSubtitle() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                LoginHeader()
            }
        }
        composeTestRule.onNodeWithText("BEXAI").assertIsDisplayed()
        composeTestRule.onNodeWithText("SISTEMA DE INVENTARIO").assertIsDisplayed()
    }

    @Test
    fun logoBexai_rendersLogoText() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                LogoBexai()
            }
        }
        composeTestRule.onNodeWithText("BX").assertIsDisplayed()
    }

    @Test
    fun metricasCard_rendersTitleAndValue() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                MetricasCard(
                    titulo = "Productos Contados",
                    valor = "120 / 150",
                    esAlerta = true
                )
            }
        }
        composeTestRule.onNodeWithText("Productos Contados").assertIsDisplayed()
        composeTestRule.onNodeWithText("120 / 150").assertIsDisplayed()
    }

    @Test
    fun seccionTitulo_rendersTextUppercaseInSeccion() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                SeccionTitulo(texto = "Resumen de Inventario")
            }
        }
        composeTestRule.onNodeWithText("Resumen de Inventario").assertIsDisplayed()
    }

    @Test
    fun syncStatusCard_rendersStatusAndHandlesRefresh() {
        var refreshed = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                SyncStatusCard(
                    ultimaSincronizacion = LocalDateTime(2025, 5, 10, 14, 0),
                    estaSincronizando = false,
                    onSyncClick = { refreshed = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Sincronización").assertIsDisplayed()
        composeTestRule.onNodeWithText("Actualizar").performClick()
        assertTrue(refreshed)
    }

    @Test
    fun syncStatusCard_whenSincronizando_showsProcesando() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                SyncStatusCard(
                    ultimaSincronizacion = null,
                    estaSincronizando = true,
                    onSyncClick = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Sincronizando...").assertIsDisplayed()
        composeTestRule.onNodeWithText("Procesando...").assertIsDisplayed()
    }

    @Test
    fun topBar_rendersTitleSubtitleAndActions() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                TopBar(
                    subtitle = "Operador de Terreno",
                    actions = { Text("Acción TopBar") }
                )
            }
        }
        composeTestRule.onNodeWithText("BexAI").assertIsDisplayed()
        composeTestRule.onNodeWithText("OPERADOR DE TERRENO").assertIsDisplayed()
        composeTestRule.onNodeWithText("Acción TopBar").assertIsDisplayed()
    }

    @Test
    fun requestCameraPermission_rendersPermissionNeededText() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                RequestCameraPermission {
                    Text("Contenido Cámara")
                }
            }
        }
        composeTestRule.onNodeWithText("Se requieren permisos de la cámara.").assertIsDisplayed()
    }

    @Test
    fun formatearTiempoTranscurrido_formatsRelativeTime() {
        val horaEjemplo = LocalDateTime(2020, 1, 1, 12, 0)
        val textoFormateado = horaEjemplo.formatearTiempoTranscurrido()
        assertTrue(textoFormateado.contains("hace"))
    }
}
