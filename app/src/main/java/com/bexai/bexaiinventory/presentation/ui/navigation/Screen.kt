package com.bexai.bexaiinventory.presentation.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Inicio: Screen("inicio", "Inicio", Icons.Default.Home )
    object Stock: Screen("stock", "Stock",Icons.Default.Inventory2)
    object Alertas: Screen("alertas", "Alertas", Icons.Default.Notifications)

}

val items = listOf(
    Screen.Inicio,
    Screen.Stock,
    Screen.Alertas
)

object FichaRoute {
    const val ARG_SKU = "sku"
    const val ROUTE = "ficha/{$ARG_SKU}"
    fun crear(sku: String) = "ficha/${Uri.encode(sku)}"
}