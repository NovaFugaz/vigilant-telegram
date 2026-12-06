package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.bexai.bexaiinventory.R
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.domain.model.Ubicacion
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import org.junit.Assert.assertEquals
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
        var dismissed = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                AvisoEncargadoDialog(
                    imagen = R.drawable.aviso_encargado,
                    mensaje = "Mensaje de aviso al encargado",
                    textoBoton = "Entendido",
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Mensaje de aviso al encargado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entendido").assertIsDisplayed().performClick()
        assertTrue(dismissed)
    }

    @Test
    fun nuevoProductoDialog_displaysQrAndForm_andDismisses() {
        var dismissed = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevoProductoDialog(
                    codigoQr = "7791234567890",
                    onDismiss = { dismissed = true },
                    onGuardar = { _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Registrar Producto").assertIsDisplayed()
        composeTestRule.onNodeWithText("Código QR / EAN: 7791234567890").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancelar").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun nuevoProductoDialog_whenValidInput_savesProduct() {
        var savedNombre = ""
        var savedDesc = ""
        var savedStock = 0
        var savedPasillo = ""

        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevoProductoDialog(
                    codigoQr = "7791234567890",
                    onDismiss = {},
                    onGuardar = { nombre, desc, stock, pasillo ->
                        savedNombre = nombre
                        savedDesc = desc
                        savedStock = stock
                        savedPasillo = pasillo
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Nombre del producto").performTextInput("Azúcar 1kg")
        composeTestRule.onNodeWithText("Descripción").performTextInput("Azúcar blanca 1kg")
        composeTestRule.onNodeWithText("10").performTextReplacement("15")
        composeTestRule.onNodeWithText("A-01").performTextReplacement("B-02")

        composeTestRule.onNodeWithText("Guardar").performClick()

        assertEquals("Azúcar 1kg", savedNombre)
        assertEquals("Azúcar blanca 1kg", savedDesc)
        assertEquals(15, savedStock)
        assertEquals("B-02", savedPasillo)
    }

    @Test
    fun nuevoProductoDialog_whenInvalidInput_showsErrorsAndClearsWhenTyping() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevoProductoDialog(
                    codigoQr = "7791234567890",
                    onDismiss = {},
                    onGuardar = { _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("10").performTextClearance()
        composeTestRule.onNodeWithText("A-01").performTextClearance()

        composeTestRule.onNodeWithText("Guardar").performClick()

        composeTestRule.onNodeWithText("El nombre del producto es obligatorio").assertExists()
        composeTestRule.onNodeWithText("Ingrese un stock inicial mayor a 0").assertExists()
        composeTestRule.onNodeWithText("La ubicación en pasillo es obligatoria").assertExists()

        // Typing clears errors
        composeTestRule.onNodeWithText("Nombre del producto").performTextInput("Aceite")
        composeTestRule.onNodeWithText("El nombre del producto es obligatorio").assertDoesNotExist()

        composeTestRule.onNodeWithText("Stock Inicial").performTextInput("10")
        composeTestRule.onNodeWithText("Ingrese un stock inicial mayor a 0").assertDoesNotExist()

        composeTestRule.onNodeWithText("Ubicación Pasillo").performTextInput("A-01")
        composeTestRule.onNodeWithText("La ubicación en pasillo es obligatoria").assertDoesNotExist()
    }

    @Test
    fun rectificarConteoDialog_displaysProductAndDifference() {
        var confirmed = false
        var nuevoStockFinal = 0
        var motivoFinal = ""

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
                    onConfirmarRectificacion = { stock, motivo ->
                        confirmed = true
                        nuevoStockFinal = stock
                        motivoFinal = motivo
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Rectificación de Stock").assertIsDisplayed()
        composeTestRule.onNodeWithText("Harina Granel 1kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()

        // Probamos los botones +1 y +5
        composeTestRule.onNodeWithText("+1").performClick()
        composeTestRule.onNodeWithText("+5").performClick()

        composeTestRule.onNodeWithText("Confirmar Rectificación").performClick()
        assertTrue(confirmed)
        assertEquals(26, nuevoStockFinal)
        assertEquals("Merma / Daño", motivoFinal)
    }

    @Test
    fun rectificarConteoDialog_whenDecrementStock_decreasesCount() {
        var nuevoStockFinal = 0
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
                    onConfirmarRectificacion = { stock, _ ->
                        nuevoStockFinal = stock
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("-1").performClick()
        composeTestRule.onNodeWithText("Confirmar Rectificación").performClick()
        assertEquals(19, nuevoStockFinal)
    }

    @Test
    fun rectificarConteoDialog_whenStockZero_doesNotDecrementBelowZero_andSelectsMotivo() {
        var nuevoStockFinal = -1
        var motivoFinal = ""
        var dismissed = false

        val producto = Producto(
            sku = "SKU-001",
            ean13 = "7791234567890",
            nombre = "Harina Granel 1kg",
            descripcion = "Harina de trigo premium 1kg",
            stockTienda = 0,
            stockMinimo = 5,
            unidadMedida = UnidadMedida.Unidades,
            valor = 1200L,
            Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                RectificarConteoDialog(
                    producto = producto,
                    onDismiss = { dismissed = true },
                    onConfirmarRectificacion = { stock, motivo ->
                        nuevoStockFinal = stock
                        motivoFinal = motivo
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("-1").performClick()
        composeTestRule.onNodeWithText("+1").performClick()
        composeTestRule.onNodeWithText("Error previo").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Confirmar Rectificación").performClick()

        assertEquals(1, nuevoStockFinal)
        assertEquals("Error previo", motivoFinal)

        composeTestRule.onNodeWithText("Cancelar").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun nuevaSolicitudDialog_displaysTitleAndForm_andDismisses() {
        var dismissed = false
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
                    onDismiss = { dismissed = true },
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Solicitar Reposición").assertExists()
        composeTestRule.onNodeWithText("SKU-001 - Harina Granel 1kg").assertExists()
        composeTestRule.onNodeWithText("Cancelar").performScrollTo().performClick()
        assertTrue(dismissed)
    }

    @Test
    fun nuevaSolicitudDialog_whenSelectingProductFromDropdown_updatesSelection() {
        val prod1 = Producto(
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
        val prod2 = Producto(
            sku = "SKU-002",
            ean13 = "7791234567891",
            nombre = "Aceite 1L",
            descripcion = "Aceite vegetal",
            stockTienda = 10,
            stockMinimo = 2,
            unidadMedida = UnidadMedida.Unidades,
            valor = 2000L,
            Ubicacion = Ubicacion("B-01", "1", "1", "Principal")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevaSolicitudDialog(
                    productos = listOf(prod1, prod2),
                    productoInicial = prod1,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("SKU-001 - Harina Granel 1kg").performScrollTo().performClick()
        composeTestRule.onNodeWithText("SKU-002 - Aceite 1L").performClick()
        composeTestRule.onNodeWithText("SKU-002 - Aceite 1L").assertExists()
    }

    @Test
    fun nuevaSolicitudDialog_whenConfirmingSolicitud_invokesCallbackAndDismiss() {
        var confirmedSku = ""
        var confirmedNombre = ""
        var confirmedCantidad = 0
        var confirmedDestino = ""
        var confirmedPrioridad = ""
        var confirmedObservacion = ""
        var dismissed = false

        val prod = Producto(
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
                NuevaSolicitudDialog(
                    productos = listOf(prod),
                    productoInicial = prod,
                    onDismiss = { dismissed = true },
                    onConfirmarSolicitud = { sku, nombre, cantidad, destino, prioridad, obs ->
                        confirmedSku = sku
                        confirmedNombre = nombre
                        confirmedCantidad = cantidad
                        confirmedDestino = destino
                        confirmedPrioridad = prioridad
                        confirmedObservacion = obs
                    },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("10").performScrollTo().performTextReplacement("25")
        composeTestRule.onNodeWithText("Proveedor Directo").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Urgente").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Observaciones / Notas").performScrollTo().performTextInput("Nota urgente")

        composeTestRule.onNodeWithText("Enviar Solicitud").performScrollTo().performClick()

        assertEquals("SKU-001", confirmedSku)
        assertEquals("Harina Granel 1kg", confirmedNombre)
        assertEquals(25, confirmedCantidad)
        assertEquals("Proveedor Directo", confirmedDestino)
        assertEquals("Urgente", confirmedPrioridad)
        assertEquals("Nota urgente", confirmedObservacion)
        assertTrue(dismissed)
    }

    @Test
    fun nuevaSolicitudDialog_whenSolicitudQuantityInvalid_showsError() {
        val prod = Producto(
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
                NuevaSolicitudDialog(
                    productos = listOf(prod),
                    productoInicial = prod,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("10").performScrollTo().performTextClearance()
        composeTestRule.onNodeWithText("Enviar Solicitud").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Ingrese una cantidad válida mayor a 0").assertExists()
    }

    @Test
    fun nuevaSolicitudDialog_whenAlertaManual_displaysAlertaForm_andSubmits() {
        var alertSku = ""
        var alertNombre = ""
        var alertStockActual = 0
        var alertStockReq = 0
        var alertUbicacion = ""
        var dismissed = false

        val prod = Producto(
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
                NuevaSolicitudDialog(
                    productos = listOf(prod),
                    productoInicial = prod,
                    esAlertaManual = true,
                    onDismiss = { dismissed = true },
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { sku, nombre, actual, req, ubi ->
                        alertSku = sku
                        alertNombre = nombre
                        alertStockActual = actual
                        alertStockReq = req
                        alertUbicacion = ubi
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Alerta de Quiebre").assertExists()
        composeTestRule.onNodeWithText("20").performScrollTo().performTextReplacement("2")
        composeTestRule.onNodeWithText("5").performScrollTo().performTextReplacement("15")
        composeTestRule.onNodeWithText("Pasillo 1 - Zona A-01").performScrollTo().performTextReplacement("Pasillo Z-99")

        composeTestRule.onNodeWithText("Emitir Alerta").performScrollTo().performClick()

        assertEquals("SKU-001", alertSku)
        assertEquals("Harina Granel 1kg", alertNombre)
        assertEquals(2, alertStockActual)
        assertEquals(15, alertStockReq)
        assertEquals("Pasillo Z-99", alertUbicacion)
        assertTrue(dismissed)
    }

    @Test
    fun nuevaSolicitudDialog_whenAlertaManualInputsInvalid_showsErrors() {
        val prod = Producto(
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
                NuevaSolicitudDialog(
                    productos = listOf(prod),
                    productoInicial = prod,
                    esAlertaManual = true,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("20").performScrollTo().performTextClearance()
        composeTestRule.onNodeWithText("5").performScrollTo().performTextClearance()
        composeTestRule.onNodeWithText("Pasillo 1 - Zona A-01").performScrollTo().performTextClearance()

        composeTestRule.onNodeWithText("Emitir Alerta").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Ingrese un valor de stock válido mayor a 0").assertExists()
        composeTestRule.onNodeWithText("Ingrese un stock mínimo requerido mayor a 0").assertExists()
        composeTestRule.onNodeWithText("La ubicación no puede estar vacía").assertExists()
    }

    @Test
    fun nuevaSolicitudDialog_whenNoProductSelected_showsProductoError() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                NuevaSolicitudDialog(
                    productos = emptyList(),
                    productoInicial = null,
                    onDismiss = {},
                    onConfirmarSolicitud = { _, _, _, _, _, _ -> },
                    onConfirmarAlerta = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Enviar Solicitud").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Debe seleccionar un producto").assertExists()
    }

    @Test
    fun actionPerfil_rendersButtonAndOpensDialog() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                ActionPerfil(operadorCodigo = "OP-1001")
            }
        }

        composeTestRule.onNodeWithContentDescription("Mi Perfil").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("Mi Perfil de Usuario").assertIsDisplayed()
    }

    @Test
    fun miPerfilDialog_handlesInputAndSaveButton() {
        var dismissed = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                MiPerfilDialog(
                    operadorCodigo = "OP-1001",
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Mi Perfil de Usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cerrar").assertIsDisplayed().performClick()
        assertTrue(dismissed)
    }

    @Test
    fun solicitarRecuperacionDialog_rendersAndHandlesSubmit() {
        var dismissed = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                SolicitarRecuperacionDialog(
                    onDismiss = { dismissed = true },
                    onEnviarSolicitud = { _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Recuperar PIN / Contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithText("Código de Operador (ej. OP-1001)").performTextInput("OP-1001")
        composeTestRule.onNodeWithText("Nombre Completo").performTextInput("Juan Pérez")
        composeTestRule.onNodeWithText("Enviar Solicitud").performClick()

        composeTestRule.onNodeWithText("✅ Solicitud enviada con éxito a Soporte IT.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entendido").performClick()
        assertTrue(dismissed)
    }
}

