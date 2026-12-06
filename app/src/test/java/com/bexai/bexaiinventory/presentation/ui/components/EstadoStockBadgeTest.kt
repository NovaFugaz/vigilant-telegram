package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class EstadoStockBadgeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun estadoStockBadge_whenStockZero_showsQuiebre() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                EstadoStockBadge(stockTienda = 0, stockMinimo = 5)
            }
        }
        composeTestRule.onNodeWithText("Quiebre").assertIsDisplayed()
    }

    @Test
    fun estadoStockBadge_whenStockCritical_showsStockCritico() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                EstadoStockBadge(stockTienda = 3, stockMinimo = 5)
            }
        }
        composeTestRule.onNodeWithText("Stock Crítico").assertIsDisplayed()
    }

    @Test
    fun estadoStockBadge_whenStockSufficient_showsOK() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                EstadoStockBadge(stockTienda = 20, stockMinimo = 5)
            }
        }
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()
    }
}
