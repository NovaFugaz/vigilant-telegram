package com.bexai.bexaiinventory.presentation.ui.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import com.bexai.bexaiinventory.HiltTestSupport
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val db = mockk<AppDataBase>(relaxed = true)

    @Before
    fun setUp() {
        HiltTestSupport.sinEntryPoint()
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
    }

    @After
    fun tearDown() {
        HiltTestSupport.liberar()
        unmockkObject(AppDataBase.Companion)
    }

    @Test
    fun screenRoutesAndItems_areCorrectlyConfigured() {
        assertEquals("inicio", Screen.Inicio.route)
        assertEquals("Inicio", Screen.Inicio.title)

        assertEquals("stock", Screen.Stock.route)
        assertEquals("Stock", Screen.Stock.title)

        assertEquals("alertas", Screen.Alertas.route)
        assertEquals("Alertas", Screen.Alertas.title)

        assertEquals(3, items.size)
        assertEquals(Screen.Inicio, items[0])
        assertEquals(Screen.Stock, items[1])
        assertEquals(Screen.Alertas, items[2])
    }

    @Test
    fun fichaRoute_crearUrl_encodesSku() {
        assertEquals("sku", FichaRoute.ARG_SKU)
        assertEquals("ficha/{sku}", FichaRoute.ROUTE)
        assertEquals("ficha/SKU-1001", FichaRoute.crear("SKU-1001"))
    }

    @Test
    fun roleTabs_itemsAreCorrectlyDefined() {
        assertEquals(3, tabsBodega.size)
        assertEquals("bodega_stock", tabsBodega[0].route)
        assertEquals("Stock", tabsBodega[0].title)

        assertEquals(5, tabsGerencia.size)
        assertEquals("gerencia_tablero", tabsGerencia[0].route)
        assertEquals("Tablero", tabsGerencia[0].title)
    }

    @Test
    fun appNavHost_rendersStartDestinationHomeOperadorScreen() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                val navController = rememberNavController()
                AppNavHost(
                    navController = navController,
                    operadorCodigo = "OP-1002",
                    onAbrirEscaner = {},
                    onAbrirBusqueda = {},
                    onAbrirConteo = {},
                    onAbrirTarea = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Bodega Central Pudahuel").assertExists()
    }
}
