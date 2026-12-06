package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FormTextFieldTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun formTextField_displaysLabelAndValue() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "Texto inicial",
                    onValueChange = {},
                    label = "Campo de Prueba"
                )
            }
        }

        composeTestRule.onNodeWithText("Campo de Prueba").assertIsDisplayed()
        composeTestRule.onNodeWithText("Texto inicial").assertIsDisplayed()
    }

    @Test
    fun formTextField_whenError_showsErrorMessage() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "",
                    onValueChange = {},
                    label = "Campo de Prueba",
                    error = "El campo es obligatorio"
                )
            }
        }

        composeTestRule.onNodeWithText("El campo es obligatorio").assertIsDisplayed()
    }

    @Test
    fun formTextField_onTextInput_triggersCallback() {
        var textEntered = ""

        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "",
                    onValueChange = { textEntered = it },
                    label = "Campo de Prueba"
                )
            }
        }

        composeTestRule.onNodeWithText("Campo de Prueba").performTextInput("Nuevo Texto")
        assertEquals("Nuevo Texto", textEntered)
    }

    @Test
    fun formTextField_withPlaceholder_displaysPlaceholder() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "",
                    onValueChange = {},
                    label = "Campo de Prueba",
                    placeholder = "Escriba aquí..."
                )
            }
        }

        composeTestRule.onNodeWithText("Campo de Prueba").performClick()
        composeTestRule.onNodeWithText("Escriba aquí...").assertIsDisplayed()
    }

    @Test
    fun formTextField_withLeadingAndTrailingIcons_displaysIcons() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "Val",
                    onValueChange = {},
                    label = "Campo de Prueba",
                    leadingIcon = Icons.Default.Email,
                    trailingIcon = { androidx.compose.material3.Text("Suffix") }
                )
            }
        }

        composeTestRule.onNodeWithText("Suffix").assertIsDisplayed()
    }

    @Test
    fun formTextField_whenDisabled_isDisplayed() {
        composeTestRule.setContent {
            BexAInventarioTheme {
                FormTextField(
                    value = "Deshabilitado",
                    onValueChange = {},
                    label = "Campo de Prueba",
                    enabled = false
                )
            }
        }

        composeTestRule.onNodeWithText("Deshabilitado").assertIsDisplayed()
    }
}
