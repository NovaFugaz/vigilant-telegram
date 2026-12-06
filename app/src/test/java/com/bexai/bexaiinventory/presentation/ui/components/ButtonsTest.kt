package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ButtonsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun primaryButton_showsText_andHandlesClick() {
        var clicked = false

        composeTestRule.setContent {
            BexAInventarioTheme {
                PrimaryButton(
                    text = "Guardar",
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Guardar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Guardar").performClick()

        assertTrue(clicked)
    }

    @Test
    fun primaryButton_whenDisabled_cannotBeClicked() {
        var clicked = false

        composeTestRule.setContent {
            BexAInventarioTheme {
                PrimaryButton(
                    text = "Guardar",
                    onClick = { clicked = true },
                    enabled = false
                )
            }
        }

        composeTestRule.onNodeWithText("Guardar").assertIsNotEnabled()
    }
}
