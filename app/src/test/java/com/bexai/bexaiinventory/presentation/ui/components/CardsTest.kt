package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bexai.bexaiinventory.data.local.dao.DiferenciaStockInfo
import com.bexai.bexaiinventory.domain.model.AccionTarea
import com.bexai.bexaiinventory.domain.model.Alerta
import com.bexai.bexaiinventory.domain.model.CapacidadCentro
import com.bexai.bexaiinventory.domain.model.IndicadorFinanciero
import com.bexai.bexaiinventory.domain.model.IndicadoresEconomicosState
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.domain.model.SeveridadAlerta
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.domain.model.TipoTarea
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.domain.model.Ubicacion
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CardsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun accesoRapidoCard_rendersTitleAndHandlesClick() {
        var clicked = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                AccesoRapidoCard(
                    titulo = "Gestión de Stock",
                    descripcion = "Revisar productos en bodega",
                    icono = Icons.Default.Build,
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Gestión de Stock").assertIsDisplayed()
        composeTestRule.onNodeWithText("Revisar productos en bodega").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gestión de Stock").performClick()
        assertTrue(clicked)
    }

    @Test
    fun branchSelectorCard_rendersBranchName() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                BranchSelectorCard(sucursalNombre = "Sucursal Central Santiago")
            }
        }
        composeTestRule.onNodeWithText("Sucursal Central Santiago").assertIsDisplayed()
    }

    @Test
    fun centroAsignadoCard_rendersNameAndAddress() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                CentroAsignadoCard(
                    nombre = "Bodega Central",
                    direccion = "Av. Principal 123"
                )
            }
        }
        composeTestRule.onNodeWithText("Bodega Central").assertIsDisplayed()
        composeTestRule.onNodeWithText("Av. Principal 123").assertIsDisplayed()
    }

    @Test
    fun capacidadCentroCard_rendersCentrosInfo() {
        val centros = listOf(
            CapacidadCentro(1, "Bodega Central", 15000, 20000, 75, "#16A34A")
        )
        composeTestRule.setContent {
            BexAInventarioTheme {
                CapacidadCentroCard(capacidades = centros)
            }
        }
        composeTestRule.onNodeWithText("Bodega Central").assertIsDisplayed()
    }

    @Test
    fun tareaCard_rendersTaskInfoAndHandlesClick() {
        var clicked = false
        val tarea = Tarea(
            id = 1,
            titulo = "Conteo Pasillo A-01",
            detalle = "12 SKUs pendientes",
            accion = AccionTarea.INICIAR,
            tipo = TipoTarea.CONTEO,
            pasillo = "A-01"
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                TareaCard(
                    tarea = tarea,
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Conteo Pasillo A-01").assertIsDisplayed()
        composeTestRule.onNodeWithText("12 SKUs pendientes").assertIsDisplayed()
        composeTestRule.onNodeWithText(AccionTarea.INICIAR.titulo).performClick()
        assertTrue(clicked)
    }

    @Test
    fun tareaCard_whenUrgentAndDeAlerta_showsAlertaChip() {
        val tarea = Tarea(
            id = 2,
            titulo = "Revisión Urgente",
            detalle = "Descalce detectado",
            accion = AccionTarea.REVISAR,
            tipo = TipoTarea.RECONTEO,
            pasillo = "B-02",
            deAlerta = true
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                TareaCard(
                    tarea = tarea,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ALERTA DE BODEGA").assertIsDisplayed()
        composeTestRule.onNodeWithText("Revisión Urgente").assertIsDisplayed()
    }

    @Test
    fun alertItemCard_rendersAlertTitleAndAction() {
        val alerta = Alerta(
            id = "ALT-001",
            tituloAlerta = "Stock Crítico",
            sku = "SKU-9901",
            ean13 = "7791234567890",
            nombreProducto = "Arroz 1kg",
            stockActual = 2,
            stockRequerido = 20,
            ubicacionNombre = "Pasillo A-01",
            severidad = SeveridadAlerta.STOCK_CRITICO_INMINENTE,
            fecha = LocalDate(2025, 5, 10),
            hora = LocalTime(10, 30),
            atendida = false
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                AlertItemCard(alerta = alerta)
            }
        }

        composeTestRule.onNodeWithText("Stock Crítico").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pasillo A-01").assertIsDisplayed()
    }

    @Test
    fun alertItemCard_whenAtendidaAndQuiebre_showsAtendidaText() {
        val alerta = Alerta(
            id = "ALT-002",
            tituloAlerta = "Quiebre Crítico",
            sku = "SKU-9902",
            ean13 = "7791234567890",
            nombreProducto = "Aceite 1L",
            stockActual = 0,
            stockRequerido = 50,
            ubicacionNombre = "Pasillo B-01",
            severidad = SeveridadAlerta.QUIEBRE_CRITICO,
            fecha = LocalDate(2025, 5, 10),
            hora = LocalTime(11, 0),
            atendida = true
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                AlertItemCard(alerta = alerta)
            }
        }

        composeTestRule.onNodeWithText("Quiebre Crítico").assertIsDisplayed()
        composeTestRule.onNodeWithText("ATENDIDA / EN PROCESO").assertIsDisplayed()
    }

    @Test
    fun diferenciaItemCard_rendersDiferenciaInfo() {
        val dif = DiferenciaStockInfo(
            id = 101,
            sku = "SKU-5002",
            nombreProducto = "Aceite 1L",
            descripcion = "Aceite Vegetal",
            stockTeorico = 50,
            conteoFisico = 42,
            diferencia = -8,
            motivo = "Merma / Daño",
            fechaIso = "2025-05-10",
            pasillo = "B-03",
            estante = "E-02",
            nivel = "N-01",
            zona = "Z-02"
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                DiferenciaItemCard(diferenciaInfo = dif)
            }
        }

        composeTestRule.onNodeWithText("SKU-5002").assertIsDisplayed()
        composeTestRule.onNodeWithText("Aceite 1L").assertIsDisplayed()
    }

    @Test
    fun diferenciaItemCard_whenSobranteAndTraspaso_rendersPositiveDiffAndTriggersCallbacks() {
        var approved = false
        var rejected = false

        val dif = DiferenciaStockInfo(
            id = 102,
            sku = "SKU-5003",
            nombreProducto = "Harina 1kg",
            descripcion = "Harina de trigo",
            stockTeorico = 20,
            conteoFisico = 25,
            diferencia = 5,
            motivo = "Traspaso no registrado",
            fechaIso = "2025-05-10",
            pasillo = "A-01",
            estante = "E-01",
            nivel = "N-01",
            zona = "Z-01"
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                DiferenciaItemCard(
                    diferenciaInfo = dif,
                    onAprobar = { approved = true },
                    onRechazar = { rejected = true }
                )
            }
        }

        composeTestRule.onNodeWithText("+5 u.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Aprobar Ajuste").performClick()
        assertTrue(approved)

        composeTestRule.onNodeWithText("Rechazar").performClick()
        assertTrue(rejected)
    }

    @Test
    fun turnoAsignadoCard_rendersTurnoInfo() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                TurnoAsignadoCard(turno = Turno.MANANA, seleccionado = true)
            }
        }

        composeTestRule.onNodeWithText(Turno.MANANA.titulo).assertIsDisplayed()
        composeTestRule.onNodeWithText("TU TURNO").assertIsDisplayed()
    }

    @Test
    fun turnoAsignadoCard_whenNotSelected_showsNoAsignado() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                TurnoAsignadoCard(turno = Turno.TARDE, seleccionado = false)
            }
        }

        composeTestRule.onNodeWithText(Turno.TARDE.titulo).assertIsDisplayed()
        composeTestRule.onNodeWithText("No asignado").assertIsDisplayed()
    }

    @Test
    fun stockItemCard_rendersStockProductDetails() {
        val prod = Producto(
            sku = "SKU-3001",
            ean13 = "7791234567890",
            nombre = "Azúcar Flor 500g",
            descripcion = "Azúcar impalpable para repostería",
            stockTienda = 15,
            stockMinimo = 5,
            unidadMedida = UnidadMedida.Unidades,
            valor = 990L,
            Ubicacion = Ubicacion(pasillo = "A-02", zona = "Secundaria", estante = "1", nivel = "1")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                StockItemCard(
                    producto = prod,
                    onItemClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("SKU-3001").assertExists()
        composeTestRule.onNodeWithText("Azúcar Flor 500g").assertExists()
        composeTestRule.onNodeWithText("Pasillo A-02", substring = true).assertExists()
        composeTestRule.onNodeWithText("Ver Ficha").assertExists()
    }

    @Test
    fun stockItemCard_whenStockZero_showsReposicionButton() {
        var clicked = false
        val prod = Producto(
            sku = "SKU-3002",
            ean13 = "7791234567890",
            nombre = "Arroz 1kg",
            descripcion = "Arroz grado 1",
            stockTienda = 0,
            stockMinimo = 10,
            unidadMedida = UnidadMedida.Unidades,
            valor = 1200L,
            Ubicacion = Ubicacion(pasillo = "A-01", zona = "Principal", estante = "1", nivel = "1")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                StockItemCard(
                    producto = prod,
                    onItemClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Reposición").assertExists().performClick()
        assertTrue(clicked)
    }

    @Test
    fun stockItemCard_withDefaultOnItemClick_doesNotCrash() {
        val prod = Producto(
            sku = "SKU-3003",
            ean13 = "7791234567890",
            nombre = "Fideos 500g",
            descripcion = "Fideos spaghettis",
            stockTienda = 5,
            stockMinimo = 2,
            unidadMedida = UnidadMedida.Unidades,
            valor = 800L,
            Ubicacion = Ubicacion(pasillo = "A-03", zona = "Principal", estante = "1", nivel = "1")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                StockItemCard(
                    producto = prod
                )
            }
        }

        composeTestRule.onNodeWithText("SKU-3003").performClick()
    }

    @Test
    fun productoItemCard_rendersProductInfoAndContadoBadge() {
        var clicked = false
        val prod = Producto(
            sku = "SKU-4001",
            ean13 = "7791234567890",
            nombre = "Harina 1kg",
            descripcion = "Harina de trigo 1kg",
            stockTienda = 25,
            stockMinimo = 10,
            unidadMedida = UnidadMedida.Unidades,
            valor = 1200L,
            Ubicacion = Ubicacion("A-01", "1", "1", "Principal")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                ProductoItemCard(
                    producto = prod,
                    contado = true,
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("SKU-4001").assertIsDisplayed()
        composeTestRule.onNodeWithText("Harina 1kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("✓ Contado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Harina 1kg").performClick()
        assertTrue(clicked)
    }

    @Test
    fun productoItemCard_whenSeleccionadoAndNotContado_rendersBorderAndNoBadge() {
        val prod = Producto(
            sku = "SKU-4002",
            ean13 = "7791234567890",
            nombre = "Aceite 1L",
            descripcion = "Aceite vegetal 1L",
            stockTienda = 12,
            stockMinimo = 5,
            unidadMedida = UnidadMedida.Unidades,
            valor = 2100L,
            Ubicacion = Ubicacion("B-01", "1", "1", "Principal")
        )

        composeTestRule.setContent {
            BexAInventarioTheme {
                ProductoItemCard(
                    producto = prod,
                    seleccionado = true,
                    contado = false,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("SKU-4002").assertIsDisplayed()
        composeTestRule.onNodeWithText("✓ Contado").assertDoesNotExist()
    }

    @Test
    fun roleOptionCard_rendersTitleAndSubtitle() {
        var clicked = false
        composeTestRule.setContent {
            BexAInventarioTheme {
                RoleOptionCard(
                    title = "Operador Terreno",
                    subtitle = "Encargado de inventario en pasillo",
                    selected = true,
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Operador Terreno").assertIsDisplayed()
        composeTestRule.onNodeWithText("Encargado de inventario en pasillo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Operador Terreno").performClick()
        assertTrue(clicked)
    }

    @Test
    fun indicadoresKpiCard_rendersLoadingState() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                IndicadoresKpiCard(
                    state = IndicadoresEconomicosState(cargando = true)
                )
            }
        }

        composeTestRule.onNodeWithText("INDICADORES ECONÓMICOS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Obteniendo datos en vivo...").assertIsDisplayed()
    }

    @Test
    fun indicadoresKpiCard_rendersLoadedValues() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                IndicadoresKpiCard(
                    state = IndicadoresEconomicosState(
                        dolar = IndicadorFinanciero("dolar", "Dólar Observado", 995.50, "2026-12-04"),
                        uf = IndicadorFinanciero("uf", "Unidad de Fomento", 41481.24, "2026-12-06"),
                        cargando = false
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("INDICADORES ECONÓMICOS").assertIsDisplayed()
        composeTestRule.onNodeWithText("DÓLAR (USD)").assertIsDisplayed()
        composeTestRule.onNodeWithText("UNIDAD DE FOMENTO").assertIsDisplayed()
    }
}
