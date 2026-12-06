package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.bexai.bexaiinventory.R
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.domain.model.Ubicacion
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DialogsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun avisoEncargadoDialog_displaysMessageAndButton() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                AvisoEncargadoDialog(
                    imagen = R.drawable.aviso_encargado,
                    mensaje = "Mensaje de aviso al encargado",
                    textoBoton = "Entendido",
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Mensaje de aviso al encargado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entendido").assertIsDisplayed()
    }

    @Test
    fun nuevoProductoDialog_displaysQrAndForm() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevoProductoDialog(
                    codigoQr = "7791234567890",
                    onDismiss = {},
                    onGuardar = { _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Registrar Producto").assertIsDisplayed()
        composeTestRule.onNodeWithText("Código QR / EAN: 7791234567890").assertIsDisplayed()
        composeTestRule.onNodeWithText("Guardar").assertIsDisplayed()
    }

    @Test
    fun rectificarConteoDialog_displaysProductAndDifference() {
        val producto = Producto(
            sku = "SKU-001",
            ean13 = "7791234567890",
            nombre = "Harina Granel 1kg",
            descripcion = "Harina de trigo premium 1kg",
            stockTienda = 20,
            stockMinimo = 5,
            unidadMedida = UnidadMedida.Unidades,
            valor = 1200L,
            Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                RectificarConteoDialog(
                    producto = producto,
                    onDismiss = {},
                    onConfirmarRectificacion = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Rectificación de Stock").assertIsDisplayed()
        composeTestRule.onNodeWithText("Harina Granel 1kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmar Rectificación").assertIsDisplayed()
    }

    @Test
    fun nuevaSolicitudDialog_displaysTitleAndForm() {
        val sampleProducts = listOf(
            Producto(
                sku = "SKU-001",
                ean13 = "7791234567890",
                nombre = "Harina Granel 1kg",
                descripcion = "Harina de trigo premium 1kg",
                stockTienda = 20,
                stockMinimo = 5,
                unidadMedida = UnidadMedida.Unidades,
                valor = 1200L,
                Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
            )
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevaSolicitudDialog(
                    productos = sampleProducts,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Solicitar Reposición").assertExists()
        composeTestRule.onNodeWithText("SKU-001 - Harina Granel 1kg").assertExists()
        composeTestRule.onNodeWithText("Enviar Solicitud").assertExists()
    }

    @Test
    fun nuevaSolicitudDialog_whenAlertaManual_displaysAlertaForm() {
        val sampleProducts = listOf(
            Producto(
                sku = "SKU-001",
                ean13 = "7791234567890",
                nombre = "Harina Granel 1kg",
                descripcion = "Harina de trigo premium 1kg",
                stockTienda = 20,
                stockMinimo = 5,
                unidadMedida = UnidadMedida.Unidades,
                valor = 1200L,
                Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
            )
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevaSolicitudDialog(
                    productos = sampleProducts,
                    esAlertaManual = true,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Alerta de Quiebre").assertExists()
        composeTestRule.onNodeWithText("Emitir Alerta").assertExists()
    }
}
